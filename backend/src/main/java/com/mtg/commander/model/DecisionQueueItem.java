package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@Table(name = "decision_queue")
public class DecisionQueueItem {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_WAITING = "WAITING";
    public static final String STATUS_RESOLVED = "RESOLVED";

    public static final String TYPE_PLAYER_ACTION = "PLAYER_ACTION";
    public static final String TYPE_CARD_TRIGGER = "CARD_TRIGGER";
    public static final String TYPE_ADMIN_REQUEST = "ADMIN_REQUEST";
    public static final String TYPE_STACK_RESOLUTION = "STACK_RESOLUTION";
    public static final String TYPE_PHASE_CHANGE = "PHASE_CHANGE";
    public static final String TYPE_CHOICE = "CHOICE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "player_seat", nullable = false)
    private int playerSeat;

    @Column(name = "decision_type", nullable = false, length = 50)
    private String decisionType;

    @Column(name = "decision_reason", nullable = false, columnDefinition = "text")
    private String decisionReason;

    @Column(nullable = false, length = 20)
    private String status = STATUS_PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "message_queue_item_id")
    private Long messageQueueItemId;

    @Column(name = "action_payload", columnDefinition = "text")
    private String actionPayload;

    @Column(name = "structured_response", nullable = false)
    private boolean structuredResponse;

    @Column(name = "choice_options", columnDefinition = "text")
    private String choiceOptions;

    @PrePersist
    private void beforeInsert() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}