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
@Table(name = "decision_history")
public class DecisionHistory {
    public static final String RESULT_APPROVED = "APPROVED";
    public static final String RESULT_REJECTED = "REJECTED";
    public static final String RESULT_TIMEOUT = "TIMEOUT";
    public static final String RESULT_COMPLETED = "COMPLETED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "turn_number", nullable = false)
    private int turnNumber;

    @Column(nullable = false, length = 30)
    private String phase;

    @Column(name = "player_seat", nullable = false)
    private int playerSeat;

    @Column(name = "decision_type", nullable = false, length = 50)
    private String decisionType;

    @Column(name = "decision_reason", nullable = false, columnDefinition = "text")
    private String decisionReason;

    @Column(name = "decision_text", columnDefinition = "text")
    private String decisionText;

    @Column(nullable = false, length = 20)
    private String result;

    @Column(name = "rejection_reason", columnDefinition = "text")
    private String rejectionReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @PrePersist
    private void beforeInsert() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}