package com.mtg.commander.service;

import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.AiAdminQueueReply;
import com.mtg.commander.model.AiConversationSummary;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import com.mtg.commander.repository.AiConversationSummaryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AiConversationService {
    private static final Logger LOG = LoggerFactory.getLogger(AiConversationService.class);
    
    // Thresholds for triggering summarization
    private static final int MAX_CHARACTERS_BEFORE_SUMMARY = 8000;
    private static final int MAX_MESSAGES_BEFORE_SUMMARY = 10;
    private static final int RECENT_ITEMS_TO_KEEP = 20;
    
    private final AiAdminQueueItemRepository queueItemRepository;
    private final AiAdminQueueReplyRepository replyRepository;
    private final AiConversationSummaryRepository summaryRepository;
    private final Clock clock;
    private final AiSummaryWorker summaryWorker;
    
    public AiConversationService(AiAdminQueueItemRepository queueItemRepository,
                                  AiAdminQueueReplyRepository replyRepository,
                                  AiConversationSummaryRepository summaryRepository,
                                  Clock clock,
                                  AiSummaryWorker summaryWorker) {
        this.queueItemRepository = queueItemRepository;
        this.replyRepository = replyRepository;
        this.summaryRepository = summaryRepository;
        this.clock = clock;
        this.summaryWorker = summaryWorker;
    }
    
    /**
     * Assemble the full prompt including system prompt, summary, and recent conversation.
     * Uses existing queue items and replies as conversation history.
     */
    @Transactional(readOnly = true)
    public String assemblePrompt(Long gameSessionId, int seat, String userMessage) {
        StringBuilder prompt = new StringBuilder();
        
        // Section 1: System Prompt
        prompt.append("You are Player ").append(seat).append(".\n");
        prompt.append("You are participating in an MTG Commander game.\n");
        prompt.append("Provide strategic advice based on the conversation history and long-term memory.\n\n");
        
        // Section 2: Long-Term Summary (if exists)
        Optional<AiConversationSummary> summaryOpt = summaryRepository.findByGameSessionIdAndSeat(gameSessionId, seat);
        if (summaryOpt.isPresent()) {
            prompt.append("Long-Term Memory:\n");
            prompt.append(summaryOpt.get().getSummaryText()).append("\n\n");
        }
        
        // Section 3: Recent Conversation from queue items and replies
        List<AiAdminQueueItem> recentItems = getRecentConversationForSeat(gameSessionId, seat, RECENT_ITEMS_TO_KEEP);
        if (!recentItems.isEmpty()) {
            prompt.append("Recent Conversation:\n");
            
            for (AiAdminQueueItem item : recentItems) {
                // Admin message (from queue item's move.comment)
                if (item.getMove() != null && item.getMove().comment() != null && !item.getMove().comment().isBlank()) {
                    prompt.append("Admin: ").append(item.getMove().comment()).append("\n");
                }
                
                // AI response (from replies to this queue item)
                List<AiAdminQueueReply> replies = replyRepository.findByQueueItemIdInOrderByIdAsc(List.of(item.getId()));
                for (AiAdminQueueReply reply : replies) {
                    if (reply.getRecipientSeats() != null && reply.getRecipientSeats().contains(seat)) {
                        prompt.append("You: ").append(reply.getMessage()).append("\n");
                    }
                }
            }
            prompt.append("\n");
        }
        
        // Current user message
        prompt.append("Admin: ").append(userMessage).append("\n");
        prompt.append("You: ");
        
        return prompt.toString();
    }
    
    /**
     * Get recent conversation items for a specific seat.
     */
    private List<AiAdminQueueItem> getRecentConversationForSeat(Long gameSessionId, int seat, int limit) {
        // Get all completed queue items for this game session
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
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    /**
     * Check if summarization is needed based on character count or message count.
     */
    @Transactional(readOnly = true)
    public boolean shouldSummarize(Long gameSessionId, int seat) {
        List<AiAdminQueueItem> recentItems = getRecentConversationForSeat(gameSessionId, seat, 100);
        
        long charCount = 0;
        for (AiAdminQueueItem item : recentItems) {
            if (item.getMove() != null && item.getMove().comment() != null) {
                charCount += item.getMove().comment().length();
            }
            
            List<AiAdminQueueReply> replies = replyRepository.findByQueueItemIdInOrderByIdAsc(List.of(item.getId()));
            for (AiAdminQueueReply reply : replies) {
                if (reply.getRecipientSeats() != null && reply.getRecipientSeats().contains(seat)) {
                    charCount += reply.getMessage().length();
                }
            }
        }
        
        long messageCount = recentItems.size();
        
        boolean needsSummary = charCount > MAX_CHARACTERS_BEFORE_SUMMARY || 
                               messageCount >= MAX_MESSAGES_BEFORE_SUMMARY;
        
        if (needsSummary) {
            LOG.info("Conversation for game {} seat {} exceeds threshold ({} chars, {} messages), triggering summarization",
                     gameSessionId, seat, charCount, messageCount);
        }
        
        return needsSummary;
    }
    
    /**
     * Trigger asynchronous summarization if needed.
     */
    public void triggerSummarizationIfNeeded(Long gameSessionId, int seat) {
        if (shouldSummarize(gameSessionId, seat)) {
            try {
                summaryWorker.generateSummary(gameSessionId, seat);
            } catch (Exception e) {
                LOG.error("Failed to trigger summarization for game {} seat {}", gameSessionId, seat, e);
                // Don't fail the main request - summarization is best-effort
            }
        }
    }
    
    /**
     * Get the current summary for a seat (or empty string if none exists).
     */
    @Transactional(readOnly = true)
    public String getSummary(Long gameSessionId, int seat) {
        return summaryRepository.findByGameSessionIdAndSeat(gameSessionId, seat)
                .map(AiConversationSummary::getSummaryText)
                .orElse("");
    }
    
    /**
     * Update the summary manually (admin edit).
     */
    @Transactional
    public void updateSummary(Long gameSessionId, int seat, String summaryText) {
        AiConversationSummary summary = summaryRepository.findByGameSessionIdAndSeat(gameSessionId, seat)
                .orElseGet(() -> {
                    AiConversationSummary newSummary = new AiConversationSummary();
                    newSummary.setGameSessionId(gameSessionId);
                    newSummary.setSeat(seat);
                    newSummary.setSummarizedMessageCount(0);
                    return newSummary;
                });
        
        summary.setSummaryText(summaryText);
        summary.setUpdatedAt(clock.instant());
        summaryRepository.save(summary);
        
        LOG.info("Updated summary for game {} seat {}", gameSessionId, seat);
    }
}