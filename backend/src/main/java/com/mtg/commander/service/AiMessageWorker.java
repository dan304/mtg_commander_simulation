package com.mtg.commander.service;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AiMessageWorker {
    private static final Logger LOG = LoggerFactory.getLogger(AiMessageWorker.class);
    private final OllamaClient ollama;
    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final AiAdminQueueItemRepository items;
    private final TransactionTemplate transactions;
    private final AiConversationService conversationService;
    private final AiActionCallService actionCalls;

    public AiMessageWorker(OllamaClient ollama, ActiveGameService activeGames, PlayerSeatService seats,
                           AiAdminQueueItemRepository items, TransactionTemplate transactions,
                           AiConversationService conversationService, AiActionCallService actionCalls) {
        this.ollama = ollama;
        this.activeGames = activeGames;
        this.seats = seats;
        this.items = items;
        this.transactions = transactions;
        this.conversationService = conversationService;
        this.actionCalls = actionCalls;
    }

    @Async("aiMessageExecutor")
    public void process(Long itemId, Long gameId, int seat, String model, String message) {
        try {
            String response = ollama.generate(model, message);
            transactions.executeWithoutResult(status -> {
                if (!gameId.equals(activeGames.getActiveGame().getId())) {
                    throw new IllegalStateException("The active game changed while the AI was responding.");
                }
                if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && !entry.human())) {
                    throw new IllegalStateException("The target seat is no longer AI-controlled.");
                }
                AiAdminQueueItem item = items.findByIdAndGameSessionId(itemId, gameId)
                        .orElseThrow(() -> new IllegalStateException("The queue item no longer exists."));
                if (!AiAdminQueueItem.STATUS_PENDING.equals(item.getStatus())) {
                    LOG.info("Discarded stale response for AI message {}", itemId);
                    return;
                }
                if (item.getSenderSeat() != seat) {
                    throw new IllegalStateException("The AI message belongs to a different seat.");
                }
                AiActionCallService.ProcessedResponse processed = actionCalls.process(seat, response);
                item.setMove(new AiAdminQueueDtos.Move(List.of(), processed.text()));
                item.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
                items.save(item);
            });
        } catch (Exception exception) {
            LOG.error("AI message {} failed", itemId, exception);
            String reason = exception instanceof ResponseStatusException
                    ? ((ResponseStatusException) exception).getReason() : exception.getMessage();
            fail(itemId, reason == null || reason.isBlank() ? "AI processing failed. Check the server logs." : reason);
        }
    }

    public void fail(Long itemId, String reason) {
        transactions.executeWithoutResult(status -> {
            AiAdminQueueItem item = items.findByIdForUpdate(itemId)
                    .orElseThrow(() -> new IllegalStateException("Queue item not found: " + itemId));
            if (!AiAdminQueueItem.STATUS_PENDING.equals(item.getStatus())) {
                return;
            }
            item.setStatus(AiAdminQueueItem.STATUS_FAILED);
            item.setErrorMessage(reason.length() > 1000 ? reason.substring(0, 1000) : reason);
            items.save(item);
        });
    }

    @EventListener(ApplicationReadyEvent.class)
    public void recoverInterruptedMessages() {
        transactions.executeWithoutResult(status -> {
            List<AiAdminQueueItem> pending = items.findByStatus(AiAdminQueueItem.STATUS_PENDING);
            for (AiAdminQueueItem item : pending) {
                item.setStatus(AiAdminQueueItem.STATUS_FAILED);
                item.setErrorMessage("AI processing was interrupted by a server restart. Please send the message again.");
            }
            items.saveAll(pending);
            if (!pending.isEmpty()) {
                LOG.warn("Marked {} interrupted AI messages as failed", pending.size());
            }
        });
    }
}
