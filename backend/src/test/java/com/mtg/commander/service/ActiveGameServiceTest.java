package com.mtg.commander.service;

import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessLeaseStatus;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.repository.GameSessionRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ActiveGameServiceTest {
    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");
    private final GameSessionRepository games = mock(GameSessionRepository.class);
    private final AccessRequestRepository requests = mock(AccessRequestRepository.class);
    private final AccessLeaseRepository leases = mock(AccessLeaseRepository.class);
    private final ActiveGameService service = new ActiveGameService(
            games, requests, leases, Clock.fixed(NOW, ZoneOffset.UTC), mock(ActiveSessionEvents.class),
            mock(DecisionCopyService.class));

    @Test
    void resumePreservesRemainingTimeWithoutRevivingExpiredPermissions() {
        GameSession active = new GameSession();
        active.setId(1L);
        active.setActiveGame(true);
        GameSession target = new GameSession();
        target.setId(2L);
        target.setInactiveSince(NOW.minusSeconds(3600));
        AccessRequest pending = new AccessRequest();
        pending.setExpiresAt(NOW.minusSeconds(3500));
        AccessRequest alreadyExpired = new AccessRequest();
        alreadyExpired.setExpiresAt(NOW.minusSeconds(3601));
        AccessLease lease = new AccessLease();
        lease.setExpiresAt(NOW.minusSeconds(3400));
        when(games.findAllByActiveGameTrue()).thenReturn(List.of(active));
        when(games.findByIdForUpdate(2L)).thenReturn(Optional.of(target));
        when(requests.findByGameSessionIdAndStatusOrderByCreatedAtAsc(2L, AccessRequestStatus.PENDING))
                .thenReturn(List.of(pending, alreadyExpired));
        when(leases.findByGameSessionIdAndStatusOrderByCreatedAtAsc(2L, AccessLeaseStatus.ACTIVE))
                .thenReturn(List.of(lease));

        service.activate(target);

        assertThat(pending.getExpiresAt()).isEqualTo(NOW.plusSeconds(100));
        assertThat(lease.getExpiresAt()).isEqualTo(NOW.plusSeconds(200));
        assertThat(alreadyExpired.getExpiresAt()).isEqualTo(NOW.minusSeconds(3601));
        assertThat(active.getInactiveSince()).isEqualTo(NOW);
        assertThat(target.isActiveGame()).isTrue();
        assertThat(target.getInactiveSince()).isNull();
    }

    @Test
    void clearingTheActiveGameRecordsPauseTime() {
        GameSession active = new GameSession();
        active.setActiveGame(true);
        when(games.findAllByActiveGameTrue()).thenReturn(List.of(active));
        service.clearActiveGame();
        assertThat(active.isActiveGame()).isFalse();
        assertThat(active.getInactiveSince()).isEqualTo(NOW);
    }
}
