package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "ai_revealed_observations")
public class AiRevealedObservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "recipient_seat", nullable = false)
    private int recipientSeat;

    @Column(name = "source_card_name", nullable = false, length = 255)
    private String sourceCardName;

    @Column(name = "target_seat", nullable = false)
    private int targetSeat;

    @Column(name = "turn_number", nullable = false)
    private int turnNumber;

    @Column(nullable = false, length = 20)
    private String zone;

    @Column(name = "card_instance_id")
    private Long cardInstanceId;

    @Column(name = "card_name", nullable = false, length = 255)
    private String cardName;

    @Column(name = "card_text", columnDefinition = "TEXT")
    private String cardText;

    @Column(name = "mana_cost", length = 100)
    private String manaCost;

    @Column(name = "type_line", length = 255)
    private String typeLine;

    @Column(name = "observed_at", nullable = false)
    private Instant observedAt;

    @Column(nullable = false)
    private boolean outdated;

    public AiRevealedObservation() {
    }

    public boolean isOutdated() {
        return outdated;
    }
    public void setOutdated(boolean outdated) {
        this.outdated = outdated;
    }

    public Long getId() {
        return id;
    }
    public Long getGameSessionId() {
        return gameSessionId;
    }
    public void setGameSessionId(Long gameSessionId) {
        this.gameSessionId = gameSessionId;
    }
    public int getRecipientSeat() {
        return recipientSeat;
    }
    public void setRecipientSeat(int recipientSeat) {
        this.recipientSeat = recipientSeat;
    }
    public String getSourceCardName() {
        return sourceCardName;
    }
    public void setSourceCardName(String sourceCardName) {
        this.sourceCardName = sourceCardName;
    }
    public int getTargetSeat() {
        return targetSeat;
    }
    public void setTargetSeat(int targetSeat) {
        this.targetSeat = targetSeat;
    }
    public int getTurnNumber() {
        return turnNumber;
    }
    public void setTurnNumber(int turnNumber) {
        this.turnNumber = turnNumber;
    }
    public String getZone() {
        return zone;
    }
    public void setZone(String zone) {
        this.zone = zone;
    }
    public Long getCardInstanceId() {
        return cardInstanceId;
    }
    public void setCardInstanceId(Long cardInstanceId) {
        this.cardInstanceId = cardInstanceId;
    }
    public String getCardName() {
        return cardName;
    }
    public void setCardName(String cardName) {
        this.cardName = cardName;
    }
    public String getCardText() {
        return cardText;
    }
    public void setCardText(String cardText) {
        this.cardText = cardText;
    }
    public String getManaCost() {
        return manaCost;
    }
    public void setManaCost(String manaCost) {
        this.manaCost = manaCost;
    }
    public String getTypeLine() {
        return typeLine;
    }
    public void setTypeLine(String typeLine) {
        this.typeLine = typeLine;
    }
    public Instant getObservedAt() {
        return observedAt;
    }
    public void setObservedAt(Instant observedAt) {
        this.observedAt = observedAt;
    }
}
