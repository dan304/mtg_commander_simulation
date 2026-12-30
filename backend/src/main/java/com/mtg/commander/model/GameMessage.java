package com.mtg.commander.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "game_messages")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Getter
@Setter
public class GameMessage {
    public enum Participant {
        ADMIN, PLAYER_1, PLAYER_2, PLAYER_3, PLAYER_4;

        public static Participant player(int seat) {
            return switch (seat) {
                case 1 -> PLAYER_1;
                case 2 -> PLAYER_2;
                case 3 -> PLAYER_3;
                case 4 -> PLAYER_4;
                default -> throw new IllegalArgumentException("Invalid player seat.");
            };
        }

        public int seat() {
            return switch (this) {
                case PLAYER_1 -> 1;
                case PLAYER_2 -> 2;
                case PLAYER_3 -> 3;
                case PLAYER_4 -> 4;
                case ADMIN -> throw new IllegalStateException("The administrator is not a player seat.");
            };
        }
    }

    public enum Status {
        PENDING, SENT, ANSWERED
    }

    public enum AiResponseStatus {
        PENDING, COMPLETED, FAILED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "message_text", nullable = false, columnDefinition = "text")
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Participant sender;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Participant recipient;

    @Column(name = "recipient_player_id")
    private Integer recipientPlayerId;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_status", nullable = false, length = 20)
    private Status status;

    @Column(name = "response_required", nullable = false)
    private boolean responseRequired = true;

    @Column(name = "recipient_acknowledged", nullable = false)
    @JsonIgnore
    private boolean recipientAcknowledged;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "rate_counted", nullable = false)
    @JsonIgnore
    private boolean rateCounted = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_response_status", length = 20)
    private AiResponseStatus aiResponseStatus;

    @Column(name = "ai_response_error", length = 1000)
    private String aiResponseError;
}
