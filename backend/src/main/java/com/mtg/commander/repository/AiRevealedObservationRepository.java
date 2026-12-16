package com.mtg.commander.repository;

import com.mtg.commander.model.AiRevealedObservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AiRevealedObservationRepository extends JpaRepository<AiRevealedObservation, Long> {
    List<AiRevealedObservation> findByGameSessionIdAndRecipientSeatOrderByObservedAtAsc(
            Long gameSessionId, int recipientSeat);

    List<AiRevealedObservation> findByGameSessionIdAndRecipientSeatOrderByObservedAtDescIdDesc(
            Long gameSessionId, int recipientSeat, Pageable pageable);
}
