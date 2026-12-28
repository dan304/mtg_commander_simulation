package com.mtg.commander.service;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.GameActionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

@Service
public class SearchActionService extends GameActionService {
    private static final String SEARCH_PROMPT = "Search your library for up to %d card(s); destination: %s.";
    private static final String SEARCH_COMPLETED = "Library search completed: %d card(s) moved to %s.";
    private static final String SEARCH_STALE = "The library changed while the search was pending.";
    private static final String SEARCH_WAITING = "The search is waiting for the player's card selection.";

    public record Start(String slotKey, Long gameVersion, Integer seat, Integer amount,
                        LibrarySearchService.Spec options, List<Long> libraryIds) {}
    public record Request(String slotKey, int requesterSeat, int targetSeat, int amount,
                          String sourceCardName, String reason, LibrarySearchService.Spec options) {}
    public record Review(String slotKey, long version, String outcome, String reason, Integer amount,
                         Integer validMinutes, List<Long> typeIds, List<Long> cardIds) {}
    public record AdminView(View action, Long requestId, Long leaseId, Long messageId,
                            Long responseMessageId, String sourceCardName, String reason, Instant expiresAt,
                            List<CardView> library) {}
    public record Selection(long version, List<Long> cardIds) {}
    public record Completion(long previousGameVersion, long gameVersion, int seat, List<Long> libraryIds,
                             List<Long> handIds, List<Long> battlefieldIds, List<Long> landIds) {}
    public record CardView(long id, String name, String imagePath, String typeLine, String text) {}
    public record View(long id, String slotKey, int seat, int amount, long version,
                       LibrarySearchService.Spec options, List<CardView> primary, List<CardView> fallback,
                       List<CardView> selectedCards, List<Long> fallbackCandidateIds, int fallbackLimit,
                       List<Long> selected, boolean stale, String state) {}

    public record AiDeliveryRequested(String slotKey, long messageId) {}

    private final LibrarySearchService librarySearch;
    private final AccessLeaseRepository leases;
    private final AccessRecordService accessRecords;
    private final PublicGameEventService publicEvents;
    private final ApplicationEventPublisher events;
    private final PlayerSeatService seats;

    public SearchActionService(ActiveGameService activeGames, GameActionRepository actions,
            GameMessageService messages, EntityManager entityManager, Clock clock,
            LibrarySearchService librarySearch, AccessLeaseRepository leases, AccessRecordService accessRecords,
            PublicGameEventService publicEvents,
            ApplicationEventPublisher events, PlayerSeatService seats) {
        super(activeGames, actions, messages, entityManager, clock);
        this.librarySearch = librarySearch;
        this.leases = leases;
        this.accessRecords = accessRecords;
        this.publicEvents = publicEvents;
        this.events = events;
        this.seats = seats;
    }

    public LibrarySearchService.Spec validateOptions(LibrarySearchService.Spec options) {
        return librarySearch.validate(options);
    }

    @Transactional
    public AccessRequest request(Request request) {
        if (request == null) {
            throw bad("A search request is required.");
        }
        GameSession game = lockActiveGame(request.slotKey());
        requirePlayer(game, request.requesterSeat(), "The requester is not active.");
        requirePlayer(game, request.targetSeat(), "The target is not active.");
        requireNoPendingLibraryAction(game, request.targetSeat(), "The library already has a pending action.");
        if (actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream().anyMatch(action ->
                action.getType() == GameAction.Type.SEARCH_IN_DECK
                        && action.getPlayerSeat() == request.targetSeat()
                        && action.getState() == GameAction.State.PROPOSED)) {
            throw conflict("A search request for this library is already awaiting approval.");
        }
        return accessRecords.createSearchRequest(new AccessRecordService.NewRequest(request.requesterSeat(),
                request.targetSeat(), AccessScope.SEARCH_AND_MOVE, request.sourceCardName(), request.reason(),
                request.amount(), null), request.options());
    }

    @EventListener
    public void requested(AccessRecordService.SearchRequested event) {
        AccessRequest request = event.request();
        GameSession game = activeGameForUpdate("There is no active game.");
        if (!Objects.equals(game.getId(), request.getGameSessionId())) {
            throw conflict("The active game changed.");
        }
        PlayerGameState target = requirePlayer(game, request.getTargetSeat(), "The target is not active.");
        requireNoPendingLibraryAction(game, target.getPlayerId(), "The library already has a pending action.");
        if (actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream().anyMatch(action ->
                action.getType() == GameAction.Type.SEARCH_IN_DECK
                        && action.getPlayerSeat() == target.getPlayerId()
                        && action.getState() == GameAction.State.PROPOSED)) {
            throw conflict("A search request for this library is already awaiting approval.");
        }
        GameMessage message = messages.send(game.getSlotKey(), GameMessage.Participant.player(request.getRequesterSeat()),
                GameMessage.Participant.ADMIN, "Search lease requested: " + request.getRequestedAmount()
                        + " card(s) from player " + request.getTargetSeat() + "; source: "
                        + request.getSourceCardName() + "; reason: " + request.getReason() + ". "
                        + request.getSearchSpec(), null);
        createAction(game, target, GameAction.Type.SEARCH_IN_DECK, GameAction.State.PROPOSED,
                request.getRequestedAmount(), action -> {
                    action.setSearchRequestId(request.getId());
                    action.setSearchRequesterSeat(request.getRequesterSeat());
                    action.setSearchSpec(request.getSearchSpec());
                    action.setGameMessageId(message.getId());
                });
    }

    @EventListener
    public void decided(AccessRecordService.SearchDecided event) {
        AccessRequest request = event.request();
        GameSession game = activeGameForUpdate("There is no active game.");
        GameAction action = actions.findFirstByGameSessionIdAndSearchRequestIdOrderByIdAsc(
                game.getId(), request.getId()).orElseThrow(() -> conflict("The shared search request is missing."));
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (action.getState() != GameAction.State.PROPOSED) {
            throw conflict("The search request has already been decided.");
        }
        if (request.getStatus() != AccessRequestStatus.APPROVED) {
            GameMessage result = sendActionMessage(game.getSlotKey(), request.getRequesterSeat(),
                    "Search request " + request.getStatus().name().toLowerCase(Locale.ROOT) + ". "
                            + Objects.toString(request.getDecisionReason(), ""), action.getGameMessageId());
            result.setResponseRequired(false);
            action.setResponseMessageId(result.getId());
            action.setState(GameAction.State.DISMISSED);
            deliver(game, request.getRequesterSeat(), result);
            return;
        }
        if (event.leases().size() != 1) {
            throw bad("A shared search request requires exactly one bounded lease.");
        }
        AccessLease lease = event.leases().get(0);
        PlayerGameState target = requirePlayer(game, lease.getTargetSeat(), "The target is not active.");
        requireNoPendingLibraryAction(game, target.getPlayerId(), "The library already has a pending action.");
        configureLease(game, target, action, lease);
    }

    private void configureLease(GameSession game, PlayerGameState target, GameAction action, AccessLease lease) {
        LibrarySearchService.Spec options = librarySearch.read(lease.getSearchSpec(), LibrarySearchService.Spec.class);
        LibrarySearchService.Eligibility eligibility = librarySearch.read(lease.getSearchEligibility(),
                LibrarySearchService.Eligibility.class);
        LibrarySearchService.Candidates candidates = librarySearch.candidates(
                target.getDeck(), options, eligibility, lease.getMaxAmount());
        Long parent = action.getGameMessageId();
        GameMessage prompt = sendActionMessage(game.getSlotKey(), lease.getRequesterSeat(),
                SEARCH_PROMPT.formatted(lease.getMaxAmount(), options.destination())
                        + " Submit your selection for administrator approval.", parent);
        action.setState(GameAction.State.LEASED);
        action.setAmount(lease.getMaxAmount());
        action.setLeaseId(lease.getId());
        action.setLeaseUse(lease.getUsesConsumed());
        action.setSearchRequesterSeat(lease.getRequesterSeat());
        action.setPreviewIds(encodeIds(cardIds(target.getDeck())));
        action.setStackIds(encodeIds(candidateIds(candidates)));
        action.setSearchSpec(lease.getSearchSpec());
        action.setSearchPrimaryIds(encodeIds(cardIds(candidates.primary())));
        action.setSearchFallbackIds(encodeIds(cardIds(candidates.fallback())));
        action.setSearchFallbackLimit(candidates.fallbackLimit());
        action.setGameMessageId(prompt.getId());
        lease.setLibraryPreview(librarySearch.write(librarySearch.snapshot(target.getDeck(), candidates)));
        actions.flush();
        deliver(game, lease.getRequesterSeat(), prompt);
    }

    private void deliver(GameSession game, int seat, GameMessage message) {
        if (!requirePlayer(game, seat, "The requester is not active.").isHumanPlayer()) {
            events.publishEvent(new AiDeliveryRequested(game.getSlotKey(), message.getId()));
        }
    }

    @Transactional
    public View start(Start request) {
        if (request == null || request.seat() == null || request.amount() == null
                || request.options() == null || request.libraryIds() == null) {
            throw bad("A player, amount, search options and current library are required.");
        }
        GameSession game = lockActiveGame(request.slotKey());
        PlayerGameState player = requirePlayer(game, request.seat(), "The player is not active in this game.");
        if (request.gameVersion() == null || request.gameVersion() != game.getVersion()
                || !cardIds(player.getDeck()).equals(request.libraryIds())) {
            throw conflict("The game or library changed. Reload it before starting a search.");
        }
        if (request.amount() < 1 || request.amount() > 999) {
            throw bad("Choose a search amount between 1 and 999.");
        }
        if (!player.isHumanPlayer() && seats.listSeats().stream()
                .noneMatch(seat -> seat.seat() == request.seat() && !seat.human())) {
            throw bad("The AI player is not active in this game.");
        }
        requireNoPendingLibraryAction(game, request.seat(),
                "The library already has a pending action.");
        LibrarySearchService.Spec options = librarySearch.validate(request.options());
        LibrarySearchService.Eligibility eligibility = new LibrarySearchService.Eligibility(List.of(), List.of());
        LibrarySearchService.Candidates candidates = librarySearch.candidates(
                player.getDeck(), options, eligibility, request.amount());
        GameMessage prompt = sendActionMessage(game, request.seat(),
                SEARCH_PROMPT.formatted(request.amount(), options.destination()));
        GameAction action = createAction(game, player, GameAction.Type.SEARCH_IN_DECK, GameAction.State.LEASED,
                request.amount(), created -> {
                    created.setPreviewIds(encodeIds(cardIds(player.getDeck())));
                    created.setStackIds(encodeIds(candidateIds(candidates)));
                    created.setSearchSpec(librarySearch.write(options));
                    created.setSearchPrimaryIds(encodeIds(cardIds(candidates.primary())));
                    created.setSearchFallbackIds(encodeIds(cardIds(candidates.fallback())));
                    created.setSearchFallbackLimit(candidates.fallbackLimit());
                    created.setGameMessageId(prompt.getId());
                });
        if (!player.isHumanPlayer()) {
            events.publishEvent(new AiDeliveryRequested(game.getSlotKey(), prompt.getId()));
        }
        return view(game, player, action);
    }

    @Transactional
    public GameAction beginLease(GameSession game, PlayerGameState target, AccessLease lease,
            LibrarySearchService.Spec options, LibrarySearchService.Eligibility eligibility) {
        GameAction existing = actions.findByGameSessionIdAndLeaseIdAndLeaseUse(
                game.getId(), lease.getId(), lease.getUsesConsumed()).orElse(null);
        if (existing != null) {
            return existing;
        }
        requireNoPendingLibraryAction(game, target.getPlayerId(),
                "The library already has a pending action.");
        LibrarySearchService.Candidates candidates = librarySearch.candidates(
                target.getDeck(), options, eligibility, lease.getMaxAmount());
        GameMessage prompt = messages.information(game, lease.getRequesterSeat(),
                "Approved search preview for lease " + lease.getId() + "; choose up to "
                        + lease.getMaxAmount() + " card(s) for " + options.destination() + ".");
        return createAction(game, target, GameAction.Type.SEARCH_IN_DECK, GameAction.State.LEASED,
                lease.getMaxAmount(), action -> {
                    action.setLeaseId(lease.getId());
                    action.setLeaseUse(lease.getUsesConsumed());
                    action.setSearchRequesterSeat(lease.getRequesterSeat());
                    action.setPreviewIds(encodeIds(cardIds(target.getDeck())));
                    action.setStackIds(encodeIds(candidateIds(candidates)));
                    action.setSearchSpec(librarySearch.write(options));
                    action.setSearchPrimaryIds(encodeIds(cardIds(candidates.primary())));
                    action.setSearchFallbackIds(encodeIds(cardIds(candidates.fallback())));
                    action.setSearchFallbackLimit(candidates.fallbackLimit());
                    action.setGameMessageId(prompt.getId());
                });
    }

    @Transactional(readOnly = true)
    public List<View> pendingForHuman(String slotKey, int seat) {
        GameSession game = activeGame(slotKey);
        PlayerGameState player = requirePlayer(game, seat, "The player is not active in this game.");
        if (!player.isHumanPlayer()) {
            throw forbidden();
        }
        return searchesFor(game, seat).stream()
                .map(action -> view(game, requirePlayer(game, action.getPlayerSeat(), "The target is not active."),
                        action)).toList();
    }

    @Transactional(readOnly = true)
    public List<View> pendingForAi(long gameId, int seat) {
        GameSession game = activeGames.getActiveGame();
        if (!Objects.equals(game.getId(), gameId)) {
            throw conflict("The active game has changed.");
        }
        PlayerGameState player = requirePlayer(game, seat, "The player is not active in this game.");
        return searchesFor(game, seat).stream()
                .filter(action -> action.getState() == GameAction.State.LEASED
                        || action.getState() == GameAction.State.TRY_AGAIN)
                .map(action -> view(game, requirePlayer(game, action.getPlayerSeat(), "The target is not active."),
                        action)).toList();
    }

    private List<GameAction> searchesFor(GameSession game, int seat) {
        return actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(action -> action.getType() == GameAction.Type.SEARCH_IN_DECK && requester(action) == seat)
                .filter(action -> GameActionRepository.ACTIVE_STATES.contains(action.getState()))
                .toList();
    }

    @Transactional
    public View updateSelection(String slotKey, int seat, long actionId, Selection selection) {
        if (selection == null || selection.cardIds() == null) {
            throw bad("A search version and card selection are required.");
        }
        GameSession game = lockActiveGame(slotKey);
        GameAction action = findPending(game, seat, actionId);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        requireVersion(action, selection.version());
        requireEditable(action);
        requireLease(game, action);
        PlayerGameState player = requirePlayer(game, action.getPlayerSeat(), "The player is not active in this game.");
        validateSelection(action, player, selection.cardIds());
        action.setTopIds(encodeIds(selection.cardIds()));
        actions.flush();
        return view(game, player, action);
    }

    @Transactional
    public View complete(String slotKey, int seat, long actionId, long version) {
        GameSession game = lockActiveGame(slotKey);
        GameAction action = findPending(game, seat, actionId);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        requireVersion(action, version);
        submitSelection(game, action, decodeIds(action.getTopIds()));
        return view(game, requirePlayer(game, action.getPlayerSeat(), "The target is not active."), action);
    }

    @Transactional
    public View chooseForAi(int seat, long actionId, long version, List<Long> cardIds) {
        GameSession game = activeGameForUpdate("There is no active game.");
        GameAction action = findPending(game, seat, actionId);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        requireVersion(action, version);
        submitSelection(game, action, cardIds);
        return view(game, requirePlayer(game, action.getPlayerSeat(), "The target is not active."), action);
    }

    private void submitSelection(GameSession game, GameAction action, List<Long> selectedIds) {
        requireEditable(action);
        requireLease(game, action);
        if (selectedIds == null) {
            throw bad("A search selection is required.");
        }
        PlayerGameState target = requirePlayer(game, action.getPlayerSeat(), "The target is not active.");
        validateSelection(action, target, selectedIds);
        action.setTopIds(encodeIds(selectedIds));
        GameMessage response = replyToActionMessage(game.getSlotKey(), requester(action),
                "Search selection submitted for administrator approval: " + selectedIds.size()
                        + " card(s). Selected instance IDs in order: " + encodeIds(selectedIds) + ".",
                action.getGameMessageId());
        action.setResponseMessageId(response.getId());
        action.setState(GameAction.State.RESPONDED);
        actions.flush();
    }

    private static void requireEditable(GameAction action) {
        if (action.getState() != GameAction.State.LEASED && action.getState() != GameAction.State.TRY_AGAIN) {
            throw conflict("The search selection is already awaiting administrator approval.");
        }
    }

    private AccessLease requireLease(GameSession game, GameAction action) {
        if (action.getLeaseId() == null) {
            return null;
        }
        AccessLease lease = leases.findByIdForUpdate(action.getLeaseId()).orElseThrow(SearchActionService::forbidden);
        if (!Objects.equals(lease.getGameSessionId(), game.getId()) || lease.getRequesterSeat() != requester(action)
                || lease.getTargetSeat() != action.getPlayerSeat() || lease.getScope() != AccessScope.SEARCH_AND_MOVE
                || lease.getStatus() != com.mtg.commander.model.AccessLeaseStatus.ACTIVE
                || lease.getExpiresAt() == null || !lease.getExpiresAt().isAfter(clock.instant())
                || !Objects.equals(lease.getUsesConsumed(), action.getLeaseUse())
                || lease.getUsesConsumed() >= lease.getMaxUses()) {
            throw conflict("The search lease expired, was revoked or has already been used.");
        }
        return lease;
    }

    private static int requester(GameAction action) {
        return action.getSearchRequesterSeat() == null ? action.getPlayerSeat() : action.getSearchRequesterSeat();
    }

    @Transactional(readOnly = true)
    public List<AdminView> reviews(String slotKey) {
        GameSession game = activeGame(slotKey);
        return actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(action -> action.getType() == GameAction.Type.SEARCH_IN_DECK
                        && (action.getState() == GameAction.State.PROPOSED
                        || action.getState() == GameAction.State.RESPONDED))
                .map(action -> {
                    AccessRequest request = action.getSearchRequestId() == null ? null
                            : accessRecords.getRequestForRequester(action.getSearchRequestId(), requester(action));
                    AccessLease lease = action.getLeaseId() == null ? null
                            : leases.findById(action.getLeaseId()).orElseThrow(SearchActionService::forbidden);
                    PlayerGameState target = requirePlayer(game, action.getPlayerSeat(), "The target is not active.");
                    return new AdminView(view(game, target, action), action.getSearchRequestId(), action.getLeaseId(),
                            action.getGameMessageId(), action.getResponseMessageId(),
                            request == null ? "Administrator offer" : request.getSourceCardName(),
                            request == null ? "" : request.getReason(),
                            lease != null ? lease.getExpiresAt() : request == null ? null : request.getExpiresAt(),
                            action.getState() == GameAction.State.PROPOSED
                                    ? cardViews(target.getDeck(), cardIds(target.getDeck())) : List.of());
                }).toList();
    }

    @Transactional
    public Completion review(long id, Review review) {
        if (review == null || !List.of("APPROVE", "TRY_AGAIN", "DISMISS").contains(review.outcome())
                || review.reason() == null || review.reason().length() > 500) {
            throw bad("A review outcome, current version and reason of at most 500 characters are required.");
        }
        GameSession game = lockActiveGame(review.slotKey());
        GameAction action = actions.findById(id).filter(found -> Objects.equals(found.getGameSessionId(), game.getId())
                && found.getType() == GameAction.Type.SEARCH_IN_DECK).orElseThrow(SearchActionService::forbidden);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        requireVersion(action, review.version());
        if (action.getState() == GameAction.State.PROPOSED) {
            if (review.outcome().equals("TRY_AGAIN")) {
                throw bad("Approve or dismiss a search lease request.");
            }
            if (review.outcome().equals("DISMISS")) {
                accessRecords.deny(action.getSearchRequestId(), "human", review.reason());
            } else {
                if (review.amount() == null || review.amount() < 1 || review.amount() > action.getAmount()
                        || review.validMinutes() == null || review.validMinutes() < 1 || review.validMinutes() > 60
                        || review.typeIds() == null || review.cardIds() == null) {
                    throw bad("Review the amount, expiry and explicit search eligibility.");
                }
                accessRecords.approve(action.getSearchRequestId(), "human", List.of(
                        new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, action.getPlayerSeat(),
                                review.amount(), "LIBRARY", null, Duration.ofMinutes(review.validMinutes()), 1,
                                review.typeIds(), review.cardIds())), review.reason());
            }
            return null;
        }
        if (action.getState() != GameAction.State.RESPONDED) {
            throw conflict("The search has no submitted selection awaiting review.");
        }
        if (!review.outcome().equals("APPROVE")) {
            if (review.reason().isBlank()) {
                throw bad("Explain why the search selection needs revision or dismissal.");
            }
            GameMessage result = sendActionMessage(game.getSlotKey(), requester(action),
                    (review.outcome().equals("TRY_AGAIN") ? "Search selection needs revision: "
                            : "Search dismissed: ") + review.reason(), action.getResponseMessageId());
            action.setGameMessageId(result.getId());
            action.setResponseMessageId(null);
            action.setResolutionReason(review.reason());
            action.setState(review.outcome().equals("TRY_AGAIN")
                    ? GameAction.State.TRY_AGAIN : GameAction.State.DISMISSED);
            result.setResponseRequired(review.outcome().equals("TRY_AGAIN"));
            if (review.outcome().equals("DISMISS") && action.getLeaseId() != null) {
                AccessLease lease = leases.findByIdForUpdate(action.getLeaseId()).orElseThrow(SearchActionService::forbidden);
                if (lease.getStatus() == com.mtg.commander.model.AccessLeaseStatus.ACTIVE) {
                    accessRecords.revoke(lease.getId());
                }
            }
            actions.flush();
            deliver(game, requester(action), result);
            return null;
        }
        requireLease(game, action);
        PlayerGameState target = requirePlayer(game, action.getPlayerSeat(), "The target is not active.");
        validateSelection(action, target, decodeIds(action.getTopIds()));
        if (action.getLeaseId() != null) {
            accessRecords.consume(action.getLeaseId(), requester(action));
        }
        return apply(game, target, action);
    }

    @Transactional
    public GameAction choiceByLease(long leaseId, int seat, List<Long> selectedIds) {
        GameSession game = activeGameForUpdate("There is no active game.");
        AccessLease lease = leases.findByIdForUpdate(leaseId).orElseThrow(SearchActionService::forbidden);
        GameAction action = leaseAction(game, leaseId, lease.getUsesConsumed());
        if (requester(action) != seat) {
            throw forbidden();
        }
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        submitSelection(game, action, selectedIds);
        return action;
    }

    private Completion apply(GameSession game, PlayerGameState player, GameAction action) {
        return apply(game, player, action, decodeIds(action.getTopIds()));
    }

    private Completion apply(GameSession game, PlayerGameState player, GameAction action, List<Long> selectedIds) {
        if (selectedIds == null) {
            throw bad("A search selection is required.");
        }
        long previousVersion = game.getVersion();
        validateSelection(action, player, selectedIds);
        LibrarySearchService.Spec options = librarySearch.read(action.getSearchSpec(),
                LibrarySearchService.Spec.class);
        List<Long> currentLibrary = cardIds(player.getDeck());
        if (!currentLibrary.equals(decodeIds(action.getPreviewIds()))) {
            throw conflict(SEARCH_STALE);
        }

        List<GameCardInstance> selected = resolve(player.getDeck(), selectedIds);
        List<GameCardInstance> remaining = new ArrayList<>(player.getDeck());
        remaining.removeAll(selected);
        if (options.shuffle()) {
            java.util.Collections.shuffle(remaining);
        }
        switch (options.destination()) {
            case "LIBRARY_TOP" -> remaining.addAll(0, selected);
            case "LIBRARY_BOTTOM" -> remaining.addAll(selected);
            default -> { }
        }
        replaceLibrary(player, remaining);
        switch (options.destination()) {
            case "HAND" -> selected.forEach(card -> move(card, player.getHand()));
            case "BATTLEFIELD" -> selected.forEach(card -> {
                card.setTapped(options.tapped());
                card.setSummoningSick(true);
                move(card, isLand(card) ? player.getLands() : player.getBattlefield());
            });
            default -> { }
        }
        if (options.reveal() && !selected.isEmpty()) {
            String names = selected.stream().map(GameCardInstance::getName)
                    .collect(java.util.stream.Collectors.joining(", "));
            publicEvents.recordAutomatic(game, "Player " + player.getPlayerId() + " revealed " + names
                    + " from their library.");
        }

        GameMessage response = sendActionMessage(game.getSlotKey(), requester(action),
                SEARCH_COMPLETED.formatted(selected.size(), options.destination().toLowerCase(Locale.ROOT)),
                action.getResponseMessageId());
        response.setResponseRequired(false);
        action.setResponseMessageId(response.getId());
        action.setState(GameAction.State.COMPLETED);
        action.setResolutionReason(SEARCH_COMPLETED.formatted(selected.size(), options.destination()));
        deliver(game, requester(action), response);
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return new Completion(previousVersion, game.getVersion(), player.getPlayerId(), cardIds(player.getDeck()),
                cardIds(player.getHand()), cardIds(player.getBattlefield()), cardIds(player.getLands()));
    }

    private void validateSelection(GameAction action, PlayerGameState player, List<Long> selectedIds) {
        if (action.getSearchSpec() == null || selectedIds.size() > action.getAmount()
                || selectedIds.stream().anyMatch(Objects::isNull)
                || new HashSet<>(selectedIds).size() != selectedIds.size()) {
            throw bad("Select distinct cards within the permitted search amount.");
        }
        List<Long> primary = decodeIds(action.getSearchPrimaryIds());
        List<Long> fallback = decodeIds(action.getSearchFallbackIds());
        if (selectedIds.stream().anyMatch(id -> !primary.contains(id) && !fallback.contains(id))
                || selectedIds.stream().filter(fallback::contains).count() > action.getSearchFallbackLimit()) {
            throw bad("A selected card is outside the approved candidates or fallback limit.");
        }
        if (!cardIds(player.getDeck()).equals(decodeIds(action.getPreviewIds()))) {
            throw conflict(SEARCH_STALE);
        }
        LibrarySearchService.Spec options = librarySearch.read(action.getSearchSpec(),
                LibrarySearchService.Spec.class);
        if ("BATTLEFIELD".equals(options.destination()) && resolve(player.getDeck(), selectedIds).stream()
                .anyMatch(card -> !isPermanent(card))) {
            throw bad("Only permanent cards can be moved to the battlefield.");
        }
    }

    private View view(GameSession game, PlayerGameState player, GameAction action) {
        LibrarySearchService.Spec options = librarySearch.read(action.getSearchSpec(),
                LibrarySearchService.Spec.class);
        List<Long> preview = decodeIds(action.getPreviewIds());
        List<Long> primary = decodeIds(action.getSearchPrimaryIds());
        List<Long> fallback = decodeIds(action.getSearchFallbackIds());
        boolean hidden = action.getState() == GameAction.State.PROPOSED;
        boolean stale = !hidden && !cardIds(player.getDeck()).equals(preview);
        if (!hidden && action.getLeaseId() != null) {
            AccessLease lease = leases.findById(action.getLeaseId()).orElseThrow(SearchActionService::forbidden);
            stale |= lease.getStatus() != com.mtg.commander.model.AccessLeaseStatus.ACTIVE
                    || lease.getExpiresAt() == null || !lease.getExpiresAt().isAfter(clock.instant())
                    || !Objects.equals(lease.getUsesConsumed(), action.getLeaseUse());
        }
        List<Long> selected = decodeIds(action.getTopIds());
        return new View(action.getId(), game.getSlotKey(), requester(action), action.getAmount(),
                action.getVersion(), options,
                stale || hidden ? List.of() : cardViews(player.getDeck(), primary.stream()
                        .filter(id -> !selected.contains(id)).toList()),
                stale || hidden ? List.of() : cardViews(player.getDeck(), fallback.stream()
                        .filter(id -> !selected.contains(id)).toList()),
                stale || hidden ? List.of() : cardViews(player.getDeck(), selected),
                fallback, action.getSearchFallbackLimit(), selected, stale, action.getState().name());
    }

    private GameAction findPending(GameSession game, int seat, long id) {
        return actions.findById(id)
                .filter(action -> Objects.equals(action.getGameSessionId(), game.getId())
                        && action.getType() == GameAction.Type.SEARCH_IN_DECK && requester(action) == seat
                        && GameActionRepository.ACTIVE_STATES.contains(action.getState()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pending search not found."));
    }

    private GameAction leaseAction(GameSession game, long leaseId, int use) {
        return actions.findByGameSessionIdAndLeaseIdAndLeaseUse(game.getId(), leaseId, use)
                .filter(action -> action.getType() == GameAction.Type.SEARCH_IN_DECK)
                .orElseThrow(() -> conflict("The persisted search action is missing."));
    }

    private static void requireVersion(GameAction action, long version) {
        if (action.getVersion() != version) {
            throw conflict("The search changed. Review the current selection.");
        }
    }

    private static List<Long> candidateIds(LibrarySearchService.Candidates candidates) {
        List<Long> result = new ArrayList<>(cardIds(candidates.primary()));
        result.addAll(cardIds(candidates.fallback()));
        return result;
    }

    private static List<CardView> cardViews(List<GameCardInstance> library, List<Long> ids) {
        return resolve(library, ids).stream().map(card -> new CardView(card.getId(), card.getName(),
                card.getCatalogCard() == null ? null : CardArtPaths.safeFilename(card.getCatalogCard().getImagePath()),
                card.getTypeLine(), card.getText())).toList();
    }

    private static List<GameCardInstance> resolve(List<GameCardInstance> library, List<Long> ids) {
        return ids.stream().map(id -> library.stream().filter(card -> Objects.equals(card.getId(), id)).findFirst()
                .orElseThrow(() -> conflict(SEARCH_STALE))).toList();
    }

    private void replaceLibrary(PlayerGameState player, List<GameCardInstance> cards) {
        player.getDeck().clear();
        entityManager.flush();
        player.getDeck().addAll(cards);
    }

    private static void move(GameCardInstance card, List<GameCardInstance> destination) {
        card.setFaceDown(false);
        destination.add(card);
    }

    private static boolean isPermanent(GameCardInstance card) {
        String type = card.getTypeLine() == null ? "" : card.getTypeLine().split("\\s+[—–-]\\s+", 2)[0]
                .toLowerCase(Locale.ROOT);
        return Pattern.compile("\\b(land|creature|artifact|enchantment|planeswalker|battle)\\b")
                .matcher(type).find();
    }

    private static boolean isLand(GameCardInstance card) {
        return card.getTypeLine() != null && Pattern.compile("(?i)\\bland\\b")
                .matcher(card.getTypeLine().split("\\s+[—–-]\\s+", 2)[0]).find();
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "This action is not available to the player.");
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
