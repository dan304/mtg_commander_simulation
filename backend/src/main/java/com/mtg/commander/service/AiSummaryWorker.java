package com.mtg.commander.service;

import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.AiAdminQueueReply;
import com.mtg.commander.model.AiConversationSummary;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import com.mtg.commander.repository.AiConversationSummaryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiSummaryWorker {
    private static final Logger LOG = LoggerFactory.getLogger(AiSummaryWorker.class);
    private static final int MAX_SUMMARY_LENGTH = 1000;
    private static final int RECENT_ITEMS_TO_KEEP = 20;
    
    private final OllamaClient ollama;
    private final AiAdminQueueItemRepository queueItemRepository;
    private final AiAdminQueueReplyRepository replyRepository;
    private final AiConversationSummaryRepository summaryRepository;
    private final TransactionTemplate transactions;
    private final Clock clock;
    private final String defaultModel;
    
    public AiSummaryWorker(OllamaClient ollama,
                           AiAdminQueueItemRepository queueItemRepository,
                           AiAdminQueueReplyRepository replyRepository,
                           AiConversationSummaryRepository summaryRepository,
                           TransactionTemplate transactions,
                           Clock clock,
                           @org.springframework.beans.factory.annotation.Value("${app.ollama.model:qwen3:8b}") String defaultModel) {
        this.ollama = ollama;
        this.queueItemRepository = queueItemRepository;
        this.replyRepository = replyRepository;
        this.summaryRepository = summaryRepository;
        this.transactions = transactions;
        this.clock = clock;
        this.defaultModel = defaultModel;
    }
    
    /**
     * Generate a summary asynchronously for a conversation.
     */
    @Async("aiMessageExecutor")
    public void generateSummary(Long gameSessionId, int seat) {
        try {
            LOG.info("Starting summarization for game {} seat {}", gameSessionId, seat);
            
            // Get current summary (if any)
            String currentSummary = summaryRepository.findByGameSessionIdAndSeat(gameSessionId, seat)
                    .map(AiConversationSummary::getSummaryText)
                    .orElse("");
            
            // Get all conversation items for this seat
            List<AiAdminQueueItem> allItems = getConversationForSeat(gameSessionId, seat);
            
            if (allItems.isEmpty()) {
                LOG.info("No conversation items to summarize for game {} seat {}", gameSessionId, seat);
                return;
            }
            
            // Keep only recent items, summarize the rest
            int keepCount = Math.min(RECENT_ITEMS_TO_KEEP, allItems.size());
            List<AiAdminQueueItem> itemsToSummarize = allItems.subList(0, allItems.size() - keepCount);
            
            if (itemsToSummarize.isEmpty()) {
                LOG.info("No old items to summarize for game {} seat {}", gameSessionId, seat);
                return;
            }
            
            // Build summarization prompt from queue items and replies
            String prompt = buildSummarizationPrompt(currentSummary, itemsToSummarize, seat);
            
            // Call Ollama to generate summary
            String generatedSummary = ollama.generate(defaultModel, prompt);
            
            // Truncate if too long
            final String newSummary;
            if (generatedSummary.length() > MAX_SUMMARY_LENGTH) {
                newSummary = generatedSummary.substring(0, MAX_SUMMARY_LENGTH);
                LOG.warn("Summary truncated to {} characters for game {} seat {}", MAX_SUMMARY_LENGTH, gameSessionId, seat);
            } else {
                newSummary = generatedSummary;
            }
            
            // Update or create summary in database
            transactions.executeWithoutResult(status -> {
                AiConversationSummary summary = summaryRepository.findByGameSessionIdAndSeat(gameSessionId, seat)
                        .orElseGet(() -> {
                            AiConversationSummary newSummaryEntity = new AiConversationSummary();
                            newSummaryEntity.setGameSessionId(gameSessionId);
                            newSummaryEntity.setSeat(seat);
                            return newSummaryEntity;
                        });
                
                summary.setSummaryText(newSummary);
                summary.setUpdatedAt(clock.instant());
                summary.setSummarizedMessageCount(itemsToSummarize.size());
                summaryRepository.save(summary);
            });
            
            LOG.info("Successfully generated summary for game {} seat {}", gameSessionId, seat);
            
        } catch (Exception e) {
            LOG.error("Failed to generate summary for game {} seat {}", gameSessionId, seat, e);
            // Don't throw - summarization failure should not break the main flow
            // Existing summary remains unchanged, can be retried later
        }
    }
    
    /**
     * Get all conversation items for a specific seat.
     */
    private List<AiAdminQueueItem> getConversationForSeat(Long gameSessionId, int seat) {
        List<AiAdminQueueItem> allItems = queueItemRepository.findByGameSessionIdOrderByIdDesc(gameSessionId);
        
        // Filter to only include items that have replies for this seat or are from this seat
        return allItems.stream()
                .filter(item -> {
                    // Check if item has replies for this seat
                    List<AiAdminQueueReply> replies = replyRepository.findByQueueItemIdInOrderByIdAsc(List.of(item.getId()));
                    boolean hasReplyForSeat = replies.stream()
                            .anyMatch(reply -> reply.getRecipientSeats() != null && reply.getRecipientSeats().contains(seat));
                    
                    // Or if the item was sent to this seat
                    boolean isFromSeat = item.getSenderSeat() == seat;
                    
                    return hasReplyForSeat || isFromSeat;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Build the prompt for generating a summary from queue items and replies.
     */
    private String buildSummarizationPrompt(String currentSummary, List<AiAdminQueueItem> items, int seat) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("Create an updated summary of this conversation.\n\n");
        
        if (!currentSummary.isBlank()) {
            prompt.append("Current Summary:\n");
            prompt.append(currentSummary).append("\n\n");
        }
        
        prompt.append("Conversation to Summarize:\n");
        
        for (AiAdminQueueItem item : items) {
            // Admin message (from queue item's move.comment)
            if (item.getMove() != null && item.getMove().comment() != null && !item.getMove().comment().isBlank()) {
                prompt.append("Admin: ").append(item.getMove().comment()).append("\n");
            }
            
            // AI response (from replies to this queue item)
            List<AiAdminQueueReply> replies = replyRepository.findByQueueItemIdInOrderByIdAsc(List.of(item.getId()));
            for (AiAdminQueueReply reply : replies) {
                if (reply.getRecipientSeats() != null && reply.getRecipientSeats().contains(seat)) {
                    prompt.append("AI: ").append(reply.getMessage()).append("\n");
                }
            }
        }
        
        prompt.append("\nPreserve:\n");
        prompt.append("- Strategic assessments\n");
        prompt.append("- Player evaluations\n");
        prompt.append("- Important conclusions\n");
        prompt.append("- Open questions\n");
        prompt.append("- Human preferences\n\n");
        
        prompt.append("Maximum length: ").append(MAX_SUMMARY_LENGTH).append(" characters.\n");
        prompt.append("Summary:");
        
        return prompt.toString();
    }
}