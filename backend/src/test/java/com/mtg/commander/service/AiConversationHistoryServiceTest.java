package com.mtg.commander.service;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.dto.OrchestratorDtos.ConversationItem;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.AiAdminQueueReply;
import com.mtg.commander.model.AiConversationSummary;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import com.mtg.commander.repository.AiConversationSummaryRepository;
import com.mtg.commander.repository.GameMessageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiConversationHistoryServiceTest {
    @Test
    void includesOnlySeatOwnedMessagesAndRepliesAddressedToSeat() {
        AiAdminQueueItemRepository items = mock(AiAdminQueueItemRepository.class);
        AiAdminQueueReplyRepository replies = mock(AiAdminQueueReplyRepository.class);
        GameMessageRepository messages = mock(GameMessageRepository.class);
        AiConversationHistoryService history = new AiConversationHistoryService(items, replies, messages);
        AiAdminQueueItem own = item(1L, 2, "Your private question", "My answer");
        AiAdminQueueItem other = item(2L, 3, "Other private question", "Other private answer");
        AiAdminQueueItem pending = item(3L, 2, "Current question", "Current question");
        pending.setStatus(AiAdminQueueItem.STATUS_PENDING);
        AiAdminQueueReply shared = reply(2L, List.of(2, 3), "Shared reply");
        AiAdminQueueReply privateReply = reply(2L, List.of(3), "Other private reply");
        when(items.findByGameSessionIdOrderByIdDesc(7L)).thenReturn(List.of(pending, other, own));
        when(replies.findByQueueItemIdInOrderByIdAsc(List.of(3L, 2L, 1L)))
                .thenReturn(List.of(shared, privateReply));
        GameMessage recent = text(GameMessage.Participant.ADMIN, "New text", "2026-01-01T00:00:00Z");
        when(messages.findRecentConversation(7L, GameMessage.Participant.PLAYER_2,
                List.of(GameMessage.Status.SENT, GameMessage.Status.ANSWERED), -1L, PageRequest.of(0, 20)))
                .thenReturn(List.of(recent));
        when(messages.findRecentConversation(7L, GameMessage.Participant.PLAYER_2,
                List.of(GameMessage.Status.SENT, GameMessage.Status.ANSWERED), -1L, PageRequest.of(0, 2)))
                .thenReturn(List.of(recent));

        assertThat(history.recent(7L, 2, 20))
                .extracting(ConversationItem::sender, ConversationItem::message)
                .containsExactly(
                        tuple("Admin", "Your private question"),
                        tuple("You", "My answer"),
                        tuple("Admin", "Shared reply"),
                        tuple("Admin", "New text"));
        assertThat(history.recent(7L, 2, 2)).extracting(ConversationItem::message)
                .containsExactly("Shared reply", "New text");
    }

    @Test
    void includesPersistedTextWithoutLegacyQueueAndRespectsTheHistoryLimit() {
        GameMessageRepository messages = mock(GameMessageRepository.class);
        AiConversationHistoryService history = new AiConversationHistoryService(
                mock(AiAdminQueueItemRepository.class), mock(AiAdminQueueReplyRepository.class), messages);
        GameMessage root = text(GameMessage.Participant.ADMIN, "Question", "2026-01-01T00:00:00Z");
        GameMessage response = text(GameMessage.Participant.PLAYER_2, "Answer", "2026-01-01T00:01:00Z");
        when(messages.findRecentConversation(7L, GameMessage.Participant.PLAYER_2,
                List.of(GameMessage.Status.SENT, GameMessage.Status.ANSWERED), -1L, PageRequest.of(0, 20)))
                .thenReturn(List.of(response, root));
        when(messages.findRecentConversation(7L, GameMessage.Participant.PLAYER_2,
                List.of(GameMessage.Status.SENT, GameMessage.Status.ANSWERED), -1L, PageRequest.of(0, 1)))
                .thenReturn(List.of(response));

        assertThat(history.recent(7L, 2, 20)).extracting(ConversationItem::sender, ConversationItem::message)
                .containsExactly(tuple("Admin", "Question"), tuple("You", "Answer"));
        assertThat(history.recent(7L, 2, 1)).extracting(ConversationItem::message).containsExactly("Answer");
    }

    @Test
    void ignoresLegacySummariesThatMayContainAnotherSeatsMessages() {
        AiConversationSummaryRepository summaries = mock(AiConversationSummaryRepository.class);
        AiConversationHistoryService history = mock(AiConversationHistoryService.class);
        AiConversationService service = new AiConversationService(history, summaries, Clock.systemUTC(),
                mock(AiSummaryWorker.class));
        AiConversationSummary summary = new AiConversationSummary();
        summary.setSummaryText("Legacy private data");
        when(summaries.findByGameSessionIdAndSeat(7L, 2)).thenReturn(Optional.of(summary));

        assertThat(service.getSummary(7L, 2)).isEmpty();
        assertThat(service.assemblePrompt(7L, 2, "Question")).doesNotContain("Legacy private data");
        summary.setSeatScoped(true);
        assertThat(service.getSummary(7L, 2)).isEqualTo("Legacy private data");
    }

    @Test
    void summaryIsNotScheduledUntilThereAreOlderMessagesToSummarize() {
        AiConversationHistoryService history = mock(AiConversationHistoryService.class);
        AiConversationService service = new AiConversationService(history, mock(AiConversationSummaryRepository.class),
                Clock.systemUTC(), mock(AiSummaryWorker.class));
        List<ConversationItem> messages = IntStream.range(0, 21)
                .mapToObj(index -> new ConversationItem("You", "Message " + index, Instant.EPOCH)).toList();
        when(history.recent(7L, 2, 100)).thenReturn(messages.subList(0, 20), messages);

        assertThat(service.shouldSummarize(7L, 2)).isFalse();
        assertThat(service.shouldSummarize(7L, 2)).isTrue();
    }

    private static AiAdminQueueItem item(long id, int seat, String question, String answer) {
        AiAdminQueueItem item = new AiAdminQueueItem();
        item.setId(id);
        item.setSenderSeat(seat);
        item.setAdminMessage(question);
        item.setMove(new AiAdminQueueDtos.Move(List.of(), answer));
        item.setCreatedAt(Instant.parse("2025-01-01T00:00:00Z"));
        return item;
    }

    private static AiAdminQueueReply reply(long itemId, List<Integer> seats, String message) {
        AiAdminQueueReply reply = new AiAdminQueueReply();
        reply.setQueueItemId(itemId);
        reply.setRecipientSeats(seats);
        reply.setMessage(message);
        reply.setCreatedAt(Instant.parse("2025-01-01T00:01:00Z"));
        return reply;
    }

    private static GameMessage text(GameMessage.Participant sender, String message, String sentAt) {
        GameMessage text = new GameMessage();
        text.setSender(sender);
        text.setText(message);
        text.setSentAt(Instant.parse(sentAt));
        return text;
    }
}
