package com.mtg.commander.repository;

import org.springframework.stereotype.Repository;
import com.mtg.commander.model.Player;

/** Player persistence queries will be used by the planned game-state save/load service. */
@Repository
public class PlayerRepository extends BaseRepository<Player, Long>{

    Player findByPlayerId(int id);
    
}
