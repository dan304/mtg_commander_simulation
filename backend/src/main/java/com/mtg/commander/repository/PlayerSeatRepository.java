package com.mtg.commander.repository;

import com.mtg.commander.model.PlayerSeat;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;

import java.util.Optional;

@Repository
public interface PlayerSeatRepository extends BaseRepository<PlayerSeat, Integer> {
    Optional<PlayerSeat> findByApiKey(String apiKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from PlayerSeat s where s.seatNumber = :seatNumber")
    Optional<PlayerSeat> findLockedBySeatNumber(int seatNumber);
}
