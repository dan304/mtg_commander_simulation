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
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccessRecordServiceTest {
    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private ActiveGameService activeGame;
    private AccessRequestRepository requests;
    private AccessLeaseRepository leases;
    private AccessAuditEventRepository audit;
    private AiAdminQueueItemRepository queueItems;
    private AiAdminQueueReplyRepository queueReplies;
    private AccessRecordService service;

    @BeforeEach
    void setUp() {
        activeGame = mock(ActiveGameService.class);
        requests = mock(AccessRequestRepository.class);
        leases = mock(AccessLeaseRepository.class);
        audit = mock(AccessAuditEventRepository.class);
        queueItems = mock(AiAdminQueueItemRepository.class);
        queueReplies = mock(AiAdminQueueReplyRepository.class);
        GameSession game = new GameSession();
        game.setTurnNumber(4);
        setId(game, 7L);
        when(activeGame.getActiveGame()).thenReturn(game);
        when(requests.save(any(AccessRequest.class))).thenAnswer(call -> {
            AccessRequest saved = call.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(11L);
            }
            return saved;
        });
        when(leases.save(any(AccessLease.class))).thenAnswer(call -> {
            AccessLease saved = call.getArgument(0);
            saved.setId(21L);
            return saved;
        });
        service = new AccessRecordService(activeGame, requests, leases, audit, queueItems, queueReplies,
                Clock.fixed(NOW, ZoneOffset.UTC), mock(jakarta.persistence.EntityManager.class),
                mock(LibrarySearchService.class), mock(org.springframework.context.ApplicationEventPublisher.class));
    }

    @Test
    void createRequestBindsGameSeatsAndAuditsWithoutHiddenContent() {
        AccessRequest request = service.createRequest(new AccessRecordService.NewRequest(
                1, 2, AccessScope.HAND_VIEW, "Thought Vessel", "Look at the hand", 1, null));

        assertThat(request.getGameSessionId()).isEqualTo(7L);
        assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
        assertThat(request.getTurnNumber()).isEqualTo(4);
        assertThat(request.getExpiresAt()).isEqualTo(NOW.plus(AccessRecordService.REQUEST_TTL));
        ArgumentCaptor<AccessAuditEvent> event = ArgumentCaptor.forClass(AccessAuditEvent.class);
        verify(audit).save(event.capture());
        assertThat(event.getValue().getEventType()).isEqualTo(AccessAuditEventType.REQUEST_CREATED);
        assertThat(event.getValue().getActorSeat()).isEqualTo(1);
    }

    @Test
    void expirySweepDoesNotExpirePermissionsWithoutAnActiveGame() {
        when(activeGame.activeGameForUpdate()).thenReturn(Optional.empty());
        assertThat(service.expireDueRecords()).isZero();
        verify(requests, org.mockito.Mockito.never())
                .findByGameSessionIdAndStatusAndExpiresAtBefore(anyLong(), any(), any());
        verify(leases, org.mockito.Mockito.never())
                .findByGameSessionIdAndStatusAndExpiresAtBefore(anyLong(), any(), any());
    }

    @Test
    void createRequestRejectsInvalidSeatsScopesAndAmountsBeforePersisting() {
        assertThatThrownBy(() -> service.createRequest(new AccessRecordService.NewRequest(
                5, 2, AccessScope.DRAW, "Card", "Reason", 1, null))).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.createRequest(new AccessRecordService.NewRequest(
                1, 0, AccessScope.DRAW, "Card", "Reason", 1, null))).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.createRequest(new AccessRecordService.NewRequest(
                1, 2, null, "Card", "Reason", 1, null))).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.createRequest(new AccessRecordService.NewRequest(
                1, 2, AccessScope.DRAW, "Card", "Reason", AccessRecordService.MAX_AMOUNT + 1, null)))
                .isInstanceOf(ResponseStatusException.class);
        verify(requests, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void onlyTheRequesterCanReadOrCancelItsRequest() {
        AccessRequest request = pendingRequest();
        when(requests.findById(11L)).thenReturn(Optional.of(request));
        when(requests.findByIdForUpdate(11L)).thenReturn(Optional.of(request));

        assertThat(statusOf(() -> service.getRequestForRequester(11L, 2))).isEqualTo(404);
        assertThat(statusOf(() -> service.cancelRequest(11L, 2))).isEqualTo(404);
        assertThat(service.cancelRequest(11L, 1).getStatus()).isEqualTo(AccessRequestStatus.CANCELLED);
        assertThat(statusOf(() -> service.cancelRequest(11L, 1))).isEqualTo(409);
    }

    @Test
    void approveIssuesBoundedLeaseForRequesterOnly() {
        AccessRequest request = pendingRequest();
        when(requests.findByIdForUpdate(11L)).thenReturn(Optional.of(request));

        List<AccessLease> issued = service.approve(11L, "human", List.of(new AccessRecordService.GrantDefinition(
                AccessScope.HAND_VIEW, 2, 1, "HAND", null, Duration.ofMinutes(10), 1)));

        assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.APPROVED);
        assertThat(issued).singleElement().satisfies(lease -> {
            assertThat(lease.getRequesterSeat()).isEqualTo(1);
            assertThat(lease.getGameSessionId()).isEqualTo(7L);
            assertThat(lease.getExpiresAt()).isEqualTo(NOW.plus(Duration.ofMinutes(10)));
            assertThat(lease.getStatus()).isEqualTo(AccessLeaseStatus.ACTIVE);
        });
        assertThat(statusOf(() -> service.deny(11L, "human", "late"))).isEqualTo(409);
    }

    @Test
    void approveRejectsUnboundedOrLongGrants() {
        AccessRequest request = pendingRequest();
        when(requests.findByIdForUpdate(11L)).thenReturn(Optional.of(request));

        assertThat(statusOf(() -> service.approve(11L, "human", List.of(grant(0, Duration.ofMinutes(1), 1))))).isEqualTo(400);
        assertThat(statusOf(() -> service.approve(11L, "human", List.of(grant(1, Duration.ofDays(1), 1))))).isEqualTo(400);
        assertThat(statusOf(() -> service.approve(11L, "human", List.of(grant(1, Duration.ofMinutes(1), 99))))).isEqualTo(400);
        assertThat(statusOf(() -> service.approve(11L, "human", List.of()))).isEqualTo(400);
        assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
    }

    @Test
    void approveRejectsGrantThatRetargetsOrWidensScope() {
        AccessRequest request = pendingRequest();
        when(requests.findByIdForUpdate(11L)).thenReturn(Optional.of(request));

        assertThat(statusOf(() -> service.approve(11L, "human", List.of(new AccessRecordService.GrantDefinition(
                AccessScope.HAND_VIEW, 3, 1, null, null, Duration.ofMinutes(1), 1))))).isEqualTo(400);
        assertThat(statusOf(() -> service.approve(11L, "human", List.of(new AccessRecordService.GrantDefinition(
                AccessScope.DRAW, 2, 1, null, null, Duration.ofMinutes(1), 1))))).isEqualTo(400);
        assertThat(statusOf(() -> service.approve(11L, "human", List.of(new AccessRecordService.GrantDefinition(
                AccessScope.HAND_VIEW, 2, 1, "/api/admin", null, Duration.ofMinutes(1), 1))))).isEqualTo(400);
        assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
    }

    @Test
    void queueApprovalEnforcesAmountAndPreservesRequestedScopeTargetAndFilter() {
        AccessRequest request = pendingRequest();
        request.setCardFilter("Elf");
        when(requests.findByIdForUpdate(11L)).thenReturn(Optional.of(request));
        assertThat(statusOf(() -> service.decideFromQueue(11L, true, 0, ""))).isEqualTo(400);
        assertThat(statusOf(() -> service.decideFromQueue(11L, true, 100, ""))).isEqualTo(400);
        assertThat(statusOf(() -> service.decideFromQueue(11L, true, null, ""))).isEqualTo(400);
        verify(leases, org.mockito.Mockito.never()).save(any());

        service.decideFromQueue(11L, true, 3, "Only three");
        ArgumentCaptor<AccessLease> issued = ArgumentCaptor.forClass(AccessLease.class);
        verify(leases).save(issued.capture());
        assertThat(issued.getValue().getScope()).isEqualTo(AccessScope.HAND_VIEW);
        assertThat(issued.getValue().getTargetSeat()).isEqualTo(2);
        assertThat(issued.getValue().getAllowedZones()).isEqualTo("HAND");
        assertThat(issued.getValue().getCardFilter()).isEqualTo("Elf");
        assertThat(issued.getValue().getMaxAmount()).isEqualTo(3);
        assertThat(issued.getValue().getMaxUses()).isEqualTo(1);
        assertThat(issued.getValue().getExpiresAt()).isEqualTo(NOW.plus(Duration.ofMinutes(10)));
    }

    @Test
    void queueDecisionRejectsRequestsFromAnotherGame() {
        AccessRequest request = pendingRequest();
        request.setGameSessionId(8L);
        when(requests.findByIdForUpdate(11L)).thenReturn(Optional.of(request));
        assertThat(statusOf(() -> service.decideFromQueue(11L, false, null, "No"))).isEqualTo(404);
        assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
    }

    @Test
    void queueApprovalAcceptsBothQuantityBoundaries() {
        for (int amount : List.of(1, 99)) {
            when(requests.findByIdForUpdate(11L)).thenReturn(Optional.of(pendingRequest()));
            service.decideFromQueue(11L, true, amount, null);
        }
        ArgumentCaptor<AccessLease> issued = ArgumentCaptor.forClass(AccessLease.class);
        verify(leases, org.mockito.Mockito.times(2)).save(issued.capture());
        assertThat(issued.getAllValues()).extracting(AccessLease::getMaxAmount).containsExactly(1, 99);
    }

    @Test
    void ownHandViewNeedsNoRequest() {
        assertThat(statusOf(() -> service.createRequest(new AccessRecordService.NewRequest(
                2, 2, AccessScope.HAND_VIEW, "Card", "Reason", 1, null)))).isEqualTo(400);
    }

    @Test
    void expiredRequestCannotBeApproved() {
        AccessRequest request = pendingRequest();
        request.setExpiresAt(NOW.minusSeconds(1));
        when(requests.findByIdForUpdate(11L)).thenReturn(Optional.of(request));

        assertThat(statusOf(() -> service.approve(11L, "human",
                List.of(grant(1, Duration.ofMinutes(1), 1))))).isEqualTo(409);
        assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.EXPIRED);
    }

    @Test
    void consumeFailsClosedWhenTheAtomicUpdateAffectsNoRow() {
        when(leases.spendUse(anyLong(), anyInt(), anyLong(), any())).thenReturn(0);

        assertThat(statusOf(() -> service.consume(21L, 1))).isEqualTo(403);
    }

    @Test
    void consumeSpendsOneUseForTheRequesterInTheActiveGame() {
        AccessLease lease = new AccessLease();
        lease.setId(21L);
        lease.setRequestId(11L);
        lease.setScope(AccessScope.HAND_VIEW);
        lease.setTargetSeat(2);
        when(leases.spendUse(21L, 1, 7L, NOW)).thenReturn(1);
        when(leases.findById(21L)).thenReturn(Optional.of(lease));
        when(requests.findById(11L)).thenReturn(Optional.of(pendingRequest()));

        assertThat(service.consume(21L, 1)).isSameAs(lease);
        ArgumentCaptor<AccessAuditEvent> event = ArgumentCaptor.forClass(AccessAuditEvent.class);
        verify(audit).save(event.capture());
        assertThat(event.getValue().getEventType()).isEqualTo(AccessAuditEventType.LEASE_CONSUMED);
    }

    @Test
    void revokeStopsOnlyActiveLeases() {
        AccessLease lease = new AccessLease();
        lease.setId(21L);
        lease.setRequestId(11L);
        lease.setScope(AccessScope.DRAW);
        lease.setTargetSeat(2);
        when(leases.findByIdForUpdate(21L)).thenReturn(Optional.of(lease));
        when(requests.findById(11L)).thenReturn(Optional.of(pendingRequest()));

        assertThat(service.revoke(21L).getStatus()).isEqualTo(AccessLeaseStatus.REVOKED);
        assertThat(statusOf(() -> service.revoke(21L))).isEqualTo(409);
    }

    @Test
    void activeLeaseHistoryUsesGameAndSeatFilters() {
        service.listLeases(19L, 3);

        verify(leases).findActiveFiltered(NOW, 19L, 3, PageRequest.of(0, AccessRecordService.MAX_HISTORY_RESULTS));
    }

    @Test
    void auditHistoryUsesGameTurnSeatAndTimeFilters() {
        Instant from = NOW.minusSeconds(60);
        Instant to = NOW.plusSeconds(60);

        service.listAuditEvents(19L, 4, 3, from, to);

        verify(audit).findFiltered(19L, 4, 3, from, to,
                PageRequest.of(0, AccessRecordService.MAX_HISTORY_RESULTS));
    }

    @Test
    void rejectsInvalidAuditFilterRangesAndSeats() {
        assertThat(statusOf(() -> service.listAuditEvents(null, null, 5, null, null))).isEqualTo(400);
        assertThat(statusOf(() -> service.listAuditEvents(null, null, null, NOW, NOW.minusSeconds(1))))
                .isEqualTo(400);
    }

    private static AccessRecordService.GrantDefinition grant(int amount, Duration validFor, int uses) {
        return new AccessRecordService.GrantDefinition(AccessScope.HAND_VIEW, 2, amount, null, null, validFor, uses);
    }

    private static AccessRequest pendingRequest() {
        AccessRequest request = new AccessRequest();
        request.setId(11L);
        request.setGameSessionId(7L);
        request.setRequesterSeat(1);
        request.setTargetSeat(2);
        request.setScope(AccessScope.HAND_VIEW);
        request.setTurnNumber(4);
        request.setExpiresAt(NOW.plusSeconds(600));
        return request;
    }

    private static int statusOf(Runnable action) {
        try {
            action.run();
        } catch (ResponseStatusException error) {
            return error.getStatusCode().value();
        }
        throw new AssertionError("Expected a ResponseStatusException");
    }

    private static void setId(GameSession game, long id) {
        game.setId(id);
    }
}
