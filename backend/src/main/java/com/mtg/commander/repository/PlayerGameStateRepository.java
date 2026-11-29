package com.mtg.commander.repository;

import com.mtg.commander.model.PlayerGameState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerGameStateRepository extends JpaRepository<PlayerGameState, Long> {
    List<PlayerGameState> findByPlayer_IdOrderById(Long playerId);
    List<PlayerGameState> findByGameSession_SlotKeyOrderBySeat(String slotKey);
}
