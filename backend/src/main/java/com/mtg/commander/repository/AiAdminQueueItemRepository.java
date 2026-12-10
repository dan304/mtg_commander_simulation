package com.mtg.commander.repository;

import com.mtg.commander.model.AiAdminQueueItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface AiAdminQueueItemRepository extends JpaRepository<AiAdminQueueItem, Long> {
    List<AiAdminQueueItem> findByGameSessionIdOrderByIdDesc(Long gameSessionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AiAdminQueueItem> findByIdAndGameSessionId(Long id, Long gameSessionId);
}
