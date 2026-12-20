package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** An AI seat's request for a human decision. It never contains the hidden response. */
@Entity
@Getter
@Setter
@Table(name = "access_requests")
public class AccessRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "requester_seat", nullable = false)
    private int requesterSeat;

    @Column(name = "target_seat", nullable = false)
    private int targetSeat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AccessScope scope;

    @Column(name = "source_card_name", nullable = false, length = 255)
    private String sourceCardName;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(name = "requested_amount", nullable = false)
    private int requestedAmount;

    @Column(name = "card_filter", length = 255)
    private String cardFilter;

    @Column(name = "search_spec", columnDefinition = "text")
    private String searchSpec;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccessRequestStatus status = AccessRequestStatus.PENDING;

    @Column(name = "turn_number", nullable = false)
    private int turnNumber;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "decided_by", length = 100)
    private String decidedBy;

    @Column(name = "decision_reason", length = 500)
    private String decisionReason;

    @Version
    private long version;
}
