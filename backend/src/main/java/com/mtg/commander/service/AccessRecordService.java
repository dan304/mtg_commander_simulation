package com.mtg.commander.service;

import com.mtg.commander.model.AccessAuditEvent;
import com.mtg.commander.model.AccessAuditEventType;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessLeaseStatus;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AccessAuditEventRepository;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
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
    private final Clock clock;

    public AccessRecordService(ActiveGameService activeGameService, AccessRequestRepository requests,
                               AccessLeaseRepository leases, AccessAuditEventRepository audit, Clock clock) {
        this.activeGameService = activeGameService;
        this.requests = requests;
        this.leases = leases;
        this.audit = audit;
        this.clock = clock;
    }

    public record NewRequest(int requesterSeat, int targetSeat, AccessScope scope, String sourceCardName,
                             String reason, int amount, String cardFilter) {
    }

    public record GrantDefinition(AccessScope scope, int targetSeat, int maxAmount, String allowedZones,
                                  String cardFilter, Duration validFor, int maxUses) {
    }

    @Transactional
    public AccessRequest createRequest(NewRequest input) {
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
        record(AccessAuditEventType.REQUEST_CREATED, request, null, AccessAuditEvent.ACTOR_AI,
                input.requesterSeat(), card);
        return request;
    }

    /** Only the requester can read a request, and only in the game it was made in. */
    @Transactional(readOnly = true)
    public AccessRequest getRequestForRequester(long id, int requesterSeat) {
        AccessRequest request = requests.findById(id)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AccessRecordService::notFound);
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
        requirePending(request);
        request.setStatus(AccessRequestStatus.CANCELLED);
        request.setDecidedAt(clock.instant());
        record(AccessAuditEventType.REQUEST_CANCELLED, request, null, AccessAuditEvent.ACTOR_AI,
                requesterSeat, null);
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
    public List<AccessLease> approve(long requestId, String approver, List<GrantDefinition> grants) {
        if (grants == null || grants.isEmpty()) {
            throw badRequest("At least one grant definition is required.");
        }
        grants.forEach(AccessRecordService::validateGrant);
        AccessRequest request = requests.findByIdForUpdate(requestId).orElseThrow(AccessRecordService::notFound);
        requirePending(request);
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
        });

        request.setStatus(AccessRequestStatus.APPROVED);
        request.setDecidedAt(now);
        request.setDecidedBy(approver);
        record(AccessAuditEventType.REQUEST_APPROVED, request, null, AccessAuditEvent.ACTOR_HUMAN, null, null);

        return grants.stream().map(grant -> {
            AccessLease lease = new AccessLease();
            lease.setRequestId(request.getId());
            lease.setGameSessionId(request.getGameSessionId());
            lease.setRequesterSeat(request.getRequesterSeat());
            lease.setTargetSeat(grant.targetSeat());
            lease.setScope(grant.scope());
            lease.setMaxAmount(grant.maxAmount());
            lease.setAllowedZones(grant.allowedZones());
            lease.setCardFilter(grant.cardFilter());
            lease.setMaxUses(grant.maxUses());
            lease.setCreatedAt(now);
            lease.setExpiresAt(now.plus(grant.validFor()));
            lease.setApprovedBy(approver);
            lease = leases.save(lease);
            record(AccessAuditEventType.LEASE_ISSUED, request, lease, AccessAuditEvent.ACTOR_HUMAN, null, null);
            return lease;
        }).toList();
    }

    @Transactional
    public AccessRequest deny(long requestId, String approver, String reason) {
        AccessRequest request = requests.findByIdForUpdate(requestId).orElseThrow(AccessRecordService::notFound);
        requirePending(request);
        request.setStatus(AccessRequestStatus.DENIED);
        request.setDecidedAt(clock.instant());
        request.setDecidedBy(approver);
        request.setDecisionReason(reason == null || reason.isBlank() ? null : truncate(reason.trim(), 500));
        record(AccessAuditEventType.REQUEST_DENIED, request, null, AccessAuditEvent.ACTOR_HUMAN, null, null);
        return request;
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
        return lease;
    }

    /**
     * Spends exactly one use of a lease for the requester in the active game. The conditional update is
     * atomic, so concurrent attempts cannot exceed the use limit; a lease of another seat or game, an
     * expired, revoked or consumed lease all fail identically.
     */
    @Transactional
    public AccessLease consume(long leaseId, int requesterSeat) {
        GameSession game = activeGameService.getActiveGame();
        if (leases.spendUse(leaseId, requesterSeat, game.getId(), clock.instant()) != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The lease cannot be used.");
        }
        AccessLease lease = leases.findById(leaseId).orElseThrow(AccessRecordService::notFound);
        auditLease(AccessAuditEventType.LEASE_CONSUMED, lease, AccessAuditEvent.ACTOR_AI, requesterSeat);
        return lease;
    }

    /** Marks time-limited records as expired; consume() also refuses expired leases without this sweep. */
    @Transactional
    public int expireDueRecords() {
        Instant now = clock.instant();
        List<AccessRequest> dueRequests = requests.findByStatusAndExpiresAtBefore(AccessRequestStatus.PENDING, now);
        dueRequests.forEach(request -> {
            request.setStatus(AccessRequestStatus.EXPIRED);
            record(AccessAuditEventType.REQUEST_EXPIRED, request, null, AccessAuditEvent.ACTOR_SYSTEM, null, null);
        });
        List<AccessLease> dueLeases = leases.findByStatusAndExpiresAtBefore(AccessLeaseStatus.ACTIVE, now);
        dueLeases.forEach(lease -> {
            lease.setStatus(AccessLeaseStatus.EXPIRED);
            auditLease(AccessAuditEventType.LEASE_EXPIRED, lease, AccessAuditEvent.ACTOR_SYSTEM, null);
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
