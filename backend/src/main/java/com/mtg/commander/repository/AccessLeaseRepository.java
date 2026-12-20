package com.mtg.commander.repository;

import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessLeaseStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AccessLeaseRepository extends JpaRepository<AccessLease, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from AccessLease l where l.id = :id")
    Optional<AccessLease> findByIdForUpdate(@Param("id") Long id);

    List<AccessLease> findByGameSessionIdAndStatusOrderByCreatedAtAsc(Long gameSessionId, AccessLeaseStatus status);

    List<AccessLease> findByGameSessionIdAndRequesterSeatAndStatusOrderByCreatedAtAsc(
            Long gameSessionId, int requesterSeat, AccessLeaseStatus status);

    List<AccessLease> findByGameSessionIdOrderByCreatedAtDesc(Long gameSessionId);

    List<AccessLease> findByGameSessionIdAndStatusAndExpiresAtBefore(
            Long gameSessionId, AccessLeaseStatus status, Instant now);

    @Query("""
            select l from AccessLease l
             where l.status = com.mtg.commander.model.AccessLeaseStatus.ACTIVE
               and l.expiresAt > :now
               and (:gameSessionId is null or l.gameSessionId = :gameSessionId)
               and (:seat is null or l.requesterSeat = :seat or l.targetSeat = :seat)
             order by l.createdAt desc
            """)
    List<AccessLease> findActiveFiltered(@Param("now") Instant now,
                                        @Param("gameSessionId") Long gameSessionId,
                                        @Param("seat") Integer seat, Pageable pageable);

    /**
     * Atomically spends one use. Returns 0 when the lease belongs to another seat or game, is not active,
     * has expired or has no uses left, so every failed check fails closed.
     */
    @Modifying(flushAutomatically = true)
    @Query("""
            update AccessLease l
               set l.usesConsumed = l.usesConsumed + 1,
                   l.consumedAt = :now,
                   l.status = case when l.usesConsumed + 1 >= l.maxUses
                                   then com.mtg.commander.model.AccessLeaseStatus.CONSUMED
                                   else com.mtg.commander.model.AccessLeaseStatus.ACTIVE end
             where l.id = :id
               and l.requesterSeat = :seat
               and l.gameSessionId = :gameSessionId
               and l.status = com.mtg.commander.model.AccessLeaseStatus.ACTIVE
               and l.expiresAt > :now
               and l.usesConsumed < l.maxUses
            """)
    int spendUse(@Param("id") Long id, @Param("seat") int seat,
                 @Param("gameSessionId") Long gameSessionId, @Param("now") Instant now);
}
