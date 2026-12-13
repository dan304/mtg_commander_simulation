package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@Table(name = "ai_conversation_summaries")
public class AiConversationSummary {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "game_session_id", nullable = false, unique = true)
    private Long gameSessionId;
    
    @Column(nullable = false)
    private int seat;
    
    @Column(name = "summary_text", nullable = false, columnDefinition = "text")
    private String summaryText;
    
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    @Column(name = "summarized_message_count", nullable = false)
    private int summarizedMessageCount;
}