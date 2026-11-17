package com.mtg.commander.repository;

import com.mtg.commander.model.Player;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlayerRepository extends BaseRepository<Player, Long> {
    Optional<Player> findByGameSessionIdAndPlayerId(Long gameSessionId, int playerId);
}
