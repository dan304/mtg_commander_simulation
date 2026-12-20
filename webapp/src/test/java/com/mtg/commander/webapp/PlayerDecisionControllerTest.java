package com.mtg.commander.webapp;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.service.PlayerSeatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PlayerDecisionControllerTest {
    private final SeatAccessService access = mock(SeatAccessService.class);
    private final PlayerSeatService seats = mock(PlayerSeatService.class);
    private final HumanDecisionController decisions = mock(HumanDecisionController.class);
    private final PlayerDecisionController controller = new PlayerDecisionController(access, seats, decisions);

    @BeforeEach
    void setUp() {
        when(seats.listSeats()).thenReturn(List.of(
                new PlayerSeatDto(1, true, null, true),
                new PlayerSeatDto(2, true, null, true),
                new PlayerSeatDto(3, false, null, false)));
    }

    @Test
    void playerCanOnlySubmitForOwnHumanSeat() {
        when(access.authenticatedPlayerSeat()).thenReturn(1);
        controller.respond(12, new PlayerDecisionController.StructuredResponse(1, "slot", "{}"));
        verify(decisions).respondStructured(1, 12, "slot", "{}");
        assertForbidden(() -> controller.pending(2));
    }

    @Test
    void administratorCanAccessHumanSeatsButNotAiSeats() {
        when(access.authenticatedAsHumanAdmin()).thenReturn(true);
        controller.pending(2);
        verify(decisions).pendingForSeat(2);
        assertForbidden(() -> controller.pending(3));
    }

    @Test
    void anonymousSessionCannotReadOrSubmit() {
        assertForbidden(() -> controller.pending(1));
        assertForbidden(() -> controller.respond(12, new PlayerDecisionController.StructuredResponse(1, "slot", "{}")));
        verifyNoInteractions(decisions);
    }

    @Test
    void onlyDeliveredPlayerDecisionsAreReturned() {
        when(access.authenticatedPlayerSeat()).thenReturn(1);
        DecisionView delivered = new DecisionView(1L, 7L, 1, "ADMIN_REQUEST", "Choose",
                "WAITING", null, null, 2L, false, false);
        DecisionView undelivered = new DecisionView(2L, 7L, 1, "ADMIN_REQUEST", "Choose",
                "PENDING", null, null, null, false, false);
        DecisionView proposal = new DecisionView(3L, 7L, 1, "PLAYER_ACTION", "Review",
                "WAITING", null, null, 3L, true, false);
        when(decisions.pendingForSeat(1)).thenReturn(List.of(delivered, undelivered, proposal));
        assertThat(controller.pending(1)).containsExactly(delivered);
    }

    private static void assertForbidden(Runnable action) {
        assertThatThrownBy(action::run).isInstanceOfSatisfying(ResponseStatusException.class,
                exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
    }
}
