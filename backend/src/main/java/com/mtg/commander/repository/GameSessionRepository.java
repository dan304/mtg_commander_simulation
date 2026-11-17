package com.mtg.commander.repository;

import com.mtg.commander.model.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
    Optional<GameSession> findBySlotKey(String slotKey);
}
