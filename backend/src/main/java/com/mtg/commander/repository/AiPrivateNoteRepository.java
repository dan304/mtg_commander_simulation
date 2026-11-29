package com.mtg.commander.repository;

import com.mtg.commander.model.AiPrivateNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AiPrivateNoteRepository extends JpaRepository<AiPrivateNote, Long> {
    Optional<AiPrivateNote> findByGameSessionIdAndSeat(Long gameSessionId, int seat);
}
