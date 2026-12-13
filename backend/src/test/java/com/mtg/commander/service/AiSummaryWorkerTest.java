package com.mtg.commander.service;

import com.mtg.commander.dto.OrchestratorDtos.ConversationItem;
import com.mtg.commander.model.AiConversationSummary;
import com.mtg.commander.repository.AiConversationSummaryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiSummaryWorkerTest {
    @Test
    void summarizesOldestSeatScopedEntriesWithoutReusingLegacySummary() {
        OllamaClient ollama = mock(OllamaClient.class);
        AiConversationHistoryService history = mock(AiConversationHistoryService.class);
        AiConversationSummaryRepository summaries = mock(AiConversationSummaryRepository.class);
        PlatformTransactionManager manager = mock(PlatformTransactionManager.class);
        when(manager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        AiSummaryWorker worker = new AiSummaryWorker(ollama, history, summaries,
                new TransactionTemplate(manager), Clock.systemUTC(), "model");
        List<ConversationItem> conversation = IntStream.range(0, 22)
                .mapToObj(index -> new ConversationItem("Admin", "Message " + index, Instant.EPOCH))
                .toList();
        AiConversationSummary legacy = new AiConversationSummary();
        legacy.setSummaryText("Unverified legacy summary");
        when(history.recent(7L, 2, Integer.MAX_VALUE)).thenReturn(conversation);
        when(summaries.findByGameSessionIdAndSeat(7L, 2)).thenReturn(Optional.of(legacy));
        when(ollama.generate(eq("model"), any())).thenAnswer(invocation -> {
            String prompt = invocation.getArgument(1);
            assertThat(prompt).contains("Message 0", "Message 1\n")
                    .doesNotContain("Message 2\n", "Message 21", "Unverified legacy summary");
            return "Safe summary";
        });

        worker.generateSummary(7L, 2);

        assertThat(legacy.getSummaryText()).isEqualTo("Safe summary");
        assertThat(legacy.isSeatScoped()).isTrue();
        assertThat(legacy.getSummarizedMessageCount()).isEqualTo(2);
    }
}
