package com.mtg.commander.repository;

import com.mtg.commander.model.DecisionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface DecisionHistoryRepository extends JpaRepository<DecisionHistory, Long> {
    
    /**
     * Get all decision history for a game session, ordered by creation time.
     */
    List<DecisionHistory> findByGameSessionIdOrderByCreatedAtAsc(Long gameSessionId);
    
    /**
     * Get recent decision history for a specific player.
     */
    List<DecisionHistory> findByGameSessionIdAndPlayerSeatOrderByCreatedAtDesc(
            Long gameSessionId, int playerSeat);

    List<DecisionHistory> findByGameSessionIdAndPlayerSeatOrderByResolvedAtDescIdDesc(
            Long gameSessionId, int playerSeat, Pageable pageable);
    
    /**
     * Get decision history within a time range (for context assembly).
     */
    @Query("SELECT h FROM DecisionHistory h WHERE h.gameSessionId = :gameSessionId " +
           "AND h.createdAt >= :fromTime ORDER BY h.createdAt DESC")
    List<DecisionHistory> findRecentDecisions(@Param("gameSessionId") Long gameSessionId, 
                                               @Param("fromTime") Instant fromTime);
    
    /**
     * Count decisions by result type for statistics.
     */
    @Query("SELECT COUNT(h) FROM DecisionHistory h WHERE h.gameSessionId = :gameSessionId " +
           "AND h.result = :result")
    long countByResult(@Param("gameSessionId") Long gameSessionId, @Param("result") String result);
    
    /**
     * Delete all history for a game session (used when clearing state).
     */
    void deleteByGameSessionId(Long gameSessionId);
}