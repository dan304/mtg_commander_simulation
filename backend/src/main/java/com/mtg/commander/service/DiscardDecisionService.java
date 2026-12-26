package com.mtg.commander.service;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameMessageRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class DiscardDecisionService {
    private static final List<GameAction.State> PENDING = List.of(GameAction.State.PROPOSED,
            GameAction.State.RESPONDED);
    private final ActiveGameService activeGames;
    private final GameActionRepository actions;
    private final GameMessageService messages;
    private final GameMessageRepository messageRecords;
    private final EntityManager entityManager;
    private final Clock clock;
    private final ApplicationEventPublisher events;
    private final CommanderReturnService commanders;

    public DiscardDecisionService(ActiveGameService activeGames, GameActionRepository actions,
            GameMessageService messages, GameMessageRepository messageRecords, EntityManager entityManager, Clock clock,
            ApplicationEventPublisher events, CommanderReturnService commanders) {
        this.activeGames = activeGames;
        this.actions = actions;
        this.messages = messages;
        this.messageRecords = messageRecords;
        this.entityManager = entityManager;
        this.clock = clock;
        this.events = events;
        this.commanders = commanders;
    }

    public record Start(String slotKey, long gameVersion, int seat, int minimum, int maximum, String reason) {}
    public record Selection(long version, List<Long> cardIds) {}
    public record Resolution(long version, String reason) {}
    public record Requested(String slotKey, long messageId) {}
    public record HandLimit(Integer maximum) {}
    public record Card(long id, String name, String text, String manaCost, String typeLine) {}
    public record View(long id, String slotKey, int seat, int minimum, int maximum, long version,
                       GameAction.State state, List<Long> selected, String resolutionReason,
                       List<Card> hand, Integer cleanupTurn) {}

    @Transactional
    public View start(Start request) {
        if (request == null || request.seat() < 1 || request.seat() > 4 || request.minimum() < 1
                || request.maximum() < request.minimum() || request.maximum() > 999
                || request.reason() == null || request.reason().isBlank() || request.reason().length() > 3500) {
            throw bad("A player, valid discard range and reason are required.");
        }
        GameSession game = lockGame(request.slotKey());
        if (game.getVersion() != request.gameVersion()) {
            throw conflict("The game changed. Reload it before requesting a discard.");
        }
        PlayerGameState player = player(game, request.seat());
        if (request.maximum() > player.getHand().size()) {
            throw bad("The discard range exceeds the player's hand.");
        }
        if (!actions.findByGameSessionIdAndPlayerSeatAndTypeAndStateInOrderByIdAsc(
                game.getId(), request.seat(), GameAction.Type.DISCARD, PENDING).isEmpty()) {
            throw conflict("This player already has a pending discard.");
        }
        return view(game, create(game, player, request.minimum(), request.maximum(), request.reason(), null));
    }

    private GameAction create(GameSession game, PlayerGameState player, int minimum, int maximum,
            String reason, Integer cleanupTurn) {
        String amount = minimum == maximum ? Integer.toString(minimum)
                : minimum + " to " + maximum;
        GameMessage message = messages.send(game.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.player(player.getPlayerId()),
                "Choose " + amount + " card(s) to discard. " + reason.trim(), null);
        GameAction action = new GameAction();
        action.setGameSessionId(game.getId());
        action.setPlayerSeat(player.getPlayerId());
        action.setType(GameAction.Type.DISCARD);
        action.setState(GameAction.State.PROPOSED);
        action.setMinimumAmount(minimum);
        action.setAmount(maximum);
        action.setPreviewIds(encode(ids(player.getHand())));
        action.setGameMessageId(message.getId());
        action.setCreatedAt(clock.instant());
        action.setCleanupTurn(cleanupTurn);
        actions.saveAndFlush(action);
        if (cleanupTurn != null) {
            events.publishEvent(new Requested(game.getSlotKey(), message.getId()));
        }
        return action;
    }

    public static boolean isCleanup(String phase) {
        return "CLEANUP".equalsIgnoreCase(phase);
    }

    public void ensureCleanup(GameSession game) {
        if (!game.isActiveGame() || !isCleanup(game.getCurrentPhase()) || game.getCurrentPlayer() == null) {
            return;
        }
        PlayerGameState player = game.getCurrentPlayer();
        List<GameAction> cleanup = actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(action -> action.getType() == GameAction.Type.DISCARD
                        && action.getPlayerSeat() == player.getPlayerId()
                        && Objects.equals(action.getCleanupTurn(), game.getTurnNumber())).toList();
        if (cleanup.stream().anyMatch(GameAction::isCleanupWaived)) {
            return;
        }
        int excess = excess(player);
        for (GameAction action : cleanup) {
            if (!PENDING.contains(action.getState())) {
                continue;
            }
            if (action.getAmount() == excess && decode(action.getPreviewIds()).equals(ids(player.getHand()))) {
                return;
            }
            action.setState(GameAction.State.DISMISSED);
            action.setResolutionReason("Cleanup requirements changed; this request was superseded.");
            messageRecords.findForUpdate(action.getGameMessageId(), game.getId()).orElseThrow()
                    .setStatus(GameMessage.Status.ANSWERED);
        }
        if (excess == 0) {
            return;
        }
        if (actions.existsByGameSessionIdAndPlayerSeatAndTypeAndStateIn(
                game.getId(), player.getPlayerId(), GameAction.Type.DISCARD, PENDING)) {
            return;
        }
        create(game, player, excess, excess, "Cleanup: maximum hand size is " + player.getMaximumHandSize()
                + ". Discard only the excess.", game.getTurnNumber());
    }

    public void requireCleanupResolved(GameSession game, String phase, int turn, Integer currentSeat) {
        boolean leaving = turn != game.getTurnNumber()
                || (game.getCurrentPlayer() != null && !Objects.equals(currentSeat, game.getCurrentPlayer().getPlayerId()))
                || (isCleanup(game.getCurrentPhase()) && !isCleanup(phase));
        if (!game.isActiveGame() || !leaving || game.getCurrentPlayer() == null) {
            return;
        }
        PlayerGameState player = game.getCurrentPlayer();
        List<GameAction> cleanup = actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(action -> action.getPlayerSeat() == player.getPlayerId()
                        && Objects.equals(action.getCleanupTurn(), game.getTurnNumber())).toList();
        if (cleanup.stream().anyMatch(action -> PENDING.contains(action.getState()))
                || (excess(player) > 0 && cleanup.stream().noneMatch(GameAction::isCleanupWaived))) {
            throw conflict("Finish cleanup: approve the required discard or explicitly deny it before advancing.");
        }
    }

    @Transactional(readOnly = true)
    public HandLimit handLimit(String slotKey, int seat) {
        GameSession game = activeGames.getActiveGame();
        if (!Objects.equals(game.getSlotKey(), slotKey)) {
            throw conflict("The active game changed.");
        }
        return new HandLimit(player(game, seat).getMaximumHandSize());
    }

    @Transactional(readOnly = true)
    public List<Integer> seats(String slotKey) {
        GameSession game = activeGames.getActiveGame();
        if (!Objects.equals(game.getSlotKey(), slotKey)) {
            throw conflict("The active game changed.");
        }
        return game.getPlayers().stream().map(PlayerGameState::getPlayerId).toList();
    }

    @Transactional
    public HandLimit setHandLimit(String slotKey, int seat, HandLimit limit) {
        if (limit == null || (limit.maximum() != null && (limit.maximum() < 0 || limit.maximum() > 999))) {
            throw bad("Maximum hand size must be 0 to 999, or null for no maximum.");
        }
        GameSession game = lockGame(slotKey);
        player(game, seat).setMaximumHandSize(limit.maximum());
        ensureCleanup(game);
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return limit;
    }

    @Transactional
    public View resend(String slotKey, int seat, long id, Resolution resolution) {
        GameSession game = lockGame(slotKey);
        GameAction action = find(game, seat, id);
        if (resolution == null || resolution.version() != action.getVersion()) {
            throw conflict("The discard changed.");
        }
        String reason = resolution.reason() == null ? "" : resolution.reason().trim();
        if (reason.length() > 3500) {
            throw bad("The retry reason must be at most 3500 characters.");
        }
        if (action.getCleanupTurn() != null) {
            if (!Objects.equals(action.getCleanupTurn(), game.getTurnNumber()) || !isCleanup(game.getCurrentPhase())) {
                throw conflict("The cleanup turn changed.");
            }
            int excess = excess(player(game, seat));
            if (excess == 0) {
                action.setState(GameAction.State.DISMISSED);
                action.setResolutionReason("No excess cards remain in the hand.");
                messageRecords.findForUpdate(action.getGameMessageId(), game.getId()).orElseThrow()
                        .setStatus(GameMessage.Status.ANSWERED);
                actions.flush();
                return view(game, action);
            }
            action.setMinimumAmount(excess);
            action.setAmount(excess);
        }
        if (action.getAmount() > player(game, seat).getHand().size()) {
            throw conflict("The discard exceeds the current hand. Deny it and request a new discard.");
        }
        GameMessage prompt = messages.send(slotKey, GameMessage.Participant.ADMIN,
                GameMessage.Participant.player(seat), "Choose " + action.getMinimumAmount() + " to "
                        + action.getAmount() + " card(s) to discard. Administrator requested a new choice. " + reason,
                action.getResponseMessageId());
        messageRecords.findForUpdate(action.getGameMessageId(), game.getId()).orElseThrow()
                .setStatus(GameMessage.Status.ANSWERED);
        action.setGameMessageId(prompt.getId());
        action.setResponseMessageId(null);
        action.setPreviewIds(encode(ids(player(game, seat).getHand())));
        action.setStackIds("");
        action.setState(GameAction.State.PROPOSED);
        action.setResolutionReason(reason);
        actions.flush();
        events.publishEvent(new Requested(slotKey, prompt.getId()));
        return view(game, action);
    }

    private static int excess(PlayerGameState player) {
        return player.getMaximumHandSize() == null ? 0 : Math.max(0, player.getHand().size() - player.getMaximumHandSize());
    }

    @Transactional(readOnly = true)
    public List<View> pending(String slotKey, int seat) {
        GameSession game = activeGames.getActiveGame();
        if (!Objects.equals(game.getSlotKey(), slotKey)) {
            throw conflict("The active game has changed.");
        }
        player(game, seat);
        return actions.findByGameSessionIdAndPlayerSeatAndTypeAndStateInOrderByIdAsc(
                game.getId(), seat, GameAction.Type.DISCARD, PENDING).stream().map(action -> view(game, action)).toList();
    }

    @Transactional
    public View select(String slotKey, int seat, long id, Selection selection) {
        GameSession game = lockGame(slotKey);
        GameAction action = find(game, seat, id);
        if (selection == null || selection.version() != action.getVersion()
                || action.getState() != GameAction.State.PROPOSED) {
            throw conflict("The discard request has changed.");
        }
        PlayerGameState player = player(game, seat);
        requireHand(action, player);
        if (action.getCleanupTurn() != null && (excess(player) != action.getAmount()
                || !Objects.equals(action.getCleanupTurn(), game.getTurnNumber()))) {
            throw conflict("Cleanup requirements changed. Refresh the discard request.");
        }
        List<Long> selected = selection.cardIds();
        if (selected == null || selected.size() < action.getMinimumAmount() || selected.size() > action.getAmount()
                || selected.stream().anyMatch(Objects::isNull) || new HashSet<>(selected).size() != selected.size()
                || !new HashSet<>(ids(player.getHand())).containsAll(selected)) {
            throw bad("Choose distinct cards from the current hand within the requested range.");
        }
        GameMessage reply = messages.replyToAdminPrompt(game.getSlotKey(), seat,
                "Selected " + selected.size() + " card(s) to discard; administrator approval is required.",
                action.getGameMessageId());
        action.setResponseMessageId(reply.getId());
        action.setStackIds(encode(selected));
        action.setState(GameAction.State.RESPONDED);
        actions.flush();
        return view(game, action);
    }

    @Transactional
    public View resolve(String slotKey, int seat, long id, Resolution resolution, boolean approve) {
        GameSession game = lockGame(slotKey);
        GameAction action = find(game, seat, id);
        if (resolution == null || resolution.version() != action.getVersion()
                || (approve && action.getState() != GameAction.State.RESPONDED)) {
            throw conflict("The discard request has changed or has not been answered.");
        }
        String reason = resolution.reason() == null ? "" : resolution.reason().trim();
        if (reason.length() > 3500 || (!approve && reason.isBlank())) {
            throw bad("A denial reason of at most 3500 characters is required.");
        }
        if (approve) {
            Map<Long, String> commanderZones = commanders.locations(game);
            PlayerGameState player = player(game, seat);
            requireHand(action, player);
            if (action.getCleanupTurn() != null && (excess(player) != action.getAmount()
                    || !Objects.equals(action.getCleanupTurn(), game.getTurnNumber()))) {
                throw conflict("Cleanup requirements changed. Request a new choice.");
            }
            List<Long> selected = decode(action.getStackIds());
            if (selected.size() < action.getMinimumAmount() || selected.size() > action.getAmount()
                    || new HashSet<>(selected).size() != selected.size()
                    || !new HashSet<>(ids(player.getHand())).containsAll(selected)) {
                throw conflict("The selected cards are no longer valid.");
            }
            List<GameCardInstance> chosen = new ArrayList<>();
            for (Long cardId : selected) {
                chosen.add(player.getHand().stream().filter(card -> cardId.equals(card.getId())).findFirst().orElseThrow());
            }
            player.getHand().removeAll(chosen);
            entityManager.flush();
            for (GameCardInstance card : chosen) {
                card.setFaceDown(false);
                card.setInGraveyard(true);
                card.setInExile(false);
                card.setForetold(false);
                player.getGraveyard().add(card);
            }
            action.setState(GameAction.State.COMPLETED);
            entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
            commanders.observeSavedMoves(game, commanderZones, "Discard");
        } else {
            action.setState(GameAction.State.DISMISSED);
            action.setCleanupWaived(action.getCleanupTurn() != null);
            if (action.getResponseMessageId() == null) {
                GameMessage prompt = messageRecords.findForUpdate(action.getGameMessageId(), game.getId())
                        .orElseThrow(() -> conflict("The discard message is missing."));
                prompt.setStatus(GameMessage.Status.ANSWERED);
            }
        }
        action.setResolutionReason(reason);
        messages.send(game.getSlotKey(), GameMessage.Participant.ADMIN, GameMessage.Participant.player(seat),
                approve ? "Discard approved." : "Discard denied: " + reason, action.getResponseMessageId());
        actions.flush();
        return view(game, action);
    }

    private GameSession lockGame(String slotKey) {
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || !Objects.equals(game.getSlotKey(), slotKey)) {
            throw conflict("The active game has changed.");
        }
        return game;
    }

    private GameAction find(GameSession game, int seat, long id) {
        return actions.findByIdAndGameSessionIdAndPlayerSeatAndTypeAndStateIn(
                id, game.getId(), seat, GameAction.Type.DISCARD, PENDING)
                .orElseThrow(() -> conflict("The discard is no longer pending."));
    }

    private static PlayerGameState player(GameSession game, int seat) {
        return game.getPlayers().stream().filter(entry -> entry.getPlayerId() == seat).findFirst()
                .orElseThrow(() -> bad("The player is not in this game."));
    }

    private static void requireHand(GameAction action, PlayerGameState player) {
        if (!decode(action.getPreviewIds()).equals(ids(player.getHand()))) {
            throw conflict("The player's hand changed. Request a new discard.");
        }
    }

    private static View view(GameSession game, GameAction action) {
        return new View(action.getId(), game.getSlotKey(), action.getPlayerSeat(), action.getMinimumAmount(),
                action.getAmount(), action.getVersion(), action.getState(), decode(action.getStackIds()),
                action.getResolutionReason(),
                player(game, action.getPlayerSeat()).getHand().stream().map(card -> new Card(card.getId(),
                        card.getName(), card.getText(), card.getManaCostString(), card.getTypeLine())).toList(),
                action.getCleanupTurn());
    }

    private static List<Long> ids(List<GameCardInstance> cards) {
        return cards.stream().map(GameCardInstance::getId).toList();
    }

    private static String encode(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private static List<Long> decode(String ids) {
        return ids.isEmpty() ? List.of() : Arrays.stream(ids.split(",")).map(Long::valueOf).toList();
    }

    private static ResponseStatusException bad(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }

    private static ResponseStatusException conflict(String reason) {
        return new ResponseStatusException(HttpStatus.CONFLICT, reason);
    }
}
