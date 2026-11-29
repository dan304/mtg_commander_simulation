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

/** Metadata-only history entry; it must never hold returned hidden card contents. */
@Entity
@Getter
@Setter
@Table(name = "access_audit_events")
public class AccessAuditEvent {
    public static final String ACTOR_HUMAN = "HUMAN";
    public static final String ACTOR_AI = "AI";
    public static final String ACTOR_SYSTEM = "SYSTEM";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "turn_number", nullable = false)
    private int turnNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private AccessAuditEventType eventType;

    @Column(name = "request_id")
    private Long requestId;

    @Column(name = "lease_id")
    private Long leaseId;

    @Column(name = "actor_type", nullable = false, length = 10)
    private String actorType;

    @Column(name = "actor_seat")
    private Integer actorSeat;

    @Column(name = "target_seat")
    private Integer targetSeat;

    @Column(name = "scope", length = 30)
    private String scope;

    @Column(length = 500)
    private String detail;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
