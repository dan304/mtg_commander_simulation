package com.mtg.commander.model;

import com.mtg.commander.dto.AiAdminQueueDtos;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Getter
@Setter
@Table(name = "ai_admin_queue_items")
public class AiAdminQueueItem {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;
    @Column(name = "sender_seat", nullable = false)
    private int senderSeat;
    @Column(nullable = false, length = 20)
    private String kind;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private AiAdminQueueDtos.Move move;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private AiAdminQueueDtos.Decision decision;
    @Column(nullable = false)
    private boolean acknowledged;
    @Column(name = "human_direct_message", nullable = false)
    private boolean humanDirectMessage;
    @Column(name = "human_message_acknowledged", nullable = false)
    private boolean humanMessageAcknowledged;
    @Column(nullable = false, length = 20)
    private String status = STATUS_COMPLETED;
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    @Column(name = "admin_message", columnDefinition = "text")
    private String adminMessage;
    @Column(name = "access_request_id", unique = true)
    private Long accessRequestId;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

}
