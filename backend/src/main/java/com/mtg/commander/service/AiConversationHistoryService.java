package com.mtg.commander.service;

import com.mtg.commander.dto.OrchestratorDtos.ConversationItem;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.AiAdminQueueReply;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import com.mtg.commander.repository.GameMessageRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AiConversationHistoryService {
    private final AiAdminQueueItemRepository items;
    private final AiAdminQueueReplyRepository replies;
    private final GameMessageRepository messages;

    public AiConversationHistoryService(AiAdminQueueItemRepository items, AiAdminQueueReplyRepository replies,
                                        GameMessageRepository messages) {
        this.items = items;
        this.replies = replies;
        this.messages = messages;
    }

    @Transactional(readOnly = true)
    public List<ConversationItem> recent(Long gameId, int seat, int limit) {
        return recent(gameId, seat, limit, null);
    }

    @Transactional(readOnly = true)
    public List<ConversationItem> recent(Long gameId, int seat, int limit, Long excludedMessageId) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Conversation history limit must be positive.");
        }
        GameMessage.Participant player = GameMessage.Participant.player(seat);
        List<AiAdminQueueItem> found = items.findByGameSessionIdOrderByIdDesc(gameId);
        Map<Long, List<AiAdminQueueReply>> byItem = found.isEmpty() ? Map.of() : replies
                .findByQueueItemIdInOrderByIdAsc(found.stream().map(AiAdminQueueItem::getId).toList())
                .stream().collect(Collectors.groupingBy(AiAdminQueueReply::getQueueItemId));
        List<AiAdminQueueItem> selected = new ArrayList<>(found.stream()
                .filter(item -> (item.getSenderSeat() == seat
                        && !AiAdminQueueItem.STATUS_PENDING.equals(item.getStatus()))
                        || byItem.getOrDefault(item.getId(), List.of()).stream()
                        .anyMatch(reply -> reply.getRecipientSeats().contains(seat)))
                .toList());
        Collections.reverse(selected);
        List<ConversationItem> result = new ArrayList<>();
        for (AiAdminQueueItem item : selected) {
            if (item.getSenderSeat() == seat && !AiAdminQueueItem.STATUS_PENDING.equals(item.getStatus())) {
                if (item.getAdminMessage() != null && !item.getAdminMessage().isBlank()) {
                    result.add(new ConversationItem("Admin", item.getAdminMessage(), item.getCreatedAt()));
                }
                if (AiAdminQueueItem.STATUS_COMPLETED.equals(item.getStatus())) {
                    if (item.getMove() != null && item.getMove().comment() != null
                            && !item.getMove().comment().isBlank()) {
                        result.add(new ConversationItem("You", item.getMove().comment(), item.getCreatedAt()));
                    } else if (item.getDecision() != null) {
                        result.add(new ConversationItem("You",
                                item.getDecision().choice() + ": " + item.getDecision().reasoning(), item.getCreatedAt()));
                    }
                }
            }
            for (AiAdminQueueReply reply : byItem.getOrDefault(item.getId(), List.of())) {
                if (reply.getRecipientSeats().contains(seat)) {
                    result.add(new ConversationItem("Admin", reply.getMessage(), reply.getCreatedAt()));
                }
            }
        }
        List<GameMessage> textMessages = new ArrayList<>(messages.findRecentConversation(gameId, player,
                List.of(GameMessage.Status.SENT, GameMessage.Status.ANSWERED),
                excludedMessageId == null ? -1L : excludedMessageId, PageRequest.of(0, limit)));
        Collections.reverse(textMessages);
        for (GameMessage message : textMessages) {
            result.add(new ConversationItem(message.getSender() == GameMessage.Participant.ADMIN ? "Admin" : "You",
                    message.getText(), message.getSentAt()));
        }
        result.sort(Comparator.comparing(ConversationItem::timestamp));
        return List.copyOf(result.subList(Math.max(0, result.size() - limit), result.size()));
    }
}
