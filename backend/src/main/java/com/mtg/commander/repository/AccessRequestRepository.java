package com.mtg.commander.repository;

import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AccessRequestRepository extends JpaRepository<AccessRequest, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from AccessRequest r where r.id = :id")
    Optional<AccessRequest> findByIdForUpdate(@Param("id") Long id);

    List<AccessRequest> findByGameSessionIdAndStatusOrderByCreatedAtAsc(Long gameSessionId, AccessRequestStatus status);

    List<AccessRequest> findByGameSessionIdOrderByCreatedAtDesc(Long gameSessionId);

    List<AccessRequest> findByGameSessionIdAndStatusAndExpiresAtBefore(
            Long gameSessionId, AccessRequestStatus status, Instant now);
}
