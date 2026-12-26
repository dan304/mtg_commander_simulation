package com.mtg.commander.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.persistence.JoinColumn;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "game_sessions", uniqueConstraints = {
        @UniqueConstraint(name = "uq_game_session_slot", columnNames = "slot_key")
})
public class GameSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slot_key", nullable = false, length = 30)
    private String slotKey;

    @Column(name = "turn_number", nullable = false)
    private int turnNumber = 1;

    @Column(name = "current_phase", nullable = false, length = 30)
    private String currentPhase = "UPKEEP";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_player_state_id")
    private PlayerGameState currentPlayer;

    @OneToMany(mappedBy = "gameSession", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("seat ASC")
    private List<PlayerGameState> players = new ArrayList<>();

    @Version
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "session_title")
    private String sessionTitle;

    @Column(name = "default_template", nullable = false)
    private boolean defaultTemplate;

    @Column(name = "active_game", nullable = false)
    private boolean activeGame;

    @Column(name = "interaction_revision", nullable = false)
    private long interactionRevision;

    @Column(name = "inactive_since")
    private Instant inactiveSince;

    @Column(name = "mulligan_closed", nullable = false)
    private boolean mulliganClosed;

    @Column(name = "planned_play_json", columnDefinition = "text")
    private String plannedPlayJson;

    @Column(name = "planned_play_status", length = 20)
    private String plannedPlayStatus;

    @Column(name = "game_mode", nullable = false, length = 20)
    private String gameMode = "COMMANDER";

    @Column(name = "player_count", nullable = false)
    private int playerCount = 4;

    @Column(name = "starting_life", nullable = false)
    private int startingLife = 40;

    @Column(name = "mana_rule", nullable = false, length = 20)
    private String manaRule = "MTG";

    @Column(name = "peace_time_turns", nullable = false)
    private int peaceTimeTurns;

    @PrePersist
    private void beforeInsert() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    private void beforeUpdate() {
        updatedAt = Instant.now();
    }

    public PlayerGameState getPlayerById(int id) {
        return players.stream().filter(p -> p.getPlayerId() == id).findFirst().orElse(null);
    }
}
