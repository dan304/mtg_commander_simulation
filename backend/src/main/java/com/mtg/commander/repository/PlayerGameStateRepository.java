package com.mtg.commander.repository;

import com.mtg.commander.model.PlayerGameState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerGameStateRepository extends JpaRepository<PlayerGameState, Long> {
    @SuppressWarnings("checkstyle:MethodName")
    List<PlayerGameState> findByPlayer_IdOrderById(Long playerId);

    @SuppressWarnings("checkstyle:MethodName")
    List<PlayerGameState> findByGameSession_SlotKeyOrderBySeat(String slotKey);
}
