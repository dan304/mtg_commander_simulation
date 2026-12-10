package com.mtg.commander.model;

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
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "ai_admin_queue_replies")
public class AiAdminQueueReply {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "queue_item_id", nullable = false)
    private Long queueItemId;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "recipient_seats", nullable = false, columnDefinition = "jsonb")
    private List<Integer> recipientSeats;
    @Column(nullable = false, columnDefinition = "text")
    private String message;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
