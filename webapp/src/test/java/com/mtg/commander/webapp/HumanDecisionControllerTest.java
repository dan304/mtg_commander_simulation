package com.mtg.commander.webapp;

import com.mtg.commander.dto.OrchestratorDtos.ChoiceOption;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AiActionCallService;
import com.mtg.commander.service.ChoiceDecisions;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class HumanDecisionControllerTest {
    private final ActiveGameService activeGames = mock(ActiveGameService.class);
    private final PlayerSeatService seats = mock(PlayerSeatService.class);
    private final DecisionQueueRepository decisions = mock(DecisionQueueRepository.class);
    private final AiAdminQueueItemRepository messages = mock(AiAdminQueueItemRepository.class);
    private final AiActionCallService actions = mock(AiActionCallService.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final HumanDecisionController controller =
            new HumanDecisionController(activeGames, seats, decisions, messages, actions, entityManager);
    private final DecisionQueueItem decision = new DecisionQueueItem();
    private final AiAdminQueueItem message = new AiAdminQueueItem();

    @BeforeEach
    void setUp() {
        GameSession game = new GameSession();
        game.setId(7L);
        game.setSlotKey("game");
        game.setActiveGame(true);
        when(activeGames.getActiveGame()).thenReturn(game);
        decision.setId(10L);
        decision.setGameSessionId(7L);
        decision.setPlayerSeat(1);
        decision.setDecisionType(DecisionQueueItem.TYPE_CHOICE);
        decision.setChoiceOptions(ChoiceDecisions.toJson(List.of(
                new ChoiceOption("DRAW", 1, null, null, null, List.of(), List.of(), List.of(), null),
                new ChoiceOption("SCRY", 2, null, null, null, List.of(), List.of(), List.of(), null))));
        decision.setStatus(DecisionQueueItem.STATUS_WAITING);
        decision.setMessageQueueItemId(20L);
        message.setId(20L);
        message.setGameSessionId(7L);
        message.setSenderSeat(1);
        message.setKind("DECISION");
        message.setStatus(AiAdminQueueItem.STATUS_PENDING);
        when(decisions.findByIdAndGameSessionId(10L, 7L)).thenReturn(Optional.of(decision));
        when(messages.findById(20L)).thenReturn(Optional.of(message));
    }

    @Test
    void structuredChoiceUsesTheSameValidatorAndUpdatesTheQueue() {
        String response = "{\"message\":\"Choose\",\"actions\":[]}";
        List<ChoiceOption> options = ChoiceDecisions.fromJson(decision.getChoiceOptions());
        when(actions.process(1, response, options))
                .thenReturn(new AiActionCallService.ProcessedResponse("Processed", true));
        controller.respondStructured(1, 10, "game", response);
        verify(actions).process(eq(1), eq(response), eq(options));
        assertThat(decision.isStructuredResponse()).isTrue();
        assertThat(message.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
        assertThat(message.getMove().comment()).isEqualTo("Processed");
    }

    @Test
    void wrongGameOrSeatDoesNotProcessAResponse() {
        assertThatThrownBy(() -> controller.respondStructured(1, 10, "other", "{}"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
        assertThatThrownBy(() -> controller.respondStructured(2, 10, "game", "{}"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        verifyNoInteractions(actions);
    }
}
