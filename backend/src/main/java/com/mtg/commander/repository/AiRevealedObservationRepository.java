package com.mtg.commander.repository;

import com.mtg.commander.model.AiRevealedObservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiRevealedObservationRepository extends JpaRepository<AiRevealedObservation, Long> {
    List<AiRevealedObservation> findByGameSessionIdAndRecipientSeatOrderByObservedAtAsc(
            Long gameSessionId, int recipientSeat);
}
