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
import java.util.Set;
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

    public AiLeaseService(ActiveGameService activeGameService, AccessRecordService accessRecords,
                          AccessLeaseRepository leases, EntityManager entityManager,
                          AiMemoryService memory, Clock clock, LibrarySearchService searches,
                          PublicGameEventService publicEvents, GameActionRepository pendingScries,
                          ScryActionService scries) {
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

    public record ResolutionResult(long leaseId, AccessScope scope, int cardsMoved, long gameVersion) {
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
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This lease already has a library preview.");
        }
        PlayerGameState target = requirePlayer(lease.getTargetSeat());
        if (lease.getScope() == AccessScope.SEARCH_AND_MOVE) {
            LibrarySearchService.Spec spec = searches.read(lease.getSearchSpec(), LibrarySearchService.Spec.class);
            LibrarySearchService.Eligibility eligibility = searches.read(lease.getSearchEligibility(),
                    LibrarySearchService.Eligibility.class);
            lease.setLibraryPreview(searches.write(searches.snapshot(target.getDeck(),
                    searches.candidates(target.getDeck(), spec, eligibility, lease.getMaxAmount()))));
        } else {
            lease.setLibraryPreview(ids(target.getDeck().stream().limit(lease.getMaxAmount()).toList()));
            if (lease.getScope() == AccessScope.SCRY) {
                scries.beginLease(game, target, lease.getMaxAmount(), requesterSeat, leaseId, lease.getUsesConsumed());
            }
        }
    }

    @Transactional(readOnly = true)
    public List<ScryActionService.AiView> pendingScryActions(long gameId, int requesterSeat) {
        return scries.aiPending(gameId, requesterSeat);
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

    @Transactional
    public void executeSearchChoice(long leaseId, int requesterSeat, int expectedUse, List<Long> cardIds) {
        SearchChoice choice = validateSearchChoice(leaseId, requesterSeat, cardIds);
        if (choice.use() != expectedUse) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The lease has already been used.");
        }
        AccessLease lease = usableActionLibraryLease(leaseId, requesterSeat);
        GameSession game = activeGameService.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        requireLibraryUnlocked(game, lease.getTargetSeat());
        PlayerGameState target = requirePlayer(lease.getTargetSeat());
        List<GameCardInstance> chosen = select(target.getDeck(), cardIds, lease.getMaxAmount());
        List<GameCardInstance> remaining = new ArrayList<>(target.getDeck());
        remaining.removeAll(chosen);
        accessRecords.consume(leaseId, requesterSeat);
        if (choice.options().shuffle()) {
            Collections.shuffle(remaining);
        }
        switch (choice.options().destination()) {
            case "LIBRARY_TOP" -> remaining.addAll(0, chosen);
            case "LIBRARY_BOTTOM" -> remaining.addAll(chosen);
            default -> { }
        }
        replaceLibrary(target, remaining);
        switch (choice.options().destination()) {
            case "HAND" -> chosen.forEach(card -> move(card, target.getHand()));
            case "BATTLEFIELD" -> chosen.forEach(card -> {
                card.setTapped(choice.options().tapped());
                card.setSummoningSick(true);
                move(card, isLand(card) ? target.getLands() : target.getBattlefield());
            });
            default -> { }
        }
        if (choice.options().reveal() && !chosen.isEmpty()) {
            chosen.forEach(card -> publicEvents.recordAutomatic(game, "Player " + requesterSeat + " revealed "
                    + card.getName() + " from player " + choice.targetSeat() + "'s library."));
        }
        lease.setLibraryPreview(null);
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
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
        if (lease.getScope() == AccessScope.SCRY) {
            GameAction action = scries.leaseAction(game.getId(), leaseId, lease.getUsesConsumed());
            scries.selectLease(game, target, action, requesterSeat, keep, other);
            return lease.getUsesConsumed();
        }
        if (keep == null || other == null || keep.stream().anyMatch(Objects::isNull)
                || other.stream().anyMatch(Objects::isNull)) {
            throw badRequest("Both card lists are required.");
        }
        List<Long> combined = new ArrayList<>(keep);
        combined.addAll(other);
        List<Long> preview = target.getDeck().stream().limit(lease.getMaxAmount())
                .map(GameCardInstance::getId).toList();
        if (combined.size() != preview.size() || new HashSet<>(combined).size() != combined.size()
                || !new HashSet<>(combined).equals(new HashSet<>(preview))) {
            throw badRequest("The choice must include each previewed card exactly once.");
        }
        return lease.getUsesConsumed();
    }

    @Transactional
    public void rejectLibraryChoice(long leaseId, int requesterSeat, List<Long> keep, List<Long> other, String reason) {
        GameSession game = activeGameService.activeGameForUpdate().orElseThrow(AiLeaseService::forbidden);
        AccessLease lease = usableLibraryLease(leaseId, requesterSeat);
        if (lease.getScope() == AccessScope.SCRY) {
            scries.rejectLease(game, scries.leaseAction(game.getId(), leaseId, lease.getUsesConsumed()),
                    requesterSeat, reason, keep, other);
        }
    }

    @Transactional
    public void executeLibraryChoice(long leaseId, int requesterSeat, int expectedUse,
                                     List<Long> keep, List<Long> other) {
        GameSession game = activeGameService.activeGameForUpdate()
                .orElseThrow(AiLeaseService::forbidden);
        AccessLease current = usableLibraryLease(leaseId, requesterSeat);
        if (current.getScope() == AccessScope.SCRY) {
            if (current.getUsesConsumed() != expectedUse) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The lease has already been used.");
            }
            GameAction action = scries.leaseAction(game.getId(), leaseId, expectedUse);
            accessRecords.consume(leaseId, requesterSeat);
            scries.applyLease(game, requirePlayer(current.getTargetSeat()), action, requesterSeat, keep, other);
            current.setLibraryPreview(null);
            entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
            entityManager.flush();
            return;
        }
        if (validateLibraryChoice(leaseId, requesterSeat, keep, other) != expectedUse) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The lease has already been used.");
        }
        AccessLease lease = usableLibraryLease(leaseId, requesterSeat);
        Resolution choice = lease.getScope() == AccessScope.SCRY
                ? new Resolution(null, null, keep, other, null)
                : new Resolution(null, null, keep, null, other);
        resolve(leaseId, requesterSeat, choice);
        lease.setLibraryPreview(null);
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
        AccessLease lease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AiLeaseService::forbidden);
        if (lease.getScope() != AccessScope.DRAW) {
            throw badRequest("Only a draw lease can be used by this action.");
        }
        return resolve(leaseId, requesterSeat, new Resolution(amount, null, null, null, null));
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
        AccessLease lease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AiLeaseService::forbidden);
        if (lease.getScope() == AccessScope.SCRY) {
            throw badRequest("Scry requires a persisted preview and a separately approved choice.");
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
            case DRAW -> planDraw(lease, target, request);
            case DISCARD -> planDiscard(lease, target, request);
            case SURVEIL -> planSurveil(lease, target, request);
            case SEARCH_AND_MOVE -> planSearch(lease, target, request);
            default -> throw badRequest("Unsupported action scope.");
        };

        accessRecords.consume(leaseId, requesterSeat);
        plan.apply().run();
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return new ResolutionResult(leaseId, lease.getScope(), plan.moved(), game.getVersion());
    }

    private void requireLibraryUnlocked(GameSession game, int seat) {
        if (!game.isActiveGame() || pendingScries.hasPendingScry(game.getId(), seat)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The library cannot change while this player has a pending scry.");
        }
    }

    private Plan planDraw(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "LIBRARY");
        int amount = request.amount() == null ? 1 : request.amount();
        if (amount < 1 || amount > lease.getMaxAmount() || amount > target.getDeck().size()) {
            throw badRequest("The draw amount exceeds the grant or the library.");
        }
        return new Plan(amount, () -> {
            for (int i = 0; i < amount; i++) {
                move(target.getDeck().remove(0), target.getHand());
            }
        });
    }

    private Plan planDiscard(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "HAND");
        List<GameCardInstance> chosen = select(target.getHand(), request.cardIds(), lease.getMaxAmount());
        return new Plan(chosen.size(), () -> chosen.forEach(card -> {
            target.getHand().remove(card);
            move(card, target.getGraveyard());
        }));
    }

    private Plan planSurveil(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "LIBRARY");
        List<GameCardInstance> keep = select(target.getDeck(), request.keepOnTop(), lease.getMaxAmount());
        List<GameCardInstance> toGraveyard = select(target.getDeck(), request.graveyard(), lease.getMaxAmount());
        requireExactTop(target, keep, toGraveyard, lease.getMaxAmount());
        return new Plan(toGraveyard.size(), () -> {
            List<GameCardInstance> reordered = new ArrayList<>(keep);
            reordered.addAll(target.getDeck().subList(keep.size() + toGraveyard.size(), target.getDeck().size()));
            replaceLibrary(target, reordered);
            toGraveyard.forEach(card -> move(card, target.getGraveyard()));
        });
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

    /** Scry/surveil may only reorder or move exactly the top N cards of the library. */
    private static void requireExactTop(PlayerGameState target, List<GameCardInstance> first,
                                        List<GameCardInstance> second, int maxAmount) {
        int count = first.size() + second.size();
        Set<GameCardInstance> distinct = new HashSet<>(first);
        distinct.addAll(second);
        if (count != Math.min(maxAmount, target.getDeck().size()) || distinct.size() != count
                || !new HashSet<>(target.getDeck().subList(0, count)).equals(distinct)) {
            throw badRequest("The cards must be exactly the top cards of the library, within the grant.");
        }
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
