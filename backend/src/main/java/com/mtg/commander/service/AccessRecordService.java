package com.mtg.commander.service;

import com.mtg.commander.model.AccessAuditEvent;
import com.mtg.commander.model.AccessAuditEventType;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessLeaseStatus;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.AiAdminQueueReply;
import com.mtg.commander.repository.AccessAuditEventRepository;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * Persisted request/lease lifecycle and audit trail. This is the only access-authorization
 * implementation: records are bound to a game, a requester seat and a target seat, and every
 * lifecycle check fails closed.
 */
@Service
public class AccessRecordService {
    public static final int MIN_SEAT = 1;
    public static final int MAX_SEAT = 4;
    public static final int MAX_AMOUNT = 100;
    public static final int MAX_USES = 10;
    public static final int MAX_HISTORY_RESULTS = 200;
    public static final Set<String> ALLOWED_ZONES = Set.of("HAND", "LIBRARY", "GRAVEYARD", "EXILE");
    public static final Duration REQUEST_TTL = Duration.ofMinutes(30);
    public static final Duration MAX_LEASE_TTL = Duration.ofHours(1);

    private final ActiveGameService activeGameService;
    private final AccessRequestRepository requests;
    private final AccessLeaseRepository leases;
    private final AccessAuditEventRepository audit;
    private final AiAdminQueueItemRepository queueItems;
    private final AiAdminQueueReplyRepository queueReplies;
    private final Clock clock;
    private final EntityManager entityManager;
    private final LibrarySearchService librarySearch;
    private final ApplicationEventPublisher events;

    public record SearchRequested(AccessRequest request) {}
    public record SearchDecided(AccessRequest request, List<AccessLease> leases) {}
    public record LifeRequested(AccessRequest request) {}
    public record LifeDecided(AccessRequest request, List<AccessLease> leases) {}
    public record LifeLeaseEnded(AccessLease lease) {}
    public record CounterDecided(AccessRequest request, List<AccessLease> leases) {}
    public record CounterLeaseEnded(AccessLease lease) {}

    public AccessRecordService(ActiveGameService activeGameService, AccessRequestRepository requests,
                               AccessLeaseRepository leases, AccessAuditEventRepository audit,
                               AiAdminQueueItemRepository queueItems, AiAdminQueueReplyRepository queueReplies, Clock clock,
                               EntityManager entityManager, LibrarySearchService librarySearch,
                               ApplicationEventPublisher events) {
        this.activeGameService = activeGameService;
        this.requests = requests;
        this.leases = leases;
        this.audit = audit;
        this.queueItems = queueItems;
        this.queueReplies = queueReplies;
        this.clock = clock;
        this.entityManager = entityManager;
        this.librarySearch = librarySearch;
        this.events = events;
    }

    public record NewRequest(int requesterSeat, int targetSeat, AccessScope scope, String sourceCardName,
                             String reason, int amount, String cardFilter) {
    }

    public record GrantDefinition(AccessScope scope, int targetSeat, int maxAmount, String allowedZones,
                                  String cardFilter, Duration validFor, int maxUses,
                                  List<Long> searchTypeIds, List<Long> searchCardIds) {
        public GrantDefinition(AccessScope scope, int targetSeat, int maxAmount, String allowedZones,
                               String cardFilter, Duration validFor, int maxUses) {
            this(scope, targetSeat, maxAmount, allowedZones, cardFilter, validFor, maxUses, null, null);
        }
    }

    @Transactional
    public AccessRequest createSearchRequest(NewRequest input, LibrarySearchService.Spec spec) {
        if (input == null || input.scope() != AccessScope.SEARCH_AND_MOVE) {
            throw badRequest("A search request must use the search scope.");
        }
        LibrarySearchService.Spec validated = librarySearch.validate(spec);
        PlayerGameState requester = activeGameService.getActiveGame().getPlayerById(input.requesterSeat());
        AccessRequest request = createRequest(input, requester != null && requester.isHumanPlayer()
                ? AccessAuditEvent.ACTOR_HUMAN : AccessAuditEvent.ACTOR_AI);
        request.setSearchSpec(librarySearch.write(validated));
        events.publishEvent(new SearchRequested(request));
        return request;
    }

    @Transactional(readOnly = true)
    public List<LibrarySearchService.TypeOption> searchTypeOptions() {
        return librarySearch.typeOptions();
    }

    public record LibraryCardOption(Long id, String name, String typeLine) {}

    @Transactional(readOnly = true)
    public List<LibraryCardOption> searchLibraryOptions(long requestId) {
        AccessRequest request = requests.findById(requestId).orElseThrow(AccessRecordService::notFound);
        requireActiveGame(request);
        requirePending(request);
        if (request.getScope() != AccessScope.SEARCH_AND_MOVE || request.getSearchSpec() == null
                || !request.getExpiresAt().isAfter(clock.instant())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The search request is not available.");
        }
        PlayerGameState target = activeGameService.getActiveGame().getPlayerById(request.getTargetSeat());
        if (target == null) {
            throw notFound();
        }
        return target.getDeck().stream().map(card -> new LibraryCardOption(card.getId(), card.getName(),
                card.getTypeLine())).toList();
    }

    public LibrarySearchService.Spec searchSpec(AccessRequest request) {
        return request.getSearchSpec() == null ? null
                : librarySearch.read(request.getSearchSpec(), LibrarySearchService.Spec.class);
    }

    @Transactional
    public AccessRequest createRequest(NewRequest input) {
        if (input != null && (input.scope() == AccessScope.SEARCH_AND_MOVE
                || isLife(input.scope()) || isCounter(input.scope()))) {
            throw badRequest("Use the dedicated shared action request.");
        }
        return createRequest(input, AccessAuditEvent.ACTOR_AI);
    }

    @Transactional
    public AccessRequest createLifeRequest(NewRequest input, boolean human) {
        if (input == null || !isLife(input.scope()) || input.requesterSeat() != input.targetSeat()) {
            throw badRequest("A life request must target the requesting player.");
        }
        PlayerGameState player = activeGameService.getActiveGame().getPlayerById(input.requesterSeat());
        if (player == null) {
            throw badRequest("The requesting player is not in the active game.");
        }
        AccessRequest request = createRequest(input, human ? AccessAuditEvent.ACTOR_HUMAN : AccessAuditEvent.ACTOR_AI);
        events.publishEvent(new LifeRequested(request));
        return request;
    }

    @Transactional
    public AccessRequest createCounterRequest(NewRequest input, boolean human) {
        if (input == null || !isCounter(input.scope())) {
            throw badRequest("A counter request requires the counter scope.");
        }
        return createRequest(input, human ? AccessAuditEvent.ACTOR_HUMAN : AccessAuditEvent.ACTOR_AI);
    }

    /** Keeps a counter request pending, with a fresh time limit, while its requester revises it. */
    @Transactional
    public AccessRequest holdForRevision(long requestId) {
        return extendCounterRequest(requestId, AccessAuditEventType.REQUEST_RETRY, AccessAuditEvent.ACTOR_HUMAN);
    }

    @Transactional
    public AccessRequest reviseCounterRequest(long requestId, int targetSeat, int amount, String reason,
                                              boolean human) {
        requireSeat(targetSeat);
        if (amount < 1 || amount > MAX_AMOUNT) {
            throw badRequest("The requested amount must be between 1 and " + MAX_AMOUNT + ".");
        }
        String revisedReason = requireText(reason, 500, "A reason");
        AccessRequest request = extendCounterRequest(requestId, AccessAuditEventType.REQUEST_REVISED,
                human ? AccessAuditEvent.ACTOR_HUMAN : AccessAuditEvent.ACTOR_AI);
        request.setTargetSeat(targetSeat);
        request.setRequestedAmount(amount);
        request.setReason(revisedReason);
        return request;
    }

    private AccessRequest extendCounterRequest(long requestId, AccessAuditEventType type, String actorType) {
        AccessRequest request = getPendingRequestForAdmin(requestId);
        if (!isCounter(request.getScope())) {
            throw badRequest("Only counter requests can be revised.");
        }
        Instant now = clock.instant();
        if (!request.getExpiresAt().isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The request has expired.");
        }
        request.setExpiresAt(now.plus(REQUEST_TTL));
        record(type, request, null, actorType, request.getRequesterSeat(), null);
        return request;
    }

    @Transactional
    public AccessRequest createHumanDrawRequest(NewRequest input) {
        if (input == null || input.scope() != AccessScope.DRAW) {
            throw badRequest("A human draw request must use the draw scope.");
        }
        return createRequest(input, AccessAuditEvent.ACTOR_HUMAN);
    }

    private AccessRequest createRequest(NewRequest input, String actorType) {
        requireSeat(input.requesterSeat());
        requireSeat(input.targetSeat());
        if (input.scope() == null) {
            throw badRequest("A known access scope is required.");
        }
        if (input.scope() == AccessScope.HAND_VIEW && input.requesterSeat() == input.targetSeat()) {
            throw badRequest("A seat can read its own hand without a lease.");
        }
        if (input.amount() < 1 || input.amount() > MAX_AMOUNT) {
            throw badRequest("The requested amount must be between 1 and " + MAX_AMOUNT + ".");
        }
        String card = requireText(input.sourceCardName(), 255, "A source card name");
        String reason = requireText(input.reason(), 500, "A reason");
        String filter = input.cardFilter() == null || input.cardFilter().isBlank() ? null : input.cardFilter().trim();
        if (filter != null && filter.length() > 255) {
            throw badRequest("The card filter is too long.");
        }

        GameSession game = activeGameService.getActiveGame();
        Instant now = clock.instant();
        AccessRequest request = new AccessRequest();
        request.setGameSessionId(game.getId());
        request.setRequesterSeat(input.requesterSeat());
        request.setTargetSeat(input.targetSeat());
        request.setScope(input.scope());
        request.setSourceCardName(card);
        request.setReason(reason);
        request.setRequestedAmount(input.amount());
        request.setCardFilter(filter);
        request.setTurnNumber(game.getTurnNumber());
        request.setCreatedAt(now);
        request.setExpiresAt(now.plus(REQUEST_TTL));
        request = requests.save(request);
        record(AccessAuditEventType.REQUEST_CREATED, request, null, actorType,
                input.requesterSeat(), card);
        if (input.scope() == AccessScope.SEARCH_AND_MOVE || isLife(input.scope())
                || isCounter(input.scope())) {
            return request;
        }
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setGameSessionId(game.getId());
        message.setSenderSeat(input.requesterSeat());
        message.setKind("ACCESS_REQUEST");
        message.setAccessRequestId(request.getId());
        message.setCreatedAt(now);
        queueItems.save(message);
        return request;
    }

    @Transactional
    public AccessRequest getPendingRequestForAdmin(long requestId) {
        AccessRequest request = requests.findByIdForUpdate(requestId).orElseThrow(AccessRecordService::notFound);
        requireActiveGame(request);
        requirePending(request);
        return request;
    }

    /** Only the requester can read a request, and only in the game it was made in. */
    @Transactional(readOnly = true)
    public AccessRequest getRequestForRequester(long id, int requesterSeat) {
        AccessRequest request = requests.findById(id)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AccessRecordService::notFound);
        requireActiveGame(request);
        return request;
    }

    @Transactional(readOnly = true)
    public String getSourceCardName(long requestId) {
        return requests.findById(requestId)
                .map(AccessRequest::getSourceCardName)
                .orElseThrow(AccessRecordService::notFound);
    }

    @Transactional
    public AccessRequest cancelRequest(long id, int requesterSeat) {
        AccessRequest request = requests.findByIdForUpdate(id)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AccessRecordService::notFound);
        requireActiveGame(request);
        requirePending(request);
        request.setStatus(AccessRequestStatus.CANCELLED);
        request.setDecidedAt(clock.instant());
        record(AccessAuditEventType.REQUEST_CANCELLED, request, null, AccessAuditEvent.ACTOR_AI,
                requesterSeat, null);
        if (request.getScope() == AccessScope.SEARCH_AND_MOVE || isLife(request.getScope())
                || isCounter(request.getScope())) {
            notifyDecision(request, List.of());
        }
        return request;
    }

    @Transactional(readOnly = true)
    public List<AccessRequest> listPendingRequests() {
        return requests.findByGameSessionIdAndStatusOrderByCreatedAtAsc(
                activeGameService.getActiveGame().getId(), AccessRequestStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<AccessRequest> listRequestHistory() {
        return requests.findByGameSessionIdOrderByCreatedAtDesc(activeGameService.getActiveGame().getId());
    }

    @Transactional(readOnly = true)
    public List<AccessLease> listLeases(Long gameSessionId, Integer seat) {
        validateHistoryFilters(gameSessionId, null, seat, null, null);
        return leases.findActiveFiltered(clock.instant(), gameSessionId, seat,
                PageRequest.of(0, MAX_HISTORY_RESULTS));
    }

    @Transactional(readOnly = true)
    public List<AccessAuditEvent> listAuditEvents(Long gameSessionId, Integer turnNumber, Integer seat,
                                                  Instant fromTime, Instant toTime) {
        validateHistoryFilters(gameSessionId, turnNumber, seat, fromTime, toTime);
        return audit.findFiltered(gameSessionId, turnNumber, seat, fromTime, toTime,
                PageRequest.of(0, MAX_HISTORY_RESULTS));
    }

    @Transactional
    public void decideFromQueue(long requestId, boolean approve, Integer amount, String reason) {
        if (reason != null && reason.length() > 500) {
            throw badRequest("The decision reason must be at most 500 characters.");
        }
        AccessRequest request = requests.findByIdForUpdate(requestId).orElseThrow(AccessRecordService::notFound);
        requireActiveGame(request);
        if (!approve) {
            deny(requestId, "human", reason);
            return;
        }
        if (request.getScope() == AccessScope.SEARCH_AND_MOVE || isLife(request.getScope())
                || isCounter(request.getScope())) {
            throw badRequest("Review this request in the shared action decisions.");
        }
        if (amount == null || amount < 1 || amount > 99) {
            throw badRequest("The approved amount must be between 1 and 99.");
        }
        String zone = request.getScope() == AccessScope.HAND_VIEW || request.getScope() == AccessScope.DISCARD
                ? "HAND" : "LIBRARY";
        approve(requestId, "human", List.of(new GrantDefinition(request.getScope(), request.getTargetSeat(),
                amount, zone, request.getCardFilter(), Duration.ofMinutes(10), 1)), reason);
    }

    @Transactional
    public List<AccessLease> approve(long requestId, String approver, List<GrantDefinition> grants) {
        return approve(requestId, approver, grants, null);
    }

    @Transactional
    public List<AccessLease> approve(long requestId, String approver, List<GrantDefinition> grants, String reason) {
        if (grants == null || grants.isEmpty()) {
            throw badRequest("At least one grant definition is required.");
        }
        grants.forEach(AccessRecordService::validateGrant);
        AccessRequest request = requests.findByIdForUpdate(requestId).orElseThrow(AccessRecordService::notFound);
        requireActiveGame(request);
        requirePending(request);
        if (request.getScope() == AccessScope.SEARCH_AND_MOVE
                && (grants.size() != 1 || grants.get(0).maxUses() != 1
                || grants.get(0).maxAmount() > request.getRequestedAmount())) {
            throw badRequest("A shared search approval grants one use within the requested amount.");
        }
        if ((isLife(request.getScope()) || isCounter(request.getScope()))
                && (grants.size() != 1 || grants.get(0).maxUses() != 1
                || grants.get(0).maxAmount() != request.getRequestedAmount())) {
            throw badRequest("A life or counter approval grants exactly one use for the requested amount.");
        }
        Instant now = clock.instant();
        if (!request.getExpiresAt().isAfter(now)) {
            request.setStatus(AccessRequestStatus.EXPIRED);
            record(AccessAuditEventType.REQUEST_EXPIRED, request, null, AccessAuditEvent.ACTOR_SYSTEM, null, null);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The request has expired.");
        }

        grants.forEach(grant -> {
            if (grant.scope() != request.getScope() || grant.targetSeat() != request.getTargetSeat()) {
                throw badRequest("A grant must match the scope and target seat of the request.");
            }
            if (grant.scope() == AccessScope.SEARCH_AND_MOVE
                    && (request.getSearchSpec() == null || grant.searchTypeIds() == null
                    || grant.searchCardIds() == null)) {
                throw badRequest("Search approval requires reviewed search options and explicit eligibility.");
            }
            if (grant.scope() == AccessScope.SEARCH_AND_MOVE && grant.cardFilter() != null
                    && !grant.cardFilter().isBlank()) {
                throw badRequest("Use search eligibility, not the generic card filter, for search actions.");
            }
        });

        PlayerGameState target = activeGameService.getActiveGame().getPlayerById(request.getTargetSeat());
        if (request.getScope() == AccessScope.SEARCH_AND_MOVE && target == null) {
            throw badRequest("The search target is not in the active game.");
        }
        List<String> searchEligibility = grants.stream().map(grant -> grant.scope() == AccessScope.SEARCH_AND_MOVE
                ? librarySearch.write(librarySearch.eligibility(grant.searchTypeIds(), grant.searchCardIds(),
                        target.getDeck())) : "").toList();

        request.setStatus(AccessRequestStatus.APPROVED);
        request.setDecidedAt(now);
        request.setDecidedBy(approver);
        request.setDecisionReason(reason == null || reason.isBlank() ? null : truncate(reason.trim(), 500));
        record(AccessAuditEventType.REQUEST_APPROVED, request, null, AccessAuditEvent.ACTOR_HUMAN, null, null);

        List<AccessLease> issued = java.util.stream.IntStream.range(0, grants.size()).mapToObj(index -> {
            GrantDefinition grant = grants.get(index);
            AccessLease lease = new AccessLease();
            lease.setRequestId(request.getId());
            lease.setGameSessionId(request.getGameSessionId());
            lease.setRequesterSeat(request.getRequesterSeat());
            lease.setTargetSeat(grant.targetSeat());
            lease.setScope(grant.scope());
            lease.setMaxAmount(grant.maxAmount());
            lease.setAllowedZones(grant.allowedZones());
            lease.setCardFilter(grant.cardFilter());
            if (grant.scope() == AccessScope.SEARCH_AND_MOVE) {
                lease.setSearchSpec(request.getSearchSpec());
                lease.setSearchEligibility(searchEligibility.get(index));
            }
            lease.setMaxUses(grant.maxUses());
            lease.setCreatedAt(now);
            lease.setExpiresAt(now.plus(grant.validFor()));
            lease.setApprovedBy(approver);
            lease = leases.save(lease);
            record(AccessAuditEventType.LEASE_ISSUED, request, lease, AccessAuditEvent.ACTOR_HUMAN, null, null);
            return lease;
        }).toList();
        notifyDecision(request, issued);
        return issued;
    }

    @Transactional
    public AccessRequest deny(long requestId, String approver, String reason) {
        AccessRequest request = requests.findByIdForUpdate(requestId).orElseThrow(AccessRecordService::notFound);
        requireActiveGame(request);
        requirePending(request);
        if (!request.getExpiresAt().isAfter(clock.instant())) {
            if (request.getScope() == AccessScope.SEARCH_AND_MOVE || isLife(request.getScope())
                    || isCounter(request.getScope())) {
                request.setStatus(AccessRequestStatus.EXPIRED);
                request.setDecidedAt(clock.instant());
                request.setDecidedBy(approver);
                request.setDecisionReason(reason == null ? null : truncate(reason.trim(), 500));
                record(AccessAuditEventType.REQUEST_EXPIRED, request, null, AccessAuditEvent.ACTOR_SYSTEM,
                        null, null);
                notifyDecision(request, List.of());
                return request;
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The request has expired.");
        }
        request.setStatus(AccessRequestStatus.DENIED);
        request.setDecidedAt(clock.instant());
        request.setDecidedBy(approver);
        request.setDecisionReason(reason == null || reason.isBlank() ? null : truncate(reason.trim(), 500));
        record(AccessAuditEventType.REQUEST_DENIED, request, null, AccessAuditEvent.ACTOR_HUMAN, null, null);
        notifyDecision(request, List.of());
        return request;
    }

    private void notifyDecision(AccessRequest request, List<AccessLease> issued) {
        if (request.getScope() == AccessScope.SEARCH_AND_MOVE) {
            events.publishEvent(new SearchDecided(request, issued));
            return;
        }
        if (isLife(request.getScope())) {
            events.publishEvent(new LifeDecided(request, issued));
            return;
        }
        if (isCounter(request.getScope())) {
            events.publishEvent(new CounterDecided(request, issued));
            return;
        }
        queueItems.findByAccessRequestId(request.getId()).ifPresent(item -> {
            StringBuilder message = new StringBuilder("Access request ").append(request.getId())
                    .append(" ").append(request.getStatus().name().toLowerCase(java.util.Locale.ROOT)).append(".");
            for (AccessLease lease : issued) {
                message.append(" Lease ").append(lease.getId()).append(": ").append(lease.getScope())
                        .append(", target player ").append(lease.getTargetSeat())
                        .append(", maximum amount ").append(lease.getMaxAmount())
                        .append(", uses ").append(lease.getMaxUses())
                        .append(", expires ").append(lease.getExpiresAt()).append(".");
                if (lease.getCardFilter() != null && !lease.getCardFilter().isBlank()) {
                    message.append(" Filter: ").append(lease.getCardFilter()).append(".");
                }
            }
            if (request.getDecisionReason() != null) {
                message.append(" Reason: ").append(request.getDecisionReason());
            }
            AiAdminQueueReply reply = new AiAdminQueueReply();
            reply.setQueueItemId(item.getId());
            reply.setRecipientSeats(List.of(request.getRequesterSeat()));
            reply.setMessage(message.toString());
            reply.setCreatedAt(clock.instant());
            queueReplies.save(reply);
            item.setAcknowledged(true);
        });
    }

    private void requireActiveGame(AccessRequest request) {
        if (!activeGameService.getActiveGame().getId().equals(request.getGameSessionId())) {
            throw notFound();
        }
    }

    @Transactional
    public AccessLease revoke(long leaseId) {
        AccessLease lease = leases.findByIdForUpdate(leaseId).orElseThrow(AccessRecordService::notFound);
        if (lease.getStatus() != AccessLeaseStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only an active lease can be revoked.");
        }
        lease.setStatus(AccessLeaseStatus.REVOKED);
        lease.setRevokedAt(clock.instant());
        auditLease(AccessAuditEventType.LEASE_REVOKED, lease, AccessAuditEvent.ACTOR_HUMAN, null);
        if (isLife(lease.getScope())) {
            events.publishEvent(new LifeLeaseEnded(lease));
        } else if (isCounter(lease.getScope())) {
            events.publishEvent(new CounterLeaseEnded(lease));
        }
        return lease;
    }

    /**
     * Spends exactly one use of a lease for the requester in the active game. The conditional update is
     * atomic, so concurrent attempts cannot exceed the use limit; a lease of another seat or game, an
     * expired, revoked or consumed lease all fail identically.
     */
    @Transactional
    public AccessLease consume(long leaseId, int requesterSeat) {
        return consume(leaseId, requesterSeat, false);
    }

    @Transactional
    public AccessLease consume(long leaseId, int requesterSeat, boolean human) {
        GameSession game = activeGameService.getActiveGame();
        if (leases.spendUse(leaseId, requesterSeat, game.getId(), clock.instant()) != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The lease cannot be used.");
        }
        AccessLease lease = leases.findById(leaseId).orElseThrow(AccessRecordService::notFound);
        entityManager.refresh(lease);
        auditLease(AccessAuditEventType.LEASE_CONSUMED, lease,
                human ? AccessAuditEvent.ACTOR_HUMAN : AccessAuditEvent.ACTOR_AI, requesterSeat);
        return lease;
    }

    /** Marks time-limited records as expired; consume() also refuses expired leases without this sweep. */
    @Transactional
    public int expireDueRecords() {
        return expireDueRecords(false);
    }

    @Scheduled(initialDelay = 30000, fixedDelay = 30000)
    @Transactional
    public void expireDueLifeRecords() {
        expireDueRecords(true);
    }

    private int expireDueRecords(boolean lifeOnly) {
        GameSession game = activeGameService.activeGameForUpdate().orElse(null);
        if (game == null) {
            return 0;
        }
        Instant now = clock.instant();
        List<AccessRequest> dueRequests = requests.findByGameSessionIdAndStatusAndExpiresAtBefore(
                game.getId(), AccessRequestStatus.PENDING, now).stream()
                .filter(request -> !lifeOnly || isLife(request.getScope())
                        || isCounter(request.getScope())).toList();
        dueRequests.forEach(request -> {
            request.setStatus(AccessRequestStatus.EXPIRED);
            record(AccessAuditEventType.REQUEST_EXPIRED, request, null, AccessAuditEvent.ACTOR_SYSTEM, null, null);
            if (isLife(request.getScope()) || isCounter(request.getScope())) {
                notifyDecision(request, List.of());
            }
        });
        List<AccessLease> dueLeases = leases.findByGameSessionIdAndStatusAndExpiresAtBefore(
                game.getId(), AccessLeaseStatus.ACTIVE, now).stream()
                .filter(lease -> !lifeOnly || isLife(lease.getScope())
                        || isCounter(lease.getScope())).toList();
        dueLeases.forEach(lease -> {
            lease.setStatus(AccessLeaseStatus.EXPIRED);
            auditLease(AccessAuditEventType.LEASE_EXPIRED, lease, AccessAuditEvent.ACTOR_SYSTEM, null);
            if (isLife(lease.getScope())) {
                events.publishEvent(new LifeLeaseEnded(lease));
            } else if (isCounter(lease.getScope())) {
                events.publishEvent(new CounterLeaseEnded(lease));
            }
        });
        return dueRequests.size() + dueLeases.size();
    }

    private void auditLease(AccessAuditEventType type, AccessLease lease, String actorType, Integer actorSeat) {
        AccessRequest request = requests.findById(lease.getRequestId()).orElseThrow(AccessRecordService::notFound);
        record(type, request, lease, actorType, actorSeat, null);
    }

    private void record(AccessAuditEventType type, AccessRequest request, AccessLease lease, String actorType,
                        Integer actorSeat, String detail) {
        AccessAuditEvent event = new AccessAuditEvent();
        event.setGameSessionId(request.getGameSessionId());
        event.setTurnNumber(request.getTurnNumber());
        event.setEventType(type);
        event.setRequestId(request.getId());
        event.setLeaseId(lease == null ? null : lease.getId());
        event.setActorType(actorType);
        event.setActorSeat(actorSeat);
        event.setTargetSeat(lease == null ? request.getTargetSeat() : lease.getTargetSeat());
        event.setScope((lease == null ? request.getScope() : lease.getScope()).name());
        event.setDetail(detail == null ? null : truncate(detail, 500));
        event.setCreatedAt(clock.instant());
        audit.save(event);
    }

    private static void validateGrant(GrantDefinition grant) {
        if (grant == null || grant.scope() == null) {
            throw badRequest("Every grant needs a known scope.");
        }
        requireSeat(grant.targetSeat());
        if (grant.maxAmount() < 1 || grant.maxAmount() > MAX_AMOUNT) {
            throw badRequest("A grant amount must be between 1 and " + MAX_AMOUNT + ".");
        }
        if (grant.allowedZones() != null && !grant.allowedZones().isBlank()
                && !Arrays.stream(grant.allowedZones().split(","))
                .allMatch(zone -> ALLOWED_ZONES.contains(zone.trim()))) {
            throw badRequest("Allowed zones must be a comma-separated list of " + ALLOWED_ZONES + ".");
        }
        if (grant.cardFilter() != null && grant.cardFilter().length() > 255) {
            throw badRequest("The card filter is too long.");
        }
        if (grant.maxUses() < 1 || grant.maxUses() > MAX_USES) {
            throw badRequest("A grant must allow between 1 and " + MAX_USES + " uses.");
        }
        if (grant.validFor() == null || grant.validFor().isNegative() || grant.validFor().isZero()
                || grant.validFor().compareTo(MAX_LEASE_TTL) > 0) {
            throw badRequest("A grant must expire within " + MAX_LEASE_TTL.toMinutes() + " minutes.");
        }
    }

    private static boolean isLife(AccessScope scope) {
        return scope == AccessScope.GAIN_LIFE || scope == AccessScope.LOSE_LIFE;
    }

    private static boolean isCounter(AccessScope scope) {
        return scope == AccessScope.ADD_COUNTERS || scope == AccessScope.REMOVE_COUNTERS;
    }

    private static void requirePending(AccessRequest request) {
        if (request.getStatus() != AccessRequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The request is no longer pending.");
        }
    }

    private static void requireSeat(int seat) {
        if (seat < MIN_SEAT || seat > MAX_SEAT) {
            throw badRequest("Seat numbers must be between " + MIN_SEAT + " and " + MAX_SEAT + ".");
        }
    }

    private static void validateHistoryFilters(Long gameSessionId, Integer turnNumber, Integer seat,
                                               Instant fromTime, Instant toTime) {
        if (gameSessionId != null && gameSessionId < 1) {
            throw badRequest("Game session ID must be positive.");
        }
        if (turnNumber != null && turnNumber < 1) {
            throw badRequest("Turn number must be positive.");
        }
        if (seat != null) {
            requireSeat(seat);
        }
        if (fromTime != null && toTime != null && fromTime.isAfter(toTime)) {
            throw badRequest("The start time must not be after the end time.");
        }
    }

    private static String requireText(String value, int maxLength, String label) {
        if (value == null || value.isBlank()) {
            throw badRequest(label + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw badRequest(label + " is too long.");
        }
        return trimmed;
    }

    private static String truncate(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown access record.");
    }
}
