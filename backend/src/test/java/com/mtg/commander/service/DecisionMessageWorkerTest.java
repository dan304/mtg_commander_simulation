package com.mtg.commander.service;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

class DecisionMessageWorkerTest {
    private final OllamaClient ollama = mock(OllamaClient.class);
    private final ActiveGameService active = mock(ActiveGameService.class);
    private final PlayerSeatService seats = mock(PlayerSeatService.class);
    private final DecisionQueueRepository decisions = mock(DecisionQueueRepository.class);
    private final AiAdminQueueItemRepository messages = mock(AiAdminQueueItemRepository.class);
    private final PlatformTransactionManager manager = mock(PlatformTransactionManager.class);
    private final AiConversationService conversations = mock(AiConversationService.class);
    private final AiActionCallService actionCalls = mock(AiActionCallService.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final DecisionMessageWorker worker = new DecisionMessageWorker(ollama, active, seats, decisions,
            messages, new TransactionTemplate(manager), conversations, actionCalls, entityManager);

    @Test
    void modelFailureResetsDecisionForRetryAndReportsError() {
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        DecisionQueueItem decision = waiting(42L);
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setStatus(AiAdminQueueItem.STATUS_PENDING);
        when(decisions.findByIdAndGameSessionId(1L, 7L)).thenReturn(Optional.of(decision));
        when(messages.findById(42L)).thenReturn(Optional.of(message));
        when(ollama.generate("model", "prompt")).thenThrow(new IllegalStateException("Model unavailable"));

        worker.process(1L, 42L, 7L, 0L, 2, "model", "prompt");

        assertThat(decision.getStatus()).isEqualTo(DecisionQueueItem.STATUS_PENDING);
        assertThat(decision.getMessageQueueItemId()).isNull();
        assertThat(message.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(message.getErrorMessage()).isEqualTo("Model unavailable");
    }

    @Test
    void ignoresResponseAfterDeliveryWasCleared() {
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        DecisionQueueItem decision = waiting(42L);
        decision.setStatus(DecisionQueueItem.STATUS_PENDING);
        decision.setMessageQueueItemId(null);
        when(decisions.findByIdAndGameSessionId(1L, 7L)).thenReturn(Optional.of(decision));
        when(ollama.generate("model", "prompt")).thenReturn("Stale response");

        worker.process(1L, 42L, 7L, 0L, 2, "model", "prompt");

        verify(messages, never()).findById(42L);
        assertThat(decision.getStatus()).isEqualTo(DecisionQueueItem.STATUS_PENDING);
    }

    @Test
    void completedDeliveryDoesNotExecuteTheSameModelResponseTwice() {
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        DecisionQueueItem decision = waiting(42L);
        AiAdminQueueItem message = new AiAdminQueueItem();
        GameSession game = new GameSession();
        game.setId(7L);
        game.setActiveGame(true);
        when(active.getActiveGame()).thenReturn(game);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, false)));
        when(decisions.findByIdAndGameSessionId(1L, 7L)).thenReturn(Optional.of(decision));
        when(messages.findById(42L)).thenReturn(Optional.of(message));
        when(ollama.generate("model", "prompt")).thenReturn("{\"message\":\"x\",\"actions\":[]}");

        worker.process(1L, 42L, 7L, 0L, 2, "model", "prompt");

        verify(actionCalls, never()).process(anyInt(), any());
        assertThat(message.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
    }

    @Test
    void switchingSeatToHumanRejectsResponseAndEnablesRetry() {
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        DecisionQueueItem decision = waiting(42L);
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setStatus(AiAdminQueueItem.STATUS_PENDING);
        GameSession game = new GameSession();
        game.setId(7L);
        game.setActiveGame(true);
        when(active.getActiveGame()).thenReturn(game);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, true)));
        when(decisions.findByIdAndGameSessionId(1L, 7L)).thenReturn(Optional.of(decision));
        when(messages.findById(42L)).thenReturn(Optional.of(message));
        when(ollama.generate("model", "prompt")).thenReturn("Response");

        worker.process(1L, 42L, 7L, 0L, 2, "model", "prompt");

        assertThat(decision.getStatus()).isEqualTo(DecisionQueueItem.STATUS_PENDING);
        assertThat(message.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(message.getErrorMessage()).contains("no longer AI-controlled");
    }

    @Test
    void changedGameVersionDiscardsResponseAndAllowsRetry() {
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        DecisionQueueItem decision = waiting(42L);
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setStatus(AiAdminQueueItem.STATUS_PENDING);
        GameSession game = new GameSession();
        game.setId(7L);
        game.setVersion(2L);
        game.setActiveGame(true);
        when(active.getActiveGame()).thenReturn(game);
        when(decisions.findByIdAndGameSessionId(1L, 7L)).thenReturn(Optional.of(decision));
        when(messages.findById(42L)).thenReturn(Optional.of(message));
        when(ollama.generate("model", "prompt")).thenReturn("Stale response");

        worker.process(1L, 42L, 7L, 1L, 2, "model", "prompt");

        verify(actionCalls, never()).process(anyInt(), any());
        assertThat(decision.getStatus()).isEqualTo(DecisionQueueItem.STATUS_PENDING);
        assertThat(decision.getMessageQueueItemId()).isNull();
        assertThat(message.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(message.getErrorMessage()).contains("Retry");
    }

    @Test
    void restartRecoversInterruptedButPreservesCompletedResponses() {
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        DecisionQueueItem interrupted = waiting(42L);
        DecisionQueueItem completed = waiting(43L);
        AiAdminQueueItem pendingMessage = new AiAdminQueueItem();
        pendingMessage.setStatus(AiAdminQueueItem.STATUS_PENDING);
        AiAdminQueueItem completedMessage = new AiAdminQueueItem();
        when(decisions.findByStatusAndMessageQueueItemIdIsNotNull(DecisionQueueItem.STATUS_WAITING))
                .thenReturn(List.of(interrupted, completed));
        when(messages.findById(42L)).thenReturn(Optional.of(pendingMessage));
        when(messages.findById(43L)).thenReturn(Optional.of(completedMessage));

        worker.recoverInterruptedDecisions();

        assertThat(interrupted.getStatus()).isEqualTo(DecisionQueueItem.STATUS_PENDING);
        assertThat(interrupted.getMessageQueueItemId()).isNull();
        assertThat(pendingMessage.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(completed.getStatus()).isEqualTo(DecisionQueueItem.STATUS_WAITING);
        assertThat(completed.getMessageQueueItemId()).isEqualTo(43L);
    }

    @Test
    void summaryFailureDoesNotDiscardACompletedResponse() {
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        DecisionQueueItem decision = waiting(42L);
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setStatus(AiAdminQueueItem.STATUS_PENDING);
        GameSession game = new GameSession();
        game.setId(7L);
        game.setActiveGame(true);
        when(active.getActiveGame()).thenReturn(game);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, false)));
        when(decisions.findByIdAndGameSessionId(1L, 7L)).thenReturn(Optional.of(decision));
        when(messages.findById(42L)).thenReturn(Optional.of(message));
        when(ollama.generate("model", "prompt")).thenReturn("Plains");
        when(actionCalls.process(2, "Plains")).thenReturn(new AiActionCallService.ProcessedResponse("Plains", false));
        doThrow(new IllegalStateException("Summary unavailable"))
                .when(conversations).triggerSummarizationIfNeeded(7L, 2);

        worker.process(1L, 42L, 7L, 0L, 2, "model", "prompt");

        assertThat(message.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
        assertThat(message.getMove().comment()).isEqualTo("Plains");
        assertThat(decision.getStatus()).isEqualTo(DecisionQueueItem.STATUS_WAITING);
        assertThat(decision.getMessageQueueItemId()).isEqualTo(42L);
    }

    private static DecisionQueueItem waiting(long messageId) {
        DecisionQueueItem decision = new DecisionQueueItem();
        decision.setStatus(DecisionQueueItem.STATUS_WAITING);
        decision.setMessageQueueItemId(messageId);
        return decision;
    }
}
