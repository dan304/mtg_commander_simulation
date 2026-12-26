package com.mtg.commander.service;

import com.mtg.commander.dto.OrchestratorDtos.ConversationItem;
import com.mtg.commander.model.AiConversationSummary;
import com.mtg.commander.repository.AiConversationSummaryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

@Service
public class AiConversationService {
    private static final Logger LOG = LoggerFactory.getLogger(AiConversationService.class);
    
    // Thresholds for triggering summarization
    private static final int MAX_CHARACTERS_BEFORE_SUMMARY = 8000;
    private static final int MAX_MESSAGES_BEFORE_SUMMARY = 10;
    private static final int RECENT_MESSAGES_TO_KEEP = 20;
    
    private final AiConversationHistoryService history;
    private final AiConversationSummaryRepository summaryRepository;
    private final Clock clock;
    private final AiSummaryWorker summaryWorker;
    
    public AiConversationService(AiConversationHistoryService history,
                                  AiConversationSummaryRepository summaryRepository,
                                  Clock clock,
                                  AiSummaryWorker summaryWorker) {
        this.history = history;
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
        Optional<AiConversationSummary> summaryOpt = summaryRepository.findByGameSessionIdAndSeat(gameSessionId, seat)
                .filter(AiConversationSummary::isSeatScoped);
        if (summaryOpt.isPresent()) {
            prompt.append("Long-Term Memory:\n");
            prompt.append(summaryOpt.get().getSummaryText()).append("\n\n");
        }
        
        // Section 3: Recent Conversation from queue items and replies
        List<ConversationItem> recentItems = recentConversation(gameSessionId, seat);
        if (!recentItems.isEmpty()) {
            prompt.append("Recent Conversation:\n");
            for (ConversationItem item : recentItems) {
                prompt.append(item.sender()).append(": ").append(item.message()).append("\n");
            }
            prompt.append("\n");
        }
        
        // Current user message
        prompt.append("Admin: ").append(userMessage).append("\n");
        prompt.append("You: ");
        
        return prompt.toString();
    }
    
    @Transactional(readOnly = true)
    public List<ConversationItem> recentConversation(Long gameSessionId, int seat) {
        return history.recent(gameSessionId, seat, RECENT_MESSAGES_TO_KEEP);
    }

    @Transactional(readOnly = true)
    public List<ConversationItem> recentConversation(Long gameSessionId, int seat, Long excludedMessageId) {
        return history.recent(gameSessionId, seat, RECENT_MESSAGES_TO_KEEP, excludedMessageId);
    }
    
    /**
     * Check if summarization is needed based on character count or message count.
     */
    @Transactional(readOnly = true)
    public boolean shouldSummarize(Long gameSessionId, int seat) {
        List<ConversationItem> recentItems = history.recent(gameSessionId, seat, 100);
        long charCount = recentItems.stream().mapToLong(item -> item.message().length()).sum();
        long messageCount = recentItems.size();
        
        boolean needsSummary = messageCount > RECENT_MESSAGES_TO_KEEP
                && (charCount > MAX_CHARACTERS_BEFORE_SUMMARY || messageCount >= MAX_MESSAGES_BEFORE_SUMMARY);
        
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
                .filter(AiConversationSummary::isSeatScoped)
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
        summary.setSeatScoped(true);
        summary.setUpdatedAt(clock.instant());
        summaryRepository.save(summary);
        
        LOG.info("Updated summary for game {} seat {}", gameSessionId, seat);
    }
}