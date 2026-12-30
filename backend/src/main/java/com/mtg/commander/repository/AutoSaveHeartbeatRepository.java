package com.mtg.commander.repository;

import com.mtg.commander.model.AutoSaveHeartbeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AutoSaveHeartbeatRepository extends JpaRepository<AutoSaveHeartbeat, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select heartbeat from AutoSaveHeartbeat heartbeat where heartbeat.id = ?1")
    Optional<AutoSaveHeartbeat> findLocked(long id);
}
