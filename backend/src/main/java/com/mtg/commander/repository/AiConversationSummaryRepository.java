package com.mtg.commander.repository;

import com.mtg.commander.model.AiConversationSummary;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiConversationSummaryRepository extends BaseRepository<AiConversationSummary, Long> {
    
    /**
     * Find summary for a specific game session and seat.
     */
    Optional<AiConversationSummary> findByGameSessionIdAndSeat(Long gameSessionId, int seat);
    
    /**
     * Check if a summary exists for a specific game session and seat.
     */
    boolean existsByGameSessionIdAndSeat(Long gameSessionId, int seat);
}