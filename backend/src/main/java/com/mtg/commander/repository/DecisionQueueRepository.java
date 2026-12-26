package com.mtg.commander.repository;

import com.mtg.commander.model.DecisionQueueItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Collection;

@Repository
public interface DecisionQueueRepository extends JpaRepository<DecisionQueueItem, Long> {
    
    /**
     * Find all pending decisions for a specific game session and player seat.
     */
    List<DecisionQueueItem> findByGameSessionIdAndPlayerSeatAndStatusOrderByCreatedAtAsc(
            Long gameSessionId, int playerSeat, String status);
    
    /**
     * Find all pending decisions for a specific game session.
     */
    List<DecisionQueueItem> findByGameSessionIdAndStatusOrderByCreatedAtAsc(
            Long gameSessionId, String status);

    List<DecisionQueueItem> findByGameSessionIdAndStatusInOrderByCreatedAtAscIdAsc(
            Long gameSessionId, Collection<String> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<DecisionQueueItem> findByGameSessionIdAndStatusInOrderByIdAsc(
            Long gameSessionId, Collection<String> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<DecisionQueueItem> findByGameSessionIdAndStatusInAndActionPayloadContainingOrderByIdAsc(
            Long gameSessionId, Collection<String> statuses, String action);

    List<DecisionQueueItem> findByGameSessionIdAndPlayerSeatAndStatusInOrderByCreatedAtAscIdAsc(
            Long gameSessionId, int playerSeat, Collection<String> statuses);
    
    /**
     * Find a specific decision by ID and game session (for security).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<DecisionQueueItem> findByIdAndGameSessionId(Long id, Long gameSessionId);
    
    /**
     * Count pending decisions for a player seat in a game.
     */
    @Query("SELECT COUNT(d) FROM DecisionQueueItem d WHERE d.gameSessionId = :gameSessionId " +
           "AND d.playerSeat = :playerSeat AND d.status = :status")
    long countPendingDecisions(@Param("gameSessionId") Long gameSessionId, 
                                @Param("playerSeat") int playerSeat, 
                                @Param("status") String status);
    
    /**
     * Find the next pending decision for a player (oldest first).
     */
    Optional<DecisionQueueItem> findFirstByGameSessionIdAndPlayerSeatAndStatusOrderByCreatedAtAscIdAsc(
            Long gameSessionId, int playerSeat, String status);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<DecisionQueueItem> findByMessageQueueItemIdIn(Collection<Long> messageQueueItemIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<DecisionQueueItem> findByStatusAndMessageQueueItemIdIsNotNull(String status);
}