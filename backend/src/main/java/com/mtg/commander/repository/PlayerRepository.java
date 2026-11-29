package com.mtg.commander.repository;

import com.mtg.commander.model.Player;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerRepository extends BaseRepository<Player, Long> {
}
