package com.mtg.commander.webapp;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.dto.OrchestratorDtos.ChoiceOption;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mockito.ArgumentCaptor;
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
        assertForbidden(() -> controller.pending(2, "slot"));
    }

    @Test
    void administratorCanAccessHumanSeatsButNotAiSeats() {
        when(access.authenticatedAsHumanAdmin()).thenReturn(true);
        when(seats.adminControlledSeats()).thenReturn(List.of(2));
        controller.pending(2, "slot");
        verify(decisions).pendingForSeat(2, "slot");
        assertForbidden(() -> controller.pending(3, "slot"));
    }

    @Test
    void replyBuildsChoiceRequestFromStoredOption() throws Exception {
        when(access.authenticatedPlayerSeat()).thenReturn(1);
        ChoiceOption option = new ChoiceOption("DRAW", 3, null, null, null,
                List.of(), List.of(), List.of(), null);
        DecisionView delivered = new DecisionView(1L, 7L, 1, "CHOICE", "Choose",
                "WAITING", null, null, 2L, false, false, List.of(option));
        when(decisions.pendingForSeat(1, "slot")).thenReturn(List.of(delivered));
        controller.reply(1, new PlayerDecisionController.Reply(1, "slot", "Choose draw", 1));
        ArgumentCaptor<String> captured = ArgumentCaptor.forClass(String.class);
        verify(decisions).respondStructured(org.mockito.ArgumentMatchers.eq(1),
                org.mockito.ArgumentMatchers.eq(1L), org.mockito.ArgumentMatchers.eq("slot"), captured.capture());
        assertThat(new ObjectMapper().readTree(captured.getValue()).path("actions").get(1).path("data")
                .path("amount").asInt()).isEqualTo(3);
    }

    @Test
    void genericReplyWrapsTextWithoutRequestingActions() throws Exception {
        when(access.authenticatedPlayerSeat()).thenReturn(1);
        DecisionView delivered = new DecisionView(1L, 7L, 1, "ADMIN_REQUEST", "Choose",
                "WAITING", null, null, 2L, false, false);
        when(decisions.pendingForSeat(1, "slot")).thenReturn(List.of(delivered));
        controller.reply(1, new PlayerDecisionController.Reply(1, "slot", "Pass", null));
        ArgumentCaptor<String> captured = ArgumentCaptor.forClass(String.class);
        verify(decisions).respondStructured(org.mockito.ArgumentMatchers.eq(1),
                org.mockito.ArgumentMatchers.eq(1L), org.mockito.ArgumentMatchers.eq("slot"), captured.capture());
        assertThat(new ObjectMapper().readTree(captured.getValue()).path("actions").size()).isZero();
    }

    @Test
    void anonymousSessionCannotReadOrSubmit() {
        assertForbidden(() -> controller.pending(1, "slot"));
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
        when(decisions.pendingForSeat(1, "slot")).thenReturn(List.of(delivered, undelivered, proposal));
        assertThat(controller.pending(1, "slot")).containsExactly(delivered);
    }

    private static void assertForbidden(Runnable action) {
        assertThatThrownBy(action::run).isInstanceOfSatisfying(ResponseStatusException.class,
                exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
    }
}
