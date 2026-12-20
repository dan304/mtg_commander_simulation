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

/** A bounded, expiring permission issued by the human for exactly one requester seat. */
@Entity
@Getter
@Setter
@Table(name = "access_leases")
public class AccessLease {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "requester_seat", nullable = false)
    private int requesterSeat;

    @Column(name = "target_seat", nullable = false)
    private int targetSeat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AccessScope scope;

    @Column(name = "max_amount", nullable = false)
    private int maxAmount;

    @Column(name = "allowed_zones", length = 100)
    private String allowedZones;

    @Column(name = "card_filter", length = 255)
    private String cardFilter;

    @Column(name = "library_preview", columnDefinition = "text")
    private String libraryPreview;

    @Column(name = "search_spec", columnDefinition = "text")
    private String searchSpec;

    @Column(name = "search_eligibility", columnDefinition = "text")
    private String searchEligibility;

    @Column(name = "max_uses", nullable = false)
    private int maxUses = 1;

    @Column(name = "uses_consumed", nullable = false)
    private int usesConsumed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccessLeaseStatus status = AccessLeaseStatus.ACTIVE;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "approved_by", nullable = false, length = 100)
    private String approvedBy;

    @Version
    private long version;
}
