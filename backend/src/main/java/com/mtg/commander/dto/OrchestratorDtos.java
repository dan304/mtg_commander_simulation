package com.mtg.commander.dto;

import com.mtg.commander.model.ManaPayment.ManaSource;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * DTOs for the orchestrator decision queue and action proposal APIs.
 */
public final class OrchestratorDtos {

    private OrchestratorDtos() {
    }

    // ==================== Decision Queue DTOs ====================

    /**
     * Request to create a new decision in the queue.
     */
    public record CreateDecisionRequest(
            Integer playerSeat,
            String decisionType,
            String decisionReason
    ) {
    }

    /**
     * Response after creating a decision.
     */
    public record CreateDecisionResponse(
            Long decisionId,
            String status,
            Instant createdAt
    ) {
    }

    /**
     * Decision item view for API responses.
     */
    public record DecisionView(
            Long id,
            Long gameSessionId,
            int playerSeat,
            String decisionType,
            String decisionReason,
            String status,
            Instant createdAt,
            Instant expiresAt,
            Long messageQueueItemId,
            boolean actionProposal,
            boolean structuredResponse,
            List<ChoiceOption> choiceOptions
    ) {
        public DecisionView(Long id, Long gameSessionId, int playerSeat, String decisionType,
                            String decisionReason, String status, Instant createdAt, Instant expiresAt,
                            Long messageQueueItemId, boolean actionProposal, boolean structuredResponse) {
            this(id, gameSessionId, playerSeat, decisionType, decisionReason, status, createdAt, expiresAt,
                    messageQueueItemId, actionProposal, structuredResponse, List.of());
        }

        public DecisionView(Long id, Long gameSessionId, int playerSeat, String decisionType,
                            String decisionReason, String status, Instant createdAt, Instant expiresAt,
                            Long messageQueueItemId) {
            this(id, gameSessionId, playerSeat, decisionType, decisionReason, status, createdAt, expiresAt,
                    messageQueueItemId, false, false, List.of());
        }
    }

    /**
     * One option an admin offers in a CHOICE decision. Kinds: DRAW, SCRY, SURVEIL, TOKENS, TREASURE,
     * COUNTERS, SEARCH. Unused fields are null or empty.
     */
    public record ChoiceOption(
            String kind,
            int amount,
            String name,
            String power,
            String toughness,
            List<String> types,
            List<String> keywords,
            List<String> colours,
            String counterType
    ) {
    }

    public record CreateChoiceDecisionRequest(
            Integer playerSeat,
            String decisionReason,
            List<ChoiceOption> options
    ) {
    }

    /**
     * Request to resolve a decision (approve/reject).
     */
    public record ResolveDecisionRequest(
            String result, // APPROVED, REJECTED, TIMEOUT
            String rejectionReason,
            String decisionText // What the player chose/proposed
    ) {
    }

    public record HumanDecisionResponse(
            String slotKey,
            String choice,
            String reasoning
    ) {
    }

    /**
     * Decision history view for API responses.
     */
    public record DecisionHistoryView(
            Long id,
            Long gameSessionId,
            int turnNumber,
            String phase,
            int playerSeat,
            String decisionType,
            String decisionReason,
            String decisionText,
            String result,
            String rejectionReason,
            Instant createdAt,
            Instant resolvedAt
    ) {
    }

    // ==================== Action Proposal DTOs ====================

    /**
     * Request to propose casting a spell.
     */
    public record ProposeCastSpellRequest(
            String cardName,
            Long targetPermanentId, // Optional target
            String reasoning,
            Long cardInstanceId,
            String sourceZone
    ) {
        public ProposeCastSpellRequest(String cardName, Long targetPermanentId, String reasoning) {
            this(cardName, targetPermanentId, reasoning, null, null);
        }
    }

    /**
     * Request to propose an attack.
     */
    public record ProposeAttackRequest(
            List<Long> attackerCardIds,
            Integer targetPlayerSeat,
            String reasoning
    ) {
    }

    /**
     * Request to advance to the next phase.
     */
    public record ProposePhaseAdvanceRequest(
            String targetPhase,
            String reasoning
    ) {
    }

    /**
     * Request to make a choice (e.g., land from Path to Exile).
     */
    public record ProposeChoiceRequest(
            Long choiceId,
            String selectedOption,
            String reasoning
    ) {
    }

    public record ProposeTokenRequest(BattlefieldFeatureDtos.CreateTokenRequest token, String reasoning) {
    }

    /**
     * Response after proposing an action.
     */
    public record ActionProposalResponse(
            Long decisionId,
            String status, // PENDING_ADMIN_REVIEW, APPROVED, REJECTED
            String message,
            Instant createdAt
    ) {
    }

    // ==================== Context Assembly DTOs ====================

    /**
     * Game overview for AI context.
     */
    public record GameOverview(
            int turnNumber,
            Integer activePlayerSeat,
            String currentPhase,
            Integer stackSize,
            String gameMode,
            int playerCount,
            int startingLife,
            String manaRule,
            int peaceTimeTurns
    ) {
    }

    /**
     * Battlefield summary for AI context (compact view).
     */
    public record BattlefieldCompact(
            int playerSeat,
            int creatureCount,
            int artifactCount,
            int enchantmentCount,
            int planeswalkerCount,
            int battleCount
    ) {
    }

    /**
     * Recent event for AI context.
     */
    public record RecentEvent(
            String description,
            String timestamp,
            int turnNumber,
            String phase,
            String source
    ) {
    }

    public record PrivateObservation(
            String sourceCardName,
            int targetSeat,
            int turnNumber,
            String zone,
            String cardName,
            String cardText,
            String manaCost,
            String typeLine,
            Instant observedAt
    ) {
    }

    public record PlayableCardCandidate(
            Long cardInstanceId,
            String sourceZone,
            String name,
            String text,
            List<String> type,
            String power,
            String toughness,
            String manaCost,
            Map<String, Integer> colouredMana
    ) {
    }

    /**
     * Complete AI context package.
     */
    public record AiContext(
            GameOverview gameOverview,
            List<BattlefieldCompact> battlefieldSummary,
            List<RecentEvent> recentEvents,
            List<AiGameDtos.PublicPlayerState> publicPlayers,
            List<AiGameDtos.PrivateCard> myHand,
            List<AiGameDtos.PrivateCard> myForetold,
            List<DecisionHistoryView> myRecentDecisions,
            List<PrivateObservation> myObservations,
            List<?> playableCards,
            List<ManaSource> myManaBase,
            String longTermSummary,
            String privateNote,
            List<ConversationItem> recentConversation,
            DecisionView currentDecision
    ) {
    }

    /**
     * Conversation item for context.
     */
    public record ConversationItem(
            String sender, // "Admin" or "You"
            String message,
            Instant timestamp
    ) {
    }
}