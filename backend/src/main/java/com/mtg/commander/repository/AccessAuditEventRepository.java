package com.mtg.commander.repository;

import com.mtg.commander.model.AccessAuditEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface AccessAuditEventRepository extends JpaRepository<AccessAuditEvent, Long> {
    List<AccessAuditEvent> findByGameSessionIdOrderByIdAsc(Long gameSessionId);

    List<AccessAuditEvent> findTop200ByGameSessionIdOrderByIdDesc(Long gameSessionId);

    @Query("""
            select e from AccessAuditEvent e
             where (:gameSessionId is null or e.gameSessionId = :gameSessionId)
               and (:turnNumber is null or e.turnNumber = :turnNumber)
               and (:seat is null or e.actorSeat = :seat or e.targetSeat = :seat)
               and (:fromTime is null or e.createdAt >= :fromTime)
               and (:toTime is null or e.createdAt <= :toTime)
             order by e.createdAt desc, e.id desc
            """)
    List<AccessAuditEvent> findFiltered(@Param("gameSessionId") Long gameSessionId,
                                        @Param("turnNumber") Integer turnNumber,
                                        @Param("seat") Integer seat,
                                        @Param("fromTime") Instant fromTime,
                                        @Param("toTime") Instant toTime,
                                        Pageable pageable);
}
