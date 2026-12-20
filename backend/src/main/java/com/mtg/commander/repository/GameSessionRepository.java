package com.mtg.commander.repository;

import com.mtg.commander.model.GameSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
    Optional<GameSession> findBySlotKey(String slotKey);
    Optional<GameSession> findByDefaultTemplateTrue();
    Optional<GameSession> findByActiveGameTrue();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<GameSession> findAllByActiveGameTrue();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select game from GameSession game where game.id = :id")
    Optional<GameSession> findByIdForUpdate(@Param("id") Long id);
    List<GameSession> findAllByOrderByIdAsc();
    
    /**
     * Count distinct slot keys (unique saved games)
     * @return count of unique saved games
     */
    @Query("SELECT COUNT(DISTINCT g.slotKey) FROM GameSession g")
    long countDistinctSlotKeys();
}
