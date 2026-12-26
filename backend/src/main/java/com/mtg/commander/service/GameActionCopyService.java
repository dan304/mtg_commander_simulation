package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.GameActionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class GameActionCopyService {
    private final GameActionRepository actions;
    private final AiAdminQueueItemRepository queue;
    private final GameMessageCopyService messages;
    private final DecisionQueueRepository decisions;
    private final DecisionCopyService decisionCopies;

    public GameActionCopyService(GameActionRepository actions, AiAdminQueueItemRepository queue,
            GameMessageCopyService messages, DecisionQueueRepository decisions, DecisionCopyService decisionCopies) {
        this.actions = actions;
        this.queue = queue;
        this.messages = messages;
        this.decisions = decisions;
        this.decisionCopies = decisionCopies;
    }

    public void requireNoPendingHumanInteractions(GameSession session) {
        if (decisions.existsByGameSessionIdAndStatusInAndActionPayloadContaining(session.getId(),
                List.of(DecisionQueueItem.STATUS_PENDING, DecisionQueueItem.STATUS_WAITING),
                "\"action\":\"HUMAN_INTERACTION\"")) {
            throw conflict("Resolve pending human interactions before saving the game.");
        }
    }

    public void validatePendingDecisionCopies(GameSession session) {
        decisionCopies.validate(session);
    }

    @Transactional(readOnly = true)
    public void validateSource(GameSession source, GameStateDto state) {
        if (source == null || source.isDefaultTemplate()) {
            return;
        }
        if (state.players() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game state is required.");
        }
        for (GameAction action : actions.findByGameSessionIdOrderByIdAsc(source.getId())) {
            if (action.getState() == GameAction.State.COMPLETED
                    || action.getState() == GameAction.State.DISMISSED) {
                continue;
            }
            boolean scry = action.getType() == GameAction.Type.SCRY && action.getLeaseId() == null
                    && (action.getLegacyQueueMessageId() != null || action.getGameMessageId() != null);
            boolean discard = action.getType() == GameAction.Type.DISCARD && action.getGameMessageId() != null;
            if (!scry && !discard) {
                throw conflict("This pending action cannot yet be copied safely.");
            }
            GameStateDto.PlayerStateDto submitted = state.players().stream()
                    .filter(entry -> entry.playerId() == action.getPlayerSeat()).findFirst()
                    .orElseThrow(() -> conflict("The pending action's player is missing."));
            List<GameCardInstance> original = scry ? player(source, action.getPlayerSeat()).getDeck()
                    : player(source, action.getPlayerSeat()).getHand();
            List<GameStateDto.CardInstanceDto> submittedCards = scry ? submitted.deck() : submitted.hand();
            if (submittedCards == null || !original.stream().map(GameCardInstance::getId).toList().equals(submittedCards.stream()
                            .map(GameStateDto.CardInstanceDto::gameInstanceId).toList())) {
                throw conflict(scry ? "The library changed while a scry was pending."
                        : "The hand changed while a discard was pending.");
            }
        }
    }

    @Transactional
    public void clearTarget(GameSession source, GameSession target) {
        if (sameSession(source, target)) {
            return;
        }
        decisionCopies.clear(source, target);
        List<GameAction> previous = actions.findByGameSessionIdOrderByIdAsc(target.getId());
        actions.deleteAll(previous);
        actions.flush();
        for (GameAction action : previous) {
            if (action.getLegacyQueueMessageId() != null) {
                queue.findByIdAndGameSessionId(action.getLegacyQueueMessageId(), target.getId())
                        .ifPresent(queue::delete);
            }
        }
        queue.flush();
    }

    @Transactional
    public void copy(GameSession source, GameSession target) {
        Map<Long, Long> messageIds = messages.copy(source, target);
        decisionCopies.copy(source, target);
        if (source == null || source.isDefaultTemplate() || sameSession(source, target)) {
            return;
        }
        for (PlayerGameState to : target.getPlayers()) {
            source.getPlayers().stream().filter(from -> from.getPlayerId() == to.getPlayerId())
                    .findFirst().ifPresent(from -> to.setMaximumHandSize(from.getMaximumHandSize()));
        }
        for (GameAction original : actions.findByGameSessionIdOrderByIdAsc(source.getId())) {
            if (original.getState() == GameAction.State.COMPLETED
                    || (original.getState() == GameAction.State.DISMISSED && !original.isCleanupWaived())) {
                continue;
            }
            boolean scry = original.getType() == GameAction.Type.SCRY && original.getLeaseId() == null
                    && (original.getLegacyQueueMessageId() != null || original.getGameMessageId() != null);
            boolean discard = original.getType() == GameAction.Type.DISCARD && original.getGameMessageId() != null;
            if (!scry && !discard) {
                throw conflict("This pending action cannot yet be copied safely.");
            }
            PlayerGameState from = player(source, original.getPlayerSeat());
            PlayerGameState to = player(target, original.getPlayerSeat());
            List<GameCardInstance> oldCards = scry ? from.getDeck() : from.getHand();
            List<GameCardInstance> newCards = scry ? to.getDeck() : to.getHand();
            if (oldCards.size() != newCards.size()) {
                throw conflict("The pending action's cards changed.");
            }
            Map<Long, Long> cards = new HashMap<>();
            for (int index = 0; index < oldCards.size(); index++) {
                GameCardInstance oldCard = oldCards.get(index);
                GameCardInstance newCard = newCards.get(index);
                cards.put(oldCard.getId(), newCard.getId());
            }
            GameAction copy = new GameAction();
            copy.setGameSessionId(target.getId());
            copy.setPlayerSeat(original.getPlayerSeat());
            copy.setType(original.getType());
            copy.setState(original.getState());
            copy.setAmount(original.getAmount());
            copy.setMinimumAmount(original.getMinimumAmount());
            copy.setPreviewIds(original.isCleanupWaived() ? "" : remap(original.getPreviewIds(), cards));
            copy.setStackIds(original.isCleanupWaived() ? "" : remap(original.getStackIds(), cards));
            copy.setCleanupTurn(original.getCleanupTurn());
            copy.setCleanupWaived(original.isCleanupWaived());
            copy.setTopIds(remap(original.getTopIds(), cards));
            copy.setBottomIds(remap(original.getBottomIds(), cards));
            if (scry && original.getLegacyQueueMessageId() != null) {
                AiAdminQueueItem oldMessage = queue.findByIdAndGameSessionId(
                        original.getLegacyQueueMessageId(), source.getId())
                        .orElseThrow(() -> conflict("The pending scry's message is missing."));
                if (!AiAdminQueueItem.STATUS_PENDING.equals(oldMessage.getStatus())) {
                    throw conflict("The pending scry's message is no longer pending.");
                }
                AiAdminQueueItem newMessage = new AiAdminQueueItem();
                newMessage.setGameSessionId(target.getId());
                newMessage.setSenderSeat(oldMessage.getSenderSeat());
                newMessage.setKind(oldMessage.getKind());
                newMessage.setMove(oldMessage.getMove());
                newMessage.setAdminMessage(oldMessage.getAdminMessage());
                newMessage.setStatus(oldMessage.getStatus());
                newMessage.setCreatedAt(oldMessage.getCreatedAt());
                copy.setLegacyQueueMessageId(queue.save(newMessage).getId());
            }
            if (original.getGameMessageId() != null) {
                Long messageId = messageIds.get(original.getGameMessageId());
                if (messageId == null) {
                    throw conflict("The pending action's message cannot be copied.");
                }
                copy.setGameMessageId(messageId);
            }
            if (original.getResponseMessageId() != null) {
                Long responseId = messageIds.get(original.getResponseMessageId());
                if (responseId == null) {
                    throw conflict("The pending action's response cannot be copied.");
                }
                copy.setResponseMessageId(responseId);
            }
            copy.setResolutionReason(original.getResolutionReason());
            copy.setCreatedAt(original.getCreatedAt());
            actions.save(copy);
        }
    }

    private static PlayerGameState player(GameSession game, int seat) {
        return game.getPlayers().stream().filter(entry -> entry.getPlayerId() == seat).findFirst()
                .orElseThrow(() -> conflict("The pending action's player is missing."));
    }

    private static String remap(String encoded, Map<Long, Long> cards) {
        if (encoded.isEmpty()) {
            return "";
        }
        return Arrays.stream(encoded.split(",")).map(id -> {
            Long copied = cards.get(Long.valueOf(id));
            if (copied == null) {
                throw conflict("A pending action card cannot be copied.");
            }
            return copied.toString();
        }).collect(Collectors.joining(","));
    }

    private static boolean sameSession(GameSession source, GameSession target) {
        return source != null && Objects.equals(source.getId(), target.getId());
    }

    private static ResponseStatusException conflict(String reason) {
        return new ResponseStatusException(HttpStatus.CONFLICT, reason);
    }
}
