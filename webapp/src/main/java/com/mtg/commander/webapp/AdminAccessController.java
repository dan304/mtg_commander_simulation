package com.mtg.commander.webapp;

import com.mtg.commander.model.AccessAuditEvent;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.service.DrawActionService;
import com.mtg.commander.service.LibrarySearchService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Human-only review of AI access requests, leases and history. Secured by /api/admin/**. */
@RestController
@RequestMapping("/api/admin/ai")
public class AdminAccessController {
    private static final String HUMAN = "human";

    private final AccessRecordService accessRecords;
    private final DrawActionService draws;

    public AdminAccessController(AccessRecordService accessRecords, DrawActionService draws) {
        this.accessRecords = accessRecords;
        this.draws = draws;
    }

    public record RequestView(Long id, int requesterSeat, int targetSeat, AccessScope scope, String sourceCardName,
                              String reason, int requestedAmount, String cardFilter, String status, int turnNumber,
                              Instant createdAt, Instant expiresAt, Instant decidedAt, String decisionReason,
                              LibrarySearchService.Spec searchSpec) {
        static RequestView of(AccessRequest r, AccessRecordService accessRecords) {
            return new RequestView(r.getId(), r.getRequesterSeat(), r.getTargetSeat(), r.getScope(),
                    r.getSourceCardName(), r.getReason(), r.getRequestedAmount(), r.getCardFilter(),
                    r.getStatus().name(), r.getTurnNumber(), r.getCreatedAt(), r.getExpiresAt(), r.getDecidedAt(),
                    r.getDecisionReason(), accessRecords.searchSpec(r));
        }
    }

    public record LeaseView(Long id, Long requestId, Long gameSessionId, int requesterSeat, int targetSeat, AccessScope scope,
                            int maxAmount, String allowedZones, String cardFilter, int maxUses, int usesConsumed,
                            String status, Instant createdAt, Instant expiresAt) {
        static LeaseView of(AccessLease l) {
            return new LeaseView(l.getId(), l.getRequestId(), l.getGameSessionId(), l.getRequesterSeat(),
                    l.getTargetSeat(), l.getScope(), l.getMaxAmount(), l.getAllowedZones(), l.getCardFilter(),
                    l.getMaxUses(), l.getUsesConsumed(), l.getStatus().name(), l.getCreatedAt(), l.getExpiresAt());
        }
    }

    public record AuditView(Long id, Long gameSessionId, int turnNumber, String eventType, Long requestId, Long leaseId, String actorType,
                            Integer actorSeat, Integer targetSeat, String scope, Instant createdAt) {
        static AuditView of(AccessAuditEvent e) {
            return new AuditView(e.getId(), e.getGameSessionId(), e.getTurnNumber(), e.getEventType().name(),
                    e.getRequestId(), e.getLeaseId(), e.getActorType(), e.getActorSeat(), e.getTargetSeat(),
                    e.getScope(), e.getCreatedAt());
        }
    }

    public record GrantBody(AccessScope scope, Integer targetSeat, Integer maxAmount, String allowedZones,
                            String cardFilter, Integer validMinutes, Integer maxUses,
                            List<Long> searchTypeIds, List<Long> searchCardIds) {
    }

    public record DecisionBody(Boolean approve, String reason, List<GrantBody> grants) {
    }

    public record QueueDecisionBody(Boolean approve, Integer amount, String reason) {
    }

    @PostMapping("/access-requests/{id}/queue-decision")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void decideFromQueue(@PathVariable long id, @RequestBody QueueDecisionBody body) {
        if (body == null || body.approve() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "approve must be true or false.");
        }
        if (body.approve() && draws.isHumanDrawRequest(id)) {
            if (body.amount() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An approved draw amount is required.");
            }
            draws.approveHumanLeaseRequest(id, body.amount(), body.reason());
            return;
        }
        accessRecords.decideFromQueue(id, body.approve(), body.amount(), body.reason());
    }

    @GetMapping("/access-requests")
    public List<RequestView> listRequests(@RequestParam(defaultValue = "PENDING") String status) {
        List<AccessRequest> found;
        if ("ALL".equalsIgnoreCase(status)) {
            found = accessRecords.listRequestHistory();
        } else {
            AccessRequestStatus parsed;
            try {
                parsed = AccessRequestStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException unknown) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown status.");
            }
            found = parsed == AccessRequestStatus.PENDING
                    ? accessRecords.listPendingRequests()
                    : accessRecords.listRequestHistory().stream().filter(r -> r.getStatus() == parsed).toList();
        }
        return found.stream().map(request -> RequestView.of(request, accessRecords)).toList();
    }

    @GetMapping("/search-types")
    public List<LibrarySearchService.TypeOption> searchTypes() {
        return accessRecords.searchTypeOptions();
    }

    @GetMapping("/access-requests/{id}/search-library")
    public List<AccessRecordService.LibraryCardOption> searchLibrary(@PathVariable long id) {
        return accessRecords.searchLibraryOptions(id);
    }

    @PostMapping("/access-requests/{id}/decision")
    public List<LeaseView> decide(@PathVariable long id, @RequestBody DecisionBody body) {
        if (body.approve() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "approve must be true or false.");
        }
        if (!body.approve()) {
            accessRecords.deny(id, HUMAN, body.reason());
            return List.of();
        }
        List<AccessRecordService.GrantDefinition> grants = body.grants() == null ? List.of()
                : body.grants().stream().map(AdminAccessController::toGrant).toList();
        return accessRecords.approve(id, HUMAN, grants, body.reason()).stream().map(LeaseView::of).toList();
    }

    @GetMapping("/access-leases")
    public List<LeaseView> listLeases(@RequestParam(required = false) Long gameSessionId,
                                      @RequestParam(required = false) Integer seat) {
        return accessRecords.listLeases(gameSessionId, seat).stream().map(LeaseView::of).toList();
    }

    @PostMapping("/access-leases/{id}/revoke")
    public LeaseView revoke(@PathVariable long id) {
        return LeaseView.of(accessRecords.revoke(id));
    }

    @GetMapping("/access-audit")
    public List<AuditView> listAudit(@RequestParam(required = false) Long gameSessionId,
                                     @RequestParam(required = false) Integer turnNumber,
                                     @RequestParam(required = false) Integer seat,
                                     @RequestParam(required = false) Instant from,
                                     @RequestParam(required = false) Instant to) {
        return accessRecords.listAuditEvents(gameSessionId, turnNumber, seat, from, to)
                .stream().map(AuditView::of).toList();
    }

    private static AccessRecordService.GrantDefinition toGrant(GrantBody grant) {
        if (grant.targetSeat() == null || grant.maxAmount() == null || grant.validMinutes() == null
                || grant.maxUses() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Every grant needs targetSeat, maxAmount, validMinutes and maxUses.");
        }
        return new AccessRecordService.GrantDefinition(grant.scope(), grant.targetSeat(), grant.maxAmount(),
                grant.allowedZones(), grant.cardFilter(), Duration.ofMinutes(grant.validMinutes()), grant.maxUses(),
                grant.searchTypeIds(), grant.searchCardIds());
    }
}
