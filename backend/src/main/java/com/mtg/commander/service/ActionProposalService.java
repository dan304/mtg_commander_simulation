package com.mtg.commander.service;

import com.mtg.commander.dto.OrchestratorDtos.*;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.DecisionQueueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;

/**
 * Service for handling action proposals from AI players.
 * Actions are proposed but require admin approval before execution.
 */
@Service
public class ActionProposalService {
    private static final Logger LOG = LoggerFactory.getLogger(ActionProposalService.class);

    private final ActiveGameService activeGames;
    private final OrchestratorService orchestratorService;
    private final DecisionQueueRepository decisionQueueRepository;
    private final Clock clock;

    public ActionProposalService(ActiveGameService activeGames,
                                 OrchestratorService orchestratorService,
                                 DecisionQueueRepository decisionQueueRepository,
                                 Clock clock) {
        this.activeGames = activeGames;
        this.orchestratorService = orchestratorService;
        this.decisionQueueRepository = decisionQueueRepository;
        this.clock = clock;
    }

    /**
     * Propose casting a spell.
     */
    @Transactional
    public ActionProposalResponse proposeCastSpell(int playerSeat, ProposeCastSpellRequest request) {
        GameSession game = activeGames.getActiveGame();
        
        LOG.info("Player {} proposes casting {}", playerSeat, request.cardName());

        // Create a decision for admin review
        CreateDecisionRequest decisionRequest = new CreateDecisionRequest(
                playerSeat,
                DecisionQueueItem.TYPE_PLAYER_ACTION,
                String.format("Cast %s%s", 
                        request.cardName(),
                        request.targetPermanentId() != null ? 
                                " targeting permanent " + request.targetPermanentId() : "")
        );

        CreateDecisionResponse response = orchestratorService.createDecision(decisionRequest);

        // TODO: Store additional action details (card name, target, etc.) in a separate table
        // or extend the decision queue item with JSONB fields for action-specific data

        return new ActionProposalResponse(
                response.decisionId(),
                "PENDING_ADMIN_REVIEW",
                "Spell cast proposal submitted for admin review",
                response.createdAt()
        );
    }

    /**
     * Propose an attack.
     */
    @Transactional
    public ActionProposalResponse proposeAttack(int playerSeat, ProposeAttackRequest request) {
        GameSession game = activeGames.getActiveGame();
        
        LOG.info("Player {} proposes attacking player {} with {} creatures", 
                playerSeat, request.targetPlayerSeat(), request.attackerCardIds().size());

        // Validate that all attacker cards belong to this player
        // TODO: Implement validation logic

        String reason = String.format("Attack with %d creatures targeting player %d",
                request.attackerCardIds().size(),
                request.targetPlayerSeat());

        CreateDecisionRequest decisionRequest = new CreateDecisionRequest(
                playerSeat,
                DecisionQueueItem.TYPE_PLAYER_ACTION,
                reason
        );

        CreateDecisionResponse response = orchestratorService.createDecision(decisionRequest);

        // TODO: Store attack details (attackers, target) in action-specific table

        return new ActionProposalResponse(
                response.decisionId(),
                "PENDING_ADMIN_REVIEW",
                "Attack proposal submitted for admin review",
                response.createdAt()
        );
    }

    /**
     * Propose advancing to the next phase.
     */
    @Transactional
    public ActionProposalResponse proposePhaseAdvance(int playerSeat, ProposePhaseAdvanceRequest request) {
        GameSession game = activeGames.getActiveGame();
        
        LOG.info("Player {} proposes advancing to phase {}", playerSeat, request.targetPhase());

        String reason = String.format("Advance to phase: %s", request.targetPhase());

        CreateDecisionRequest decisionRequest = new CreateDecisionRequest(
                playerSeat,
                DecisionQueueItem.TYPE_PHASE_CHANGE,
                reason
        );

        CreateDecisionResponse response = orchestratorService.createDecision(decisionRequest);

        return new ActionProposalResponse(
                response.decisionId(),
                "PENDING_ADMIN_REVIEW",
                "Phase advance proposal submitted for admin review",
                response.createdAt()
        );
    }

    /**
     * Propose a choice (e.g., land from Path to Exile).
     */
    @Transactional
    public ActionProposalResponse proposeChoice(int playerSeat, ProposeChoiceRequest request) {
        GameSession game = activeGames.getActiveGame();
        
        LOG.info("Player {} makes choice {} for decision {}", 
                playerSeat, request.selectedOption(), request.choiceId());

        // For choices, we might resolve immediately if it's a simple selection
        // Or create a decision for admin review if it's complex
        
        String reason = String.format("Choice: %s (ID: %d)", 
                request.selectedOption(), 
                request.choiceId());

        CreateDecisionRequest decisionRequest = new CreateDecisionRequest(
                playerSeat,
                DecisionQueueItem.TYPE_CARD_TRIGGER,
                reason
        );

        CreateDecisionResponse response = orchestratorService.createDecision(decisionRequest);

        return new ActionProposalResponse(
                response.decisionId(),
                "PENDING_ADMIN_REVIEW",
                "Choice proposal submitted for admin review",
                response.createdAt()
        );
    }

    /**
     * Approve an action proposal (called by admin).
     */
    @Transactional
    public void approveActionProposal(long decisionId) {
        GameSession game = activeGames.getActiveGame();
        
        DecisionQueueItem item = decisionQueueRepository.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Decision not found"));

        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                "Action execution is not yet available; the proposal remains pending.");
    }

    /**
     * Reject an action proposal (called by admin).
     */
    @Transactional
    public void rejectActionProposal(long decisionId, String rejectionReason) {
        GameSession game = activeGames.getActiveGame();
        
        DecisionQueueItem item = decisionQueueRepository.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Decision not found"));

        LOG.info("Admin rejected action proposal {}: {}", decisionId, rejectionReason);

        // Resolve the decision as rejected
        ResolveDecisionRequest resolveRequest = new ResolveDecisionRequest(
                "REJECTED",
                rejectionReason,
                null
        );

        orchestratorService.resolveDecision(decisionId, resolveRequest);

        // TODO: Notify the player whose action was rejected
        // This could create a follow-up decision or send a message
    }
}