package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Persistent, human-issued library visibility while its source permanent remains on the viewer's battlefield. */
@Entity
@Getter
@Setter
@Table(name = "ai_visibility_grants")
public class AiVisibilityGrant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "viewer_seat", nullable = false)
    private int viewerSeat;

    @Column(name = "target_seat", nullable = false)
    private int targetSeat;

    @Column(name = "source_permanent_instance_id", nullable = false)
    private Long sourcePermanentInstanceId;

    @Column(name = "max_top_cards", nullable = false)
    private int maxTopCards;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AiVisibilityGrantStatus status = AiVisibilityGrantStatus.ACTIVE;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;
}
