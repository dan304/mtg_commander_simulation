package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessLeaseStatus;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.GameActionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.time.Clock;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Spends approved leases: read scopes return their hidden payload exactly once, action scopes apply one
 * validated zone change. Every request is validated completely before the lease is spent or any card moves.
 */
@Service
public class AiLeaseService {
    private final ActiveGameService activeGameService;
    private final AccessRecordService accessRecords;
    private final AccessLeaseRepository leases;
    private final EntityManager entityManager;
    private final AiMemoryService memory;
    private final Clock clock;
    private final LibrarySearchService searches;
    private final PublicGameEventService publicEvents;
    private final GameActionRepository pendingScries;
    private final ScryActionService scries;
    private final DrawActionService draws;
    private final SearchActionService searchActions;

    public AiLeaseService(ActiveGameService activeGameService, AccessRecordService accessRecords,
                          AccessLeaseRepository leases, EntityManager entityManager,
                          AiMemoryService memory, Clock clock, LibrarySearchService searches,
                          PublicGameEventService publicEvents, GameActionRepository pendingScries,
                          ScryActionService scries, DrawActionService draws, SearchActionService searchActions) {
        this.activeGameService = activeGameService;
        this.accessRecords = accessRecords;
        this.leases = leases;
        this.entityManager = entityManager;
        this.memory = memory;
        this.clock = clock;
        this.searches = searches;
        this.publicEvents = publicEvents;
        this.pendingScries = pendingScries;
        this.scries = scries;
        this.draws = draws;
        this.searchActions = searchActions;
    }

    public record HiddenPayload(long leaseId, AccessScope scope, int targetSeat, String zone,
                                List<AiGameDtos.PrivateCard> cards) {
    }

    /** Card instance IDs the AI chose; which fields apply depends on the lease scope. */
    public record Resolution(Integer amount, List<Long> cardIds, List<Long> keepOnTop, List<Long> bottom,
                             List<Long> graveyard) {
    }

    private record Plan(int moved, Runnable apply) {
    }

    public record ResolutionResult(long leaseId, AccessScope scope, int cardsMoved, long gameVersion,
                                    List<String> drawnCardNames) {
    }

    public record LibraryPreview(long leaseId, AccessScope scope, int targetSeat,
                                 List<AiGameDtos.PrivateCard> cards) {}
    public record SearchPreview(long leaseId, int targetSeat, int maxAmount, LibrarySearchService.Spec options,
                                List<AiGameDtos.PrivateCard> primary, List<AiGameDtos.PrivateCard> fallback,
                                int fallbackLimit, boolean stale, String message) {}
    public record SearchChoice(int use, int targetSeat, LibrarySearchService.Spec options,
                               List<AiGameDtos.PrivateCard> cards) {}

    @Transactional
    public void previewLibrary(long leaseId, int requesterSeat) {
        GameSession game = activeGameService.activeGameForUpdate()
                .orElseThrow(AiLeaseService::forbidden);
        AccessLease lease = usableActionLibraryLease(leaseId, requesterSeat);
        if (lease.getLibraryPreview() != null) {
            if (lease.getScope() == AccessScope.SEARCH_AND_MOVE) {
                searchActions.pendingForAi(game.getId(), requesterSeat);
                return;
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This lease already has a library preview.");
        }
        PlayerGameState target = requirePlayer(lease.getTargetSeat());
        if (lease.getScope() == AccessScope.SEARCH_AND_MOVE) {
            LibrarySearchService.Spec spec = searches.read(lease.getSearchSpec(), LibrarySearchService.Spec.class);
            LibrarySearchService.Eligibility eligibility = searches.read(lease.getSearchEligibility(),
                    LibrarySearchService.Eligibility.class);
            LibrarySearchService.Candidates candidates = searches.candidates(
                    target.getDeck(), spec, eligibility, lease.getMaxAmount());
            lease.setLibraryPreview(searches.write(searches.snapshot(target.getDeck(), candidates)));
            searchActions.beginLease(game, target, lease, spec, eligibility);
        } else {
            lease.setLibraryPreview(ids(target.getDeck().stream().limit(lease.getMaxAmount()).toList()));
            if (isLibraryChoice(lease.getScope())) {
                scries.beginLease(game, target, lease.getMaxAmount(), requesterSeat, leaseId, lease.getUsesConsumed(),
                        lease.getScope() == AccessScope.SURVEIL ? GameAction.Type.SURVEIL : GameAction.Type.SCRY);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<ScryActionService.AiView> pendingScryActions(long gameId, int requesterSeat) {
        return scries.aiPending(gameId, requesterSeat);
    }

    @Transactional(readOnly = true)
    public List<ScryActionService.AiView> pendingSurveilActions(long gameId, int requesterSeat) {
        return scries.aiPending(gameId, requesterSeat, GameAction.Type.SURVEIL);
    }

    @Transactional(readOnly = true)
    public List<DrawActionService.View> pendingDrawActions(long gameId, int requesterSeat) {
        return draws.pendingForAi(gameId, requesterSeat);
    }

    @Transactional(readOnly = true)
    public List<SearchActionService.View> pendingSearchActions(long gameId, int requesterSeat) {
        return searchActions.pendingForAi(gameId, requesterSeat);
    }

    @Transactional
    public SearchActionService.View chooseSearchAction(int seat, long actionId, long version,
            List<Long> cardIds) {
        return searchActions.chooseForAi(seat, actionId, version, cardIds);
    }

    @Transactional
    public GameAction submitSearchChoice(int seat, long leaseId, List<Long> cardIds) {
        return searchActions.choiceByLease(leaseId, seat, cardIds);
    }

    @Transactional
    public DrawActionService.View drawChoice(int seat, long actionId, long version, boolean draw) {
        return draws.chooseForAi(seat, actionId, version, draw);
    }

    @Transactional(readOnly = true)
    public List<SearchPreview> searchPreviews(long gameId, int requesterSeat) {
        if (!Objects.equals(activeGameService.getActiveGame().getId(), gameId)) {
            throw forbidden();
        }
        return leases.findByGameSessionIdAndRequesterSeatAndStatusOrderByCreatedAtAsc(
                        gameId, requesterSeat, AccessLeaseStatus.ACTIVE).stream()
                .filter(lease -> lease.getScope() == AccessScope.SEARCH_AND_MOVE
                        && lease.getLibraryPreview() != null && lease.getExpiresAt().isAfter(clock.instant())
                        && lease.getUsesConsumed() < lease.getMaxUses())
                .map(lease -> searchPreview(lease, requirePlayer(lease.getTargetSeat())))
                .toList();
    }

    private SearchPreview searchPreview(AccessLease lease, PlayerGameState target) {
        LibrarySearchService.Spec spec = searches.read(lease.getSearchSpec(), LibrarySearchService.Spec.class);
        LibrarySearchService.Eligibility eligibility = searches.read(lease.getSearchEligibility(),
                LibrarySearchService.Eligibility.class);
        LibrarySearchService.Candidates candidates = searches.candidates(target.getDeck(), spec, eligibility,
                lease.getMaxAmount());
        LibrarySearchService.Snapshot snapshot = searches.read(lease.getLibraryPreview(),
                LibrarySearchService.Snapshot.class);
        if (!snapshot.equals(searches.snapshot(target.getDeck(), candidates))) {
            return new SearchPreview(lease.getId(), lease.getTargetSeat(), lease.getMaxAmount(), spec,
                    List.of(), List.of(), 0, true,
                    "The library changed. Ask the administrator to revoke this lease and grant a new search request.");
        }
        String message = "FILTERED".equals(spec.mode()) && candidates.fallbackLimit() > 0
                ? "Fewer filtered matches than the approved amount; fallback may supply up to "
                        + candidates.fallbackLimit() + " additional cards."
                : "Choose from the approved candidates.";
        return new SearchPreview(lease.getId(), lease.getTargetSeat(), lease.getMaxAmount(), spec,
                candidates.primary().stream().map(AiLeaseService::privateCard).toList(),
                candidates.fallback().stream().map(AiLeaseService::privateCard).toList(), candidates.fallbackLimit(),
                false, message);
    }

    @Transactional
    public SearchChoice validateSearchChoice(long leaseId, int requesterSeat, List<Long> cardIds) {
        AccessLease lease = usableActionLibraryLease(leaseId, requesterSeat);
        if (lease.getScope() != AccessScope.SEARCH_AND_MOVE || lease.getLibraryPreview() == null) {
            throw badRequest("An approved search preview is required.");
        }
        PlayerGameState target = requirePlayer(lease.getTargetSeat());
        SearchPreview preview = searchPreview(lease, target);
        if (preview.stale()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The search preview is stale.");
        }
        if (cardIds == null || cardIds.size() > lease.getMaxAmount()
                || cardIds.stream().anyMatch(Objects::isNull) || new HashSet<>(cardIds).size() != cardIds.size()) {
            throw badRequest("Select distinct cards within the approved amount.");
        }
        List<Long> primary = preview.primary().stream().map(AiGameDtos.PrivateCard::instanceId).toList();
        List<Long> fallback = preview.fallback().stream().map(AiGameDtos.PrivateCard::instanceId).toList();
        if (cardIds.stream().anyMatch(id -> !primary.contains(id) && !fallback.contains(id))
                || cardIds.stream().filter(fallback::contains).count() > preview.fallbackLimit()) {
            throw badRequest("Every card must be in the approved search candidates and fallback limit.");
        }
        List<GameCardInstance> chosen = select(target.getDeck(), cardIds, lease.getMaxAmount());
        if ("BATTLEFIELD".equals(preview.options().destination()) && chosen.stream().anyMatch(card ->
                !isPermanent(card))) {
            throw badRequest("Only permanent cards can be moved to the battlefield.");
        }
        return new SearchChoice(lease.getUsesConsumed(), lease.getTargetSeat(), preview.options(),
                chosen.stream().map(AiLeaseService::privateCard).toList());
    }

    private static boolean isPermanent(GameCardInstance card) {
        String type = card.getTypeLine() == null ? "" : card.getTypeLine().split("\\s+[—–-]\\s+", 2)[0]
                .toLowerCase(Locale.ROOT);
        return java.util.regex.Pattern.compile("\\b(land|creature|artifact|enchantment|planeswalker|battle)\\b")
                .matcher(type).find();
    }

    private static boolean isLand(GameCardInstance card) {
        return card.getTypeLine() != null && java.util.regex.Pattern.compile("(?i)\\bland\\b")
                .matcher(card.getTypeLine().split("\\s+[—–-]\\s+", 2)[0]).find();
    }

    @Transactional(readOnly = true)
    public List<LibraryPreview> libraryPreviews(long gameId, int requesterSeat) {
        if (!Objects.equals(activeGameService.getActiveGame().getId(), gameId)) {
            throw forbidden();
        }
        return leases.findByGameSessionIdAndRequesterSeatAndStatusOrderByCreatedAtAsc(
                        gameId, requesterSeat, AccessLeaseStatus.ACTIVE).stream()
                .filter(lease -> isLibraryChoice(lease.getScope()) && lease.getLibraryPreview() != null
                        && lease.getExpiresAt().isAfter(clock.instant())
                        && lease.getUsesConsumed() < lease.getMaxUses())
                .filter(lease -> previewMatches(lease, requirePlayer(lease.getTargetSeat())))
                .map(lease -> new LibraryPreview(lease.getId(), lease.getScope(), lease.getTargetSeat(),
                        requirePlayer(lease.getTargetSeat()).getDeck().stream()
                                .limit(lease.getMaxAmount()).map(AiLeaseService::privateCard).toList()))
                .toList();
    }

    @Transactional
    public int validateLibraryChoice(long leaseId, int requesterSeat, List<Long> keep, List<Long> other) {
        GameSession game = activeGameService.activeGameForUpdate()
                .orElseThrow(AiLeaseService::forbidden);
        AccessLease lease = usableLibraryLease(leaseId, requesterSeat);
        PlayerGameState target = requirePlayer(lease.getTargetSeat());
        if (lease.getLibraryPreview() == null || !previewMatches(lease, target)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The library preview is missing or stale.");
        }
        GameAction action = scries.leaseAction(game.getId(), leaseId, lease.getUsesConsumed());
        scries.selectLease(game, target, action, requesterSeat, keep, other);
        return lease.getUsesConsumed();
    }

    @Transactional
    public void rejectLibraryChoice(long leaseId, int requesterSeat, List<Long> keep, List<Long> other, String reason) {
        GameSession game = activeGameService.activeGameForUpdate().orElseThrow(AiLeaseService::forbidden);
        AccessLease lease = usableLibraryLease(leaseId, requesterSeat);
        scries.rejectLease(game, scries.leaseAction(game.getId(), leaseId, lease.getUsesConsumed()),
                requesterSeat, reason, keep, other);
    }

    @Transactional
    public void executeLibraryChoice(long leaseId, int requesterSeat, int expectedUse,
                                     List<Long> keep, List<Long> other) {
        GameSession game = activeGameService.activeGameForUpdate()
                .orElseThrow(AiLeaseService::forbidden);
        AccessLease current = usableLibraryLease(leaseId, requesterSeat);
        if (current.getUsesConsumed() != expectedUse) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The lease has already been used.");
        }
        GameAction action = scries.leaseAction(game.getId(), leaseId, expectedUse);
        accessRecords.consume(leaseId, requesterSeat);
        scries.applyLease(game, requirePlayer(current.getTargetSeat()), action, requesterSeat, keep, other);
        current.setLibraryPreview(null);
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
    }

    private AccessLease usableLibraryLease(long leaseId, int requesterSeat) {
        AccessLease lease = usableActionLibraryLease(leaseId, requesterSeat);
        if (!isLibraryChoice(lease.getScope())) {
            throw badRequest("This lease does not permit scry or surveil.");
        }
        return lease;
    }

    private AccessLease usableActionLibraryLease(long leaseId, int requesterSeat) {
        AccessLease lease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AiLeaseService::forbidden);
        if (!Objects.equals(lease.getGameSessionId(), activeGameService.getActiveGame().getId())
                || lease.getStatus() != AccessLeaseStatus.ACTIVE || lease.getExpiresAt() == null
                || !lease.getExpiresAt().isAfter(clock.instant()) || lease.getUsesConsumed() >= lease.getMaxUses()) {
            throw forbidden();
        }
        if (!isLibraryChoice(lease.getScope()) && lease.getScope() != AccessScope.SEARCH_AND_MOVE) {
            throw badRequest("This lease does not permit a library preview.");
        }
        requireZone(lease, "LIBRARY");
        return lease;
    }

    private static boolean isLibraryChoice(AccessScope scope) {
        return scope == AccessScope.SCRY || scope == AccessScope.SURVEIL;
    }

    private static String ids(List<GameCardInstance> cards) {
        return cards.stream().map(card -> Long.toString(card.getId())).collect(Collectors.joining(","));
    }

    private static boolean previewMatches(AccessLease lease, PlayerGameState target) {
        return lease.getLibraryPreview().equals(ids(target.getDeck().stream()
                .limit(lease.getMaxAmount()).toList()));
    }

    @Transactional
    public ResolutionResult resolveDraw(long leaseId, int requesterSeat, int amount) {
        DrawActionService.View result = draws.resolveLease(leaseId, requesterSeat, amount);
        return new ResolutionResult(leaseId, AccessScope.DRAW, result.amount(),
                activeGameService.getActiveGame().getVersion(),
                result.drawnCards().stream().map(DrawActionService.Card::name).toList());
    }

    @Transactional
    public ResolutionResult resolveDirect(long leaseId, int requesterSeat, Resolution input) {
        AccessLease lease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AiLeaseService::forbidden);
        if (lease.getScope() == AccessScope.SCRY || lease.getScope() == AccessScope.SURVEIL
                || lease.getScope() == AccessScope.SEARCH_AND_MOVE) {
            throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                    "This action cannot be resolved directly; a separately approved choice is required.");
        }
        if (lease.getScope() == AccessScope.DRAW) {
            return resolveDraw(leaseId, requesterSeat, input == null || input.amount() == null ? 1 : input.amount());
        }
        return resolve(leaseId, requesterSeat, input);
    }

    @Transactional
    public HiddenPayload consumeRead(long leaseId, int requesterSeat) {
        AccessLease lease = leases.findById(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AiLeaseService::forbidden);
        if (lease.getScope().isAction()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "This lease changes the game; use the resolve endpoint.");
        }
        PlayerGameState target = requirePlayer(lease.getTargetSeat());
        List<GameCardInstance> visible = switch (lease.getScope()) {
            case HAND_VIEW -> List.copyOf(target.getHand());
            case LIBRARY_TOP_N -> target.getDeck().stream().limit(lease.getMaxAmount()).toList();
            default -> matching(target.getDeck(), lease).stream().limit(lease.getMaxAmount()).toList();
        };
        String zone = lease.getScope() == AccessScope.HAND_VIEW ? "HAND" : "LIBRARY";
        requireZone(lease, zone);

        accessRecords.consume(leaseId, requesterSeat);
        List<AiGameDtos.PrivateCard> cards = visible.stream().map(AiLeaseService::privateCard).toList();
        GameSession game = activeGameService.getActiveGame();
        memory.recordObservation(game, requesterSeat, lease.getTargetSeat(),
                accessRecords.getSourceCardName(lease.getRequestId()), zone, cards);
        return new HiddenPayload(leaseId, lease.getScope(), lease.getTargetSeat(), zone, cards);
    }

    @Transactional
    public ResolutionResult resolve(long leaseId, int requesterSeat, Resolution input) {
        AccessLease requestedLease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AiLeaseService::forbidden);
        if (requestedLease.getScope() == AccessScope.DRAW) {
            int amount = input == null || input.amount() == null ? 1 : input.amount();
            return resolveDraw(leaseId, requesterSeat, amount);
        }
        AccessLease lease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AiLeaseService::forbidden);
        if (isLibraryChoice(lease.getScope())) {
            throw badRequest("Scry and surveil require a persisted preview and a separately approved choice.");
        }
        if (!lease.getScope().isAction()) {
            throw badRequest("This lease only reveals information; use the consume endpoint.");
        }
        GameSession game = activeGameService.getActiveGame();
        if (!game.getId().equals(lease.getGameSessionId())) {
            throw forbidden();
        }
        if (lease.getScope() != AccessScope.DISCARD) {
            entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
            requireLibraryUnlocked(game, lease.getTargetSeat());
        }
        PlayerGameState target = requirePlayer(lease.getTargetSeat());
        Resolution request = input == null ? new Resolution(null, null, null, null, null) : input;

        Plan plan = switch (lease.getScope()) {
            case DRAW -> throw new IllegalStateException("Draw leases must use the shared draw action service.");
            case DISCARD -> planDiscard(lease, target, request);
            case SEARCH_AND_MOVE -> planSearch(lease, target, request);
            default -> throw badRequest("Unsupported action scope.");
        };

        accessRecords.consume(leaseId, requesterSeat);
        plan.apply().run();
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return new ResolutionResult(leaseId, lease.getScope(), plan.moved(), game.getVersion(), List.of());
    }

    private void requireLibraryUnlocked(GameSession game, int seat) {
        if (!game.isActiveGame() || pendingScries.hasPendingLibraryAction(game.getId(), seat)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The library cannot change while this player has a pending scry or surveil.");
        }
    }

    private Plan planDiscard(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "HAND");
        List<GameCardInstance> chosen = select(target.getHand(), request.cardIds(), lease.getMaxAmount());
        return new Plan(chosen.size(), () -> chosen.forEach(card -> {
            target.getHand().remove(card);
            move(card, target.getGraveyard());
        }));
    }

    private void replaceLibrary(PlayerGameState target, List<GameCardInstance> reordered) {
        target.getDeck().clear();
        entityManager.flush();
        target.getDeck().addAll(reordered);
    }

    private Plan planSearch(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "LIBRARY");
        List<GameCardInstance> allowed = matching(target.getDeck(), lease);
        List<GameCardInstance> chosen = select(allowed, request.cardIds(), lease.getMaxAmount());
        return new Plan(chosen.size(), () -> {
            chosen.forEach(card -> {
                target.getDeck().remove(card);
                move(card, target.getHand());
            });
            Collections.shuffle(target.getDeck());
        });
    }

    /** Resolves ids against one zone; unknown ids, duplicates or too many ids reject the whole request. */
    private static List<GameCardInstance> select(List<GameCardInstance> zone, List<Long> ids, int max) {
        if (ids == null) {
            return List.of();
        }
        if (ids.size() > max || new HashSet<>(ids).size() != ids.size()) {
            throw badRequest("Too many or duplicate card ids for this grant.");
        }
        List<GameCardInstance> result = new ArrayList<>();
        for (Long id : ids) {
            result.add(zone.stream().filter(card -> card.getId() != null && card.getId().equals(id)).findFirst()
                    .orElseThrow(() -> badRequest("A card id is not in the approved zone.")));
        }
        return result;
    }

    private static List<GameCardInstance> matching(List<GameCardInstance> zone, AccessLease lease) {
        String filter = lease.getCardFilter();
        if (filter == null || filter.isBlank()) {
            return List.copyOf(zone);
        }
        String needle = filter.toLowerCase(Locale.ROOT);
        return zone.stream().filter(card -> contains(card.getName(), needle) || contains(card.getTypeLine(), needle)
                || contains(card.getText(), needle)).toList();
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private static void move(GameCardInstance card, List<GameCardInstance> destination) {
        card.setFaceDown(false);
        destination.add(card);
    }

    private static void requireZone(AccessLease lease, String zone) {
        String allowed = lease.getAllowedZones();
        if (allowed != null && !allowed.isBlank()
                && java.util.Arrays.stream(allowed.split(",")).noneMatch(item -> item.trim().equals(zone))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The grant does not cover this zone.");
        }
    }

    private PlayerGameState requirePlayer(int seat) {
        return activeGameService.getActiveGame().getPlayers().stream()
                .filter(player -> player.getPlayerId() == seat)
                .findFirst()
                .orElseThrow(AiLeaseService::forbidden);
    }

    private static AiGameDtos.PrivateCard privateCard(GameCardInstance card) {
        return new AiGameDtos.PrivateCard(card.getId(), card.getName(), card.getText(), card.getManaCostString(),
                card.getTypeLine(), card.isFaceDown(), card.isForetold());
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "The lease cannot be used.");
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
