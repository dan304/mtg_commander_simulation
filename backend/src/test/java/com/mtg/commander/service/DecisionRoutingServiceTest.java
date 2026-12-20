package com.mtg.commander.service;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

class DecisionRoutingServiceTest {
    @Test
    void routesHumanToQueueAndAiToWorkerOnce() {
        ActiveGameService active = mock(ActiveGameService.class);
        PlayerSeatService seats = mock(PlayerSeatService.class);
        DecisionQueueRepository queue = mock(DecisionQueueRepository.class);
        AiAdminQueueItemRepository messages = mock(AiAdminQueueItemRepository.class);
        ContextAssemblyService context = mock(ContextAssemblyService.class);
        DecisionMessageWorker worker = mock(DecisionMessageWorker.class);
        PlatformTransactionManager manager = mock(PlatformTransactionManager.class);
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        OrchestratorService orchestrator = mock(OrchestratorService.class);
        DecisionRoutingService service = new DecisionRoutingService(orchestrator,
                seats, active, queue, messages, context, worker, new TransactionTemplate(manager),
                Clock.systemUTC(), "fallback");
        GameSession game = new GameSession();
        game.setId(1L);
        PlayerGameState aiPlayer = new PlayerGameState();
        aiPlayer.setPlayerId(2);
        game.getPlayers().add(aiPlayer);
        when(active.getActiveGame()).thenReturn(game);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(1, true), new PlayerSeatDto(2, false)));

        DecisionQueueItem human = new DecisionQueueItem();
        human.setPlayerSeat(1);
        human.setDecisionReason("Human choice");
        when(queue.findByIdAndGameSessionId(1L, 1L)).thenReturn(Optional.of(human));
        when(messages.save(any(AiAdminQueueItem.class))).thenAnswer(invocation -> {
            AiAdminQueueItem message = invocation.getArgument(0);
            message.setId(41L);
            return message;
        });
        service.routeDecision(1);
        assertThat(human.getStatus()).isEqualTo(DecisionQueueItem.STATUS_WAITING);
        assertThat(human.getMessageQueueItemId()).isEqualTo(41L);
        ArgumentCaptor<AiAdminQueueItem> humanMessage = ArgumentCaptor.forClass(AiAdminQueueItem.class);
        verify(messages).save(humanMessage.capture());
        assertThat(humanMessage.getValue().getKind()).isEqualTo("DECISION");
        assertThat(humanMessage.getValue().getAdminMessage()).isEqualTo("Human choice");
        verifyNoInteractions(worker);

        DecisionQueueItem ai = new DecisionQueueItem();
        ai.setPlayerSeat(2);
        ai.setDecisionReason("Choose");
        when(queue.findByIdAndGameSessionId(2L, 1L)).thenReturn(Optional.of(ai));
        when(seats.getOllamaModel(2)).thenReturn("model");
        DecisionView selected = new DecisionView(2L, 1L, 2, "CARD_TRIGGER", "Choose",
                "PENDING", null, null, null);
        when(orchestrator.toDecisionView(ai)).thenReturn(selected);
        when(context.assembleContext(selected)).thenReturn("prompt");
        when(messages.save(any(AiAdminQueueItem.class))).thenAnswer(invocation -> {
            AiAdminQueueItem message = invocation.getArgument(0);
            message.setId(42L);
            return message;
        });
        service.routeDecision(2);
        assertThat(ai.getStatus()).isEqualTo(DecisionQueueItem.STATUS_WAITING);
        assertThat(ai.getMessageQueueItemId()).isEqualTo(42L);
        verify(worker).process(eq(2L), eq(42L), eq(1L), eq(0L), eq(2), eq("model"), anyString());
        assertThatThrownBy(() -> service.routeDecision(2))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void rejectedExecutorMarksDeliveryFailedAndReturnsUnavailable() {
        ActiveGameService active = mock(ActiveGameService.class);
        PlayerSeatService seats = mock(PlayerSeatService.class);
        DecisionQueueRepository queue = mock(DecisionQueueRepository.class);
        AiAdminQueueItemRepository messages = mock(AiAdminQueueItemRepository.class);
        ContextAssemblyService context = mock(ContextAssemblyService.class);
        DecisionMessageWorker worker = mock(DecisionMessageWorker.class);
        OrchestratorService orchestrator = mock(OrchestratorService.class);
        PlatformTransactionManager manager = mock(PlatformTransactionManager.class);
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        DecisionRoutingService service = new DecisionRoutingService(orchestrator, seats, active, queue, messages,
                context, worker, new TransactionTemplate(manager), Clock.systemUTC(), "fallback");
        GameSession game = new GameSession();
        game.setId(1L);
        PlayerGameState aiPlayer = new PlayerGameState();
        aiPlayer.setPlayerId(2);
        game.getPlayers().add(aiPlayer);
        DecisionQueueItem decision = new DecisionQueueItem();
        decision.setPlayerSeat(2);
        decision.setDecisionReason("Choose");
        DecisionView view = new DecisionView(2L, 1L, 2, "CARD_TRIGGER", "Choose", "PENDING", null, null, null);
        when(active.getActiveGame()).thenReturn(game);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, false)));
        when(queue.findByIdAndGameSessionId(2L, 1L)).thenReturn(Optional.of(decision));
        when(orchestrator.toDecisionView(decision)).thenReturn(view);
        when(context.assembleContext(view)).thenReturn("prompt");
        when(messages.save(any(AiAdminQueueItem.class))).thenAnswer(invocation -> {
            AiAdminQueueItem message = invocation.getArgument(0);
            message.setId(42L);
            return message;
        });
        doThrow(new TaskRejectedException("full")).when(worker)
                .process(eq(2L), eq(42L), eq(1L), eq(0L), eq(2), eq("fallback"), anyString());

        assertThatThrownBy(() -> service.routeDecision(2))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE));
        verify(worker).fail(2L, 42L, 1L, "The AI message queue is full. Retry the decision.");
    }
}
