package com.mtg.commander.repository;

import com.mtg.commander.model.PendingScry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PendingScryRepository extends JpaRepository<PendingScry, Long> {
    List<PendingScry> findByGameSessionIdAndPlayerSeatAndCompletedFalseOrderByIdAsc(Long gameSessionId, int seat);

    boolean existsByGameSessionIdAndPlayerSeatAndCompletedFalse(Long gameSessionId, int seat);

    Optional<PendingScry> findByIdAndGameSessionIdAndPlayerSeatAndCompletedFalse(
            Long id, Long gameSessionId, int seat);
}
