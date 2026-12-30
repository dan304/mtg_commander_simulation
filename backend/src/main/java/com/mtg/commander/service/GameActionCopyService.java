package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.GameRulesDto;
import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessLeaseStatus;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.GameActionRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GameActionCopyService {
    private final GameActionRepository actions;
    private final AiAdminQueueItemRepository queue;
    private final GameMessageCopyService messages;
    private final DecisionCopyService decisionCopies;
    private final AccessRequestRepository requests;
    private final AccessLeaseRepository leases;
    private final PlayerSeatService seats;
    private final Clock clock;

    private record Copies(GameSession source, GameSession target, Map<Long, Long> cardIds,
            Map<Long, Long> messageIds, Map<Long, Long> requests, Map<Long, Long> leases,
            Map<Long, Long> queueItems) {
        Copies(GameSession source, GameSession target, Map<Long, Long> cardIds, Map<Long, Long> messageIds) {
            this(source, target, cardIds, messageIds, new HashMap<>(), new HashMap<>(), new HashMap<>());
        }
    }

    void validatePendingScryLibraries(GameSession session, Map<Integer, GameStateDto.PlayerStateDto> statesBySeat,
            GameRulesDto rules) {
        for (PlayerGameState player : session.getPlayers()) {
            if (actions.hasPendingLibraryAction(session.getId(), player.getPlayerId())
                    || actions.hasPendingDraw(session.getId(), player.getPlayerId())) {
                GameStateDto.PlayerStateDto submitted = statesBySeat.get(player.getPlayerId());
                List<Long> existing = player.getDeck().stream().map(GameCardInstance::getId).toList();
                List<Long> replacement = submitted == null || submitted.deck() == null ? List.of()
                        : submitted.deck().stream()
                                .filter((GameStateDto.CardInstanceDto card) ->
                                        !rules.manaRule().equals("HEARTSTONE") || !GameStateService.isLandCard(card))
                                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
                if (submitted == null || !existing.equals(replacement)) {
                    throw conflict("The library cannot change while this player has a pending library or draw action.");
                }
            }
        }
    }

    public GameActionCopyService(GameActionRepository actions, AiAdminQueueItemRepository queue,
            GameMessageCopyService messages, DecisionCopyService decisionCopies, AccessRequestRepository requests,
            AccessLeaseRepository leases, PlayerSeatService seats, Clock clock) {
        this.seats = seats;
        this.actions = actions;
        this.queue = queue;
        this.messages = messages;
        this.decisionCopies = decisionCopies;
        this.requests = requests;
        this.leases = leases;
        this.clock = clock;
    }

    public void rebaseHumanInteractions(GameSession session, GameStateDto previousState, GameStateDto savedState) {
        decisionCopies.rebaseHumanInteractions(session, previousState, savedState);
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
            boolean library = requiresUnchangedLibrary(action);
            if (!library && !requiresUnchangedHand(action)) {
                continue;
            }
            GameStateDto.PlayerStateDto submitted = state.players().stream()
                    .filter(entry -> entry.playerId() == action.getPlayerSeat()).findFirst()
                    .orElseThrow(() -> conflict("The pending action's player is missing."));
            List<GameCardInstance> original = library ? player(source, action.getPlayerSeat()).getDeck()
                    : player(source, action.getPlayerSeat()).getHand();
            List<GameStateDto.CardInstanceDto> submittedCards = library ? submitted.deck() : submitted.hand();
            if (submittedCards == null || !original.stream().map(GameCardInstance::getId).toList().equals(submittedCards.stream()
                            .map(GameStateDto.CardInstanceDto::gameInstanceId).toList())) {
                throw conflict(library ? "The library changed while a library action was pending."
                        : "The hand changed while a discard was pending.");
            }
        }
    }

    private static boolean requiresUnchangedLibrary(GameAction action) {
        return (action.getType() == GameAction.Type.SCRY || action.getType() == GameAction.Type.SURVEIL
                || action.getType() == GameAction.Type.DRAW || action.getType() == GameAction.Type.SEARCH_IN_DECK)
                && GameActionRepository.ACTIVE_STATES.contains(action.getState());
    }

    private static boolean requiresUnchangedHand(GameAction action) {
        return action.getType() == GameAction.Type.DISCARD && action.getState() != GameAction.State.COMPLETED
                && action.getState() != GameAction.State.DISMISSED;
    }

    @Transactional
    public void clearTarget(GameSession source, GameSession target) {
        if (sameSession(source, target)) {
            return;
        }
        decisionCopies.clear(source, target);
        actions.deleteAll(actions.findByGameSessionIdOrderByIdAsc(target.getId()));
        actions.flush();
        queue.deleteAll(queue.findByGameSessionIdOrderByIdDesc(target.getId()));
        queue.flush();
        leases.deleteAll(leases.findByGameSessionIdOrderByCreatedAtDesc(target.getId()));
        leases.flush();
        requests.deleteAll(requests.findByGameSessionIdOrderByCreatedAtDesc(target.getId()));
        requests.flush();
    }

    @Transactional
    public void copy(GameSession source, GameSession target, Map<Long, Long> cardIds) {
        GameStateCardCopy.preserveCommanders(source, target, cardIds);
        Map<Long, Long> messageIds = messages.copy(source, target);
        decisionCopies.copy(source, target, cardIds);
        if (source == null || source.isDefaultTemplate() || sameSession(source, target)) {
            return;
        }
        for (PlayerGameState to : target.getPlayers()) {
            source.getPlayers().stream().filter(from -> from.getPlayerId() == to.getPlayerId())
                    .findFirst().ifPresent(from -> to.setMaximumHandSize(from.getMaximumHandSize()));
        }
        Copies copies = new Copies(source, target, cardIds, messageIds);
        Set<Integer> humans = seats.listSeats().stream().filter(PlayerSeatDto::human)
                .map(PlayerSeatDto::seat).collect(Collectors.toSet());
        for (GameAction original : actions.findByGameSessionIdOrderByIdAsc(source.getId())) {
            if (isOutstanding(original, humans)) {
                copyAction(original, copies);
            }
        }
        // Requests and permissions that no action tracks yet must survive the copy as well.
        requests.findByGameSessionIdAndStatusOrderByCreatedAtAsc(source.getId(), AccessRequestStatus.PENDING)
                .forEach(request -> copyRequest(request.getId(), copies));
        leases.findByGameSessionIdAndStatusOrderByCreatedAtAsc(source.getId(), AccessLeaseStatus.ACTIVE)
                .forEach(lease -> copyLease(lease.getId(), copies));
        copyOutstandingQueueItems(copies);
    }

    private static boolean isOutstanding(GameAction action, Set<Integer> humans) {
        if (action.getState() == GameAction.State.DISMISSED) {
            return action.isCleanupWaived();
        }
        if (action.getState() != GameAction.State.COMPLETED) {
            return true;
        }
        // Results a human has not acknowledged yet are still waiting for that player.
        boolean unacknowledged = switch (action.getType()) {
            case DRAW -> !action.isDrawResultAcknowledged();
            case GAIN_LIFE, PAY_LIFE -> !action.isLifeResultAcknowledged();
            case COUNTERS -> !action.isCounterResultAcknowledged();
            default -> false;
        };
        return unacknowledged && humans.contains(action.getPlayerSeat());
    }

    private void copyAction(GameAction original, Copies copies) {
        GameAction copy = new GameAction();
        BeanUtils.copyProperties(original, copy, "id", "version", "gameSessionId");
        copy.setGameSessionId(copies.target().getId());
        boolean library = requiresUnchangedLibrary(original);
        boolean strict = library || requiresUnchangedHand(original);
        Map<Long, Long> cards = strict ? zoneMapping(original, copies, library) : copies.cardIds();
        if (original.isCleanupWaived()) {
            copy.setPreviewIds("");
            copy.setStackIds("");
        } else {
            copy.setPreviewIds(remap(original.getPreviewIds(), cards, strict));
            copy.setStackIds(remap(original.getStackIds(), cards, strict));
        }
        copy.setTopIds(remap(original.getTopIds(), cards, strict));
        copy.setBottomIds(remap(original.getBottomIds(), cards, strict));
        copy.setGraveyardIds(remap(original.getGraveyardIds(), cards, strict));
        copy.setSearchPrimaryIds(remap(original.getSearchPrimaryIds(), cards, strict));
        copy.setSearchFallbackIds(remap(original.getSearchFallbackIds(), cards, strict));
        // A card missing from the save keeps its old id, so it can no longer be targeted.
        if (original.getCounterTargetIds() != null) {
            copy.setCounterTargetIds(remap(original.getCounterTargetIds(), copies.cardIds(), false));
        }
        if (original.getCombatData() != null) {
            copy.setCombatData(CombatData.remap(original.getCombatData(), copies.cardIds()));
        }
        boolean commanderAbsent = false;
        if (original.getCommanderId() != null) {
            Long commanderId = copies.cardIds().get(original.getCommanderId());
            commanderAbsent = commanderId == null;
            copy.setCommanderId(commanderAbsent ? original.getCommanderId() : commanderId);
            if (commanderAbsent) {
                copy.setState(GameAction.State.DISMISSED);
                copy.setResolutionReason("The commander is absent from this save; the copied choice was cancelled.");
            }
        }
        copy.setSearchRequestId(copyRequest(original.getSearchRequestId(), copies));
        copy.setLifeRequestId(copyRequest(original.getLifeRequestId(), copies));
        copy.setCounterRequestId(copyRequest(original.getCounterRequestId(), copies));
        copy.setLeaseId(copyLease(original.getLeaseId(), copies));
        if (original.getLegacyQueueMessageId() != null) {
            copy.setLegacyQueueMessageId(copyActionQueueItem(original, copies));
        }
        copy.setGameMessageId(copiedMessage(copies, original.getGameMessageId()));
        copy.setResponseMessageId(copiedMessage(copies, original.getResponseMessageId()));
        if (commanderAbsent && copy.getGameMessageId() != null) {
            messages.completeCopiedPrompt(copies.target(), copy.getGameMessageId());
        }
        GameAction saved = actions.save(copy);
        if (saved.getResponseMessageId() != null) {
            messages.rewriteCopiedText(copies.target(), saved.getResponseMessageId(), text ->
                    CounterActionService.retargetPrompt(text, original.getId(), saved.getId(),
                            original.getLeaseId(), saved.getLeaseId(), original.getCounterTargetIds(),
                            saved.getCounterTargetIds()));
        }
    }

    private static Map<Long, Long> zoneMapping(GameAction action, Copies copies, boolean library) {
        PlayerGameState from = player(copies.source(), action.getPlayerSeat());
        PlayerGameState to = player(copies.target(), action.getPlayerSeat());
        List<GameCardInstance> oldCards = library ? from.getDeck() : from.getHand();
        List<GameCardInstance> newCards = library ? to.getDeck() : to.getHand();
        if (oldCards.size() != newCards.size()) {
            throw conflict("The pending action's cards changed.");
        }
        Map<Long, Long> cards = new HashMap<>();
        for (int index = 0; index < oldCards.size(); index++) {
            cards.put(oldCards.get(index).getId(), newCards.get(index).getId());
        }
        return cards;
    }

    private Long copyRequest(Long id, Copies copies) {
        if (id == null) {
            return null;
        }
        Long copied = copies.requests().get(id);
        if (copied != null) {
            return copied;
        }
        AccessRequest request = requests.findById(id)
                .orElseThrow(() -> conflict("The pending action's request is missing."));
        AccessRequest copy = new AccessRequest();
        BeanUtils.copyProperties(request, copy, "id", "version", "gameSessionId");
        copy.setGameSessionId(copies.target().getId());
        copied = requests.save(copy).getId();
        copies.requests().put(id, copied);
        pausePermissions(copies);
        return copied;
    }

    private Long copyLease(Long id, Copies copies) {
        if (id == null) {
            return null;
        }
        Long copied = copies.leases().get(id);
        if (copied != null) {
            return copied;
        }
        AccessLease lease = leases.findById(id)
                .orElseThrow(() -> conflict("The pending action's lease is missing."));
        AccessLease copy = new AccessLease();
        BeanUtils.copyProperties(lease, copy, "id", "version", "gameSessionId", "requestId");
        copy.setGameSessionId(copies.target().getId());
        copy.setRequestId(copyRequest(lease.getRequestId(), copies));
        copied = leases.save(copy).getId();
        copies.leases().put(id, copied);
        return copied;
    }

    // Activating the copy extends its permissions by the time since this moment.
    private void pausePermissions(Copies copies) {
        GameSession source = copies.source();
        if (!copies.target().isActiveGame()) {
            copies.target().setInactiveSince(source.isActiveGame() || source.getInactiveSince() == null
                    ? clock.instant() : source.getInactiveSince());
        }
    }

    private Long copyActionQueueItem(GameAction action, Copies copies) {
        AiAdminQueueItem item = queue.findByIdAndGameSessionId(
                action.getLegacyQueueMessageId(), copies.source().getId()).orElse(null);
        if (requiresUnchangedLibrary(action)) {
            if (item == null) {
                throw conflict("The pending scry's message is missing.");
            }
            if (!AiAdminQueueItem.STATUS_PENDING.equals(item.getStatus())) {
                throw conflict("The pending scry's message is no longer pending.");
            }
        }
        return item == null ? null : copyQueueItem(item, item.getStatus(), copies);
    }

    private void copyOutstandingQueueItems(Copies copies) {
        Set<Long> decisionMessages = decisionCopies.deliveryMessageIds(copies.source());
        queue.findByGameSessionIdOrderByIdDesc(copies.source().getId()).stream()
                .sorted(Comparator.comparing(AiAdminQueueItem::getId))
                .filter(item -> !decisionMessages.contains(item.getId()) && !copies.queueItems().containsKey(item.getId()))
                .filter(item -> !item.isAcknowledged() || (item.isHumanDirectMessage()
                        && !item.isHumanMessageAcknowledged()
                        && AiAdminQueueItem.STATUS_COMPLETED.equals(item.getStatus())))
                .forEach(item -> {
                    boolean inProgress = AiAdminQueueItem.STATUS_PENDING.equals(item.getStatus());
                    Long id = copyQueueItem(item, inProgress ? AiAdminQueueItem.STATUS_FAILED : item.getStatus(), copies);
                    if (inProgress) {
                        queue.findById(id).orElseThrow().setErrorMessage(
                                "This message was still being processed and was not completed in this save.");
                    }
                });
    }

    private Long copyQueueItem(AiAdminQueueItem item, String status, Copies copies) {
        AiAdminQueueItem copy = new AiAdminQueueItem();
        BeanUtils.copyProperties(item, copy, "id", "gameSessionId", "accessRequestId", "status");
        copy.setGameSessionId(copies.target().getId());
        copy.setStatus(status);
        copy.setAccessRequestId(copyRequest(item.getAccessRequestId(), copies));
        Long copied = queue.save(copy).getId();
        copies.queueItems().put(item.getId(), copied);
        return copied;
    }

    private static Long copiedMessage(Copies copies, Long id) {
        if (id == null) {
            return null;
        }
        Long copied = copies.messageIds().get(id);
        if (copied == null) {
            throw conflict("The pending action's message cannot be copied.");
        }
        return copied;
    }

    private static PlayerGameState player(GameSession game, int seat) {
        return game.getPlayers().stream().filter(entry -> entry.getPlayerId() == seat).findFirst()
                .orElseThrow(() -> conflict("The pending action's player is missing."));
    }

    private static String remap(String encoded, Map<Long, Long> cards, boolean strict) {
        if (encoded.isEmpty()) {
            return "";
        }
        return Arrays.stream(encoded.split(",")).map(id -> {
            Long copied = cards.get(Long.valueOf(id));
            if (copied == null && strict) {
                throw conflict("A pending action card cannot be copied.");
            }
            return copied == null ? id : copied.toString();
        }).collect(Collectors.joining(","));
    }

    private static boolean sameSession(GameSession source, GameSession target) {
        return source != null && Objects.equals(source.getId(), target.getId());
    }

    private static ResponseStatusException conflict(String reason) {
        return new ResponseStatusException(HttpStatus.CONFLICT, reason);
    }
}
