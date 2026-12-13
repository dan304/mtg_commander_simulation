package com.mtg.commander.dto;

import java.time.Instant;
import java.util.List;

public final class AiAdminQueueDtos {
    private AiAdminQueueDtos() {}

    public record CardAction(String cardName, List<String> targets) {}
    public record Move(List<CardAction> cards, String comment) {}
    public record Decision(String choice, String reasoning) {}
    public record Submission(String slotKey, String kind, Move move, Decision decision) {}
    public record Receipt(Long id) {}
    public record ReplyBody(List<Integer> recipientSeats, String message) {}
    public record Reply(Long id, List<Integer> recipientSeats, String message, Instant createdAt) {}
    public record AccessRequestView(Long id, int targetSeat, String scope, String sourceCardName,
                                    String reason, int requestedAmount, String cardFilter, String status,
                                    int turnNumber, Instant expiresAt, String decisionReason) {}
    public record Item(Long id, int senderSeat, String kind, Move move, Decision decision,
                       boolean acknowledged, String status, String errorMessage, Instant createdAt, List<Reply> replies,
                       int turnNumber, String adminMessage, AccessRequestView accessRequest) {}
    public record Queue(String slotKey, int currentTurn, List<Item> items) {}
}
