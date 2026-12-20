package com.mtg.commander.service;

import com.mtg.commander.config.AsyncConfig;
import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(AiMessageServiceTest.Config.class)
class AiMessageServiceTest {
    @Configuration
    @Import({AsyncConfig.class, AiMessageService.class, AiMessageWorker.class})
    static class Config {
        @Bean ActiveGameService activeGames() { return mock(ActiveGameService.class); }
        @Bean PlayerSeatService seats() { return mock(PlayerSeatService.class); }
        @Bean OllamaClient ollama() { return mock(OllamaClient.class); }
        @Bean AiAdminQueueItemRepository items() { return mock(AiAdminQueueItemRepository.class); }
        @Bean AiConversationService conversationService() { return mock(AiConversationService.class); }
        @Bean ContextAssemblyService contextAssembly() { return mock(ContextAssemblyService.class); }
        @Bean AiActionCallService actionCalls() { return mock(AiActionCallService.class); }
        @Bean Clock clock() { return Clock.systemUTC(); }
        @Bean TransactionTemplate transactions() {
            PlatformTransactionManager manager = mock(PlatformTransactionManager.class);
            when(manager.getTransaction(any())).thenAnswer(invocation -> new SimpleTransactionStatus());
            return new TransactionTemplate(manager);
        }
    }

    @Autowired AiMessageService service;
    @Autowired AiMessageWorker worker;
    @Autowired ActiveGameService activeGames;
    @Autowired PlayerSeatService seats;
    @Autowired OllamaClient ollama;
    @Autowired AiAdminQueueItemRepository items;
    @Autowired AiConversationService conversationService;
    @Autowired ContextAssemblyService contextAssembly;
    @Autowired AiActionCallService actionCalls;
    @Autowired TransactionTemplate transactions;
    private final ConcurrentHashMap<Long, AiAdminQueueItem> stored = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, CountDownLatch> completions = new ConcurrentHashMap<>();

    @BeforeEach
    void setUp() {
        reset(activeGames, seats, ollama, items, conversationService, contextAssembly, actionCalls);
        stored.clear();
        completions.clear();
        GameSession game = new GameSession();
        game.setId(1L);
        when(activeGames.getActiveGame()).thenReturn(game);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, false), new PlayerSeatDto(3, false)));
        when(seats.getOllamaModel(2)).thenReturn("slow-model");
        when(seats.getOllamaModel(3)).thenReturn("fast-model");
        when(contextAssembly.assembleMessage(any(), anyInt(), any()))
                .thenAnswer(invocation -> invocation.getArgument(2));
        when(actionCalls.process(anyInt(), any())).thenAnswer(invocation ->
                new AiActionCallService.ProcessedResponse(invocation.getArgument(1), false));
        AtomicLong ids = new AtomicLong();
        when(items.save(any(AiAdminQueueItem.class))).thenAnswer(invocation -> {
            AiAdminQueueItem item = invocation.getArgument(0);
            if (item.getId() == null) {
                item.setId(ids.incrementAndGet());
            }
            stored.put(item.getId(), item);
            CountDownLatch completion = completions.computeIfAbsent(item.getId(), key -> new CountDownLatch(1));
            if (!AiAdminQueueItem.STATUS_PENDING.equals(item.getStatus())) {
                completion.countDown();
            }
            return item;
        });
        when(items.findById(any())).thenAnswer(invocation -> Optional.ofNullable(stored.get(invocation.getArgument(0))));
        when(items.findByIdForUpdate(any())).thenAnswer(invocation -> Optional.ofNullable(stored.get(invocation.getArgument(0))));
        when(items.findByIdAndGameSessionId(any(), any()))
                .thenAnswer(invocation -> Optional.ofNullable(stored.get(invocation.getArgument(0))));
    }

    @Test
    void concurrentMessagesKeepTheirOwnSeatModelAndResponse() throws Exception {
        CountDownLatch slowStarted = new CountDownLatch(1);
        CountDownLatch releaseSlow = new CountDownLatch(1);
        when(ollama.generate("slow-model", "first")).thenAnswer(invocation -> {
            slowStarted.countDown();
            if (!releaseSlow.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Slow request was not released");
            }
            return "first response";
        });
        when(ollama.generate("fast-model", "second")).thenReturn("second response");

        try {
            AiAdminQueueItem first = service.sendMessage(2, "first");
            assertThat(slowStarted.await(2, TimeUnit.SECONDS)).isTrue();
            assertThat(first.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_PENDING);
            AiAdminQueueItem second = service.sendMessage(3, "second");
            awaitCompletion(second.getId());
            assertThat(second.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
            assertThat(second.getMove().comment()).isEqualTo("second response");
            assertThat(first.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_PENDING);
            releaseSlow.countDown();
            awaitCompletion(first.getId());
            assertThat(first.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
            assertThat(first.getSenderSeat()).isEqualTo(2);
            assertThat(first.getMove().comment()).isEqualTo("first response");
        } finally {
            releaseSlow.countDown();
        }
    }

    @Test
    void failuresAndChangedSeatsAreVisibleInTheQueue() throws InterruptedException {
        AiAdminQueueItem pending = new AiAdminQueueItem();
        pending.setId(7L);
        pending.setStatus(AiAdminQueueItem.STATUS_PENDING);
        stored.put(7L, pending);
        when(ollama.generate("model", "prompt")).thenReturn("response");
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, true)));
        worker.process(7L, 1L, 2, "model", "prompt");
        awaitCompletion(7L);
        assertThat(pending.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(pending.getErrorMessage()).contains("no longer AI-controlled");
    }

    @Test
    void changedGameCannotReceiveResponse() throws InterruptedException {
        AiAdminQueueItem pending = new AiAdminQueueItem();
        pending.setId(8L);
        pending.setStatus(AiAdminQueueItem.STATUS_PENDING);
        stored.put(8L, pending);
        GameSession otherGame = new GameSession();
        otherGame.setId(2L);
        when(activeGames.getActiveGame()).thenReturn(otherGame);
        when(ollama.generate("model", "prompt")).thenReturn("response");
        worker.process(8L, 1L, 2, "model", "prompt");
        awaitCompletion(8L);
        assertThat(pending.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(pending.getErrorMessage()).contains("active game changed");
    }

    @Test
    void generationFailureRecordsReasonAndKeepsPrompt() throws InterruptedException {
        AiAdminQueueItem pending = new AiAdminQueueItem();
        pending.setId(9L);
        pending.setStatus(AiAdminQueueItem.STATUS_PENDING);
        pending.setMove(new AiAdminQueueDtos.Move(List.of(), "prompt"));
        stored.put(9L, pending);
        when(ollama.generate("model", "prompt")).thenThrow(
                new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Ollama timed out."));
        worker.process(9L, 1L, 2, "model", "prompt");
        awaitCompletion(9L);
        assertThat(pending.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(pending.getErrorMessage()).isEqualTo("Ollama timed out.");
        assertThat(pending.getMove().comment()).isEqualTo("prompt");
    }

    @Test
    void marksInterruptedMessagesFailedOnStartup() {
        AiAdminQueueItem pending = new AiAdminQueueItem();
        pending.setStatus(AiAdminQueueItem.STATUS_PENDING);
        when(items.findByStatus(AiAdminQueueItem.STATUS_PENDING)).thenReturn(List.of(pending));
        worker.recoverInterruptedMessages();
        assertThat(pending.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(pending.getErrorMessage()).contains("restart");
        verify(items).saveAll(List.of(pending));
    }

    @Test
    void reportsExecutorRejectionAndMarksItemFailed() {
        AiMessageWorker rejectedWorker = mock(AiMessageWorker.class);
        doThrow(new TaskRejectedException("full")).when(rejectedWorker)
                .process(any(), any(), anyInt(), any(), any());
        AiMessageService rejecting = new AiMessageService(activeGames, seats, rejectedWorker, items,
                transactions, Clock.systemUTC(), "default", conversationService, contextAssembly);
        assertThatThrownBy(() -> rejecting.sendMessage(2, "hello"))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("queue is full");
        verify(rejectedWorker).fail(1L, "The AI message queue is full. Please try again later.");
    }

    @Test
    void rejectsInvalidInputBeforeSubmittingWork() {
        assertThatThrownBy(() -> service.sendMessage(1, "hello")).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.sendMessage(2, " ")).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.sendMessage(2, "x".repeat(4001))).isInstanceOf(ResponseStatusException.class);
        assertThat(stored).isEmpty();
    }

    @Test
    void promptAssemblyFailureMarksMessageFailed() {
        when(contextAssembly.assembleMessage(1L, 2, "hello"))
                .thenThrow(new IllegalStateException("History unavailable"));

        assertThatThrownBy(() -> service.sendMessage(2, "hello"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("History unavailable");
        assertThat(stored.get(1L).getStatus()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(stored.get(1L).getErrorMessage()).contains("prepare the AI message");
    }

    @Test
    void usesConfiguredDefaultWhenSeatHasNoAssignment() throws InterruptedException {
        when(seats.getOllamaModel(2)).thenReturn(null);
        when(ollama.generate("qwen3:8b", "hello")).thenReturn("ok");
        AiAdminQueueItem item = service.sendMessage(2, "hello");
        awaitCompletion(item.getId());
        assertThat(item.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
        assertThat(item.getMove().comment()).isEqualTo("ok");
    }

    private void awaitCompletion(Long id) throws InterruptedException {
        assertThat(completions.computeIfAbsent(id, key -> new CountDownLatch(1)).await(3, TimeUnit.SECONDS)).isTrue();
    }
}
