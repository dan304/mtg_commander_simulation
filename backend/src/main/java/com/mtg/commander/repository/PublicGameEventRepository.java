package com.mtg.commander.repository;

import com.mtg.commander.model.PublicGameEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PublicGameEventRepository extends JpaRepository<PublicGameEvent, Long> {
    List<PublicGameEvent> findByGameSessionIdOrderByIdDesc(Long gameSessionId, Pageable pageable);
}
