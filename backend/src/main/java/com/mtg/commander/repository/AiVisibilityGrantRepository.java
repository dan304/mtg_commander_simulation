package com.mtg.commander.repository;

import com.mtg.commander.model.AiVisibilityGrant;
import com.mtg.commander.model.AiVisibilityGrantStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiVisibilityGrantRepository extends JpaRepository<AiVisibilityGrant, Long> {
    List<AiVisibilityGrant> findByGameSessionIdOrderByCreatedAtDesc(Long gameSessionId);

    List<AiVisibilityGrant> findByGameSessionIdAndStatus(
            Long gameSessionId, AiVisibilityGrantStatus status);

    List<AiVisibilityGrant> findByGameSessionIdAndViewerSeatAndStatusOrderByCreatedAtAsc(
            Long gameSessionId, int viewerSeat, AiVisibilityGrantStatus status);
}
