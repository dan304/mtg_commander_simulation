package com.mtg.commander.repository;

import com.mtg.commander.model.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
    Optional<GameSession> findBySlotKey(String slotKey);
    Optional<GameSession> findByDefaultTemplateTrue();
    Optional<GameSession> findByActiveGameTrue();
    List<GameSession> findAllByActiveGameTrue();
    List<GameSession> findAllByOrderByIdAsc();
    
    /**
     * Count distinct slot keys (unique saved games)
     * @return count of unique saved games
     */
    @Query("SELECT COUNT(DISTINCT g.slotKey) FROM GameSession g")
    long countDistinctSlotKeys();
}
