package com.mtg.commander.repository;

import com.mtg.commander.model.AiRevealedObservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AiRevealedObservationRepository extends JpaRepository<AiRevealedObservation, Long> {
    List<AiRevealedObservation> findByGameSessionIdAndRecipientSeatOrderByObservedAtAsc(
            Long gameSessionId, int recipientSeat);

    List<AiRevealedObservation> findByGameSessionIdAndRecipientSeatAndOutdatedFalseOrderByObservedAtAsc(
            Long gameSessionId, int recipientSeat);

    List<AiRevealedObservation> findByGameSessionIdAndRecipientSeatAndOutdatedFalseOrderByObservedAtDescIdDesc(
            Long gameSessionId, int recipientSeat, Pageable pageable);

    @Modifying
    @Query("update AiRevealedObservation o set o.outdated = true where o.gameSessionId = :gameId"
            + " and o.outdated = false and o.turnNumber <= :lastOutdatedTurn")
    int markOutdated(@Param("gameId") Long gameId, @Param("lastOutdatedTurn") int lastOutdatedTurn);
}
