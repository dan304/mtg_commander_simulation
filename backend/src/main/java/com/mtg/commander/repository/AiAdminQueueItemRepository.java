package com.mtg.commander.repository;

import com.mtg.commander.model.AiAdminQueueItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AiAdminQueueItemRepository extends JpaRepository<AiAdminQueueItem, Long> {
    List<AiAdminQueueItem> findByGameSessionIdOrderByIdDesc(Long gameSessionId);
    List<AiAdminQueueItem> findByStatus(String status);

    List<AiAdminQueueItem> findByGameSessionIdAndSenderSeatAndHumanDirectMessageTrueAndHumanMessageAcknowledgedFalseAndStatusOrderByIdAsc(
            Long gameSessionId, int senderSeat, String status);
    
    List<AiAdminQueueItem> findByGameSessionIdAndSenderSeatAndStatusOrderByCreatedAtDesc(
            Long gameSessionId, Integer senderSeat, String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AiAdminQueueItem> findByIdAndGameSessionId(Long id, Long gameSessionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select item from AiAdminQueueItem item where item.id = :id")
    Optional<AiAdminQueueItem> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AiAdminQueueItem> findByAccessRequestId(Long accessRequestId);
}
