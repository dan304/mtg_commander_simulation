package com.mtg.commander.repository;

import com.mtg.commander.model.PlayerSeat;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlayerSeatRepository extends BaseRepository<PlayerSeat, Integer> {
    Optional<PlayerSeat> findByApiKey(String apiKey);
}
