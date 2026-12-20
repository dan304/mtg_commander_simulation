package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "pending_scries")
@Getter
@Setter
public class PendingScry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "player_seat", nullable = false)
    private int playerSeat;

    @Column(nullable = false)
    private int amount;

    @Column(name = "preview_ids", nullable = false, columnDefinition = "text")
    private String previewIds;

    @Column(name = "stack_ids", nullable = false, columnDefinition = "text")
    private String stackIds;

    @Column(name = "top_ids", nullable = false, columnDefinition = "text")
    private String topIds = "";

    @Column(name = "bottom_ids", nullable = false, columnDefinition = "text")
    private String bottomIds = "";

    @Column(name = "message_id", nullable = false)
    private Long messageId;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Version
    private long version;
}
