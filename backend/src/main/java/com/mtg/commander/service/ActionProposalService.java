package com.mtg.commander.service;

import com.mtg.commander.dto.OrchestratorDtos.*;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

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
    private final AiAdminQueueItemRepository queueItems;
    private final ObjectMapper objectMapper;

    public ActionProposalService(ActiveGameService activeGames,
                                 OrchestratorService orchestratorService,
                                 DecisionQueueRepository decisionQueueRepository,
                                 AiAdminQueueItemRepository queueItems,
                                 Clock clock,
                                 ObjectMapper objectMapper) {
        this.activeGames = activeGames;
        this.orchestratorService = orchestratorService;
        this.decisionQueueRepository = decisionQueueRepository;
        this.queueItems = queueItems;
        this.clock = clock;
        this.objectMapper = objectMapper;
    }

    /**
     * Propose casting a spell.
     */
    @Transactional
    public ActionProposalResponse proposeCastSpell(int playerSeat, ProposeCastSpellRequest request) {
        if (request == null || request.cardName() == null || request.cardName().isBlank()
                || request.cardName().length() > 255
                || (request.reasoning() != null && request.reasoning().length() > 4000)) {
            throw badRequest("A card name of at most 255 characters is required.");
        }
        GameSession game = activeGames.getActiveGame();
        PlayerGameState owner = requirePlayer(game, playerSeat);
        boolean inHand = owner.getHand().stream().anyMatch(card ->
                card.getName() != null && card.getName().equalsIgnoreCase(request.cardName().trim()));
        if (!inHand) {
            throw badRequest("The proposed card is not in the proposing player's hand.");
        }
        if (request.targetPermanentId() != null) {
            boolean battlefieldTarget = game.getPlayers().stream()
                    .flatMap(player -> player.getBattlefield().stream())
                    .anyMatch(card -> Long.valueOf(card.getId()).equals(request.targetPermanentId()));
            if (!battlefieldTarget) {
                throw badRequest("The proposed target is not on any battlefield.");
            }
        }
        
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
        setActionPayload(response.decisionId(), Map.of(
                "action", "CAST_SPELL",
                "cardName", request.cardName().trim(),
                "targetPermanentId", request.targetPermanentId() == null
                        ? "" : request.targetPermanentId().toString(),
                "reasoning", request.reasoning() == null ? "" : request.reasoning().trim()));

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
        if (request == null || request.attackerCardIds() == null || request.attackerCardIds().isEmpty()
                || request.attackerCardIds().size() > 99
                || request.attackerCardIds().stream().anyMatch(id -> id == null)
                || request.attackerCardIds().stream().distinct().count() != request.attackerCardIds().size()
                || request.targetPlayerSeat() == null
                || request.targetPlayerSeat() < 1 || request.targetPlayerSeat() > PlayerSeatService.SEAT_COUNT
                || request.targetPlayerSeat() == playerSeat
                || (request.reasoning() != null && request.reasoning().length() > 4000)) {
            throw badRequest("A valid unique attacker list and opposing target seat are required.");
        }
        GameSession game = activeGames.getActiveGame();
        PlayerGameState owner = requirePlayer(game, playerSeat);
        Set<Long> ownedBattlefieldIds = owner.getBattlefield().stream()
                .filter(card -> card.getId() != null)
                .map(GameCardInstance::getId)
                .collect(java.util.stream.Collectors.toSet());
        if (!ownedBattlefieldIds.containsAll(request.attackerCardIds())) {
            throw badRequest("Every attacker must be a creature owned by the proposing player.");
        }
        boolean allCreatures = owner.getBattlefield().stream()
                .filter(card -> request.attackerCardIds().contains(card.getId()))
                .allMatch(card -> card.getTypeLine() != null
                        && card.getTypeLine().toLowerCase(Locale.ROOT).contains("creature"));
        if (!allCreatures) {
            throw badRequest("Every attacker must be a creature.");
        }
        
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
        setActionPayload(response.decisionId(), Map.of(
                "action", "ATTACK",
                "attackerCardIds", request.attackerCardIds().toString(),
                "targetPlayerSeat", request.targetPlayerSeat().toString(),
                "reasoning", request.reasoning() == null ? "" : request.reasoning().trim()));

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
        if (request == null || request.targetPhase() == null
                || !Set.of("BEGINNING", "UPKEEP", "DRAW", "MAIN_PHASE_1", "BEGINNING_COMBAT",
                        "DECLARE_ATTACKERS", "DECLARE_BLOCKERS", "COMBAT_DAMAGE", "END_COMBAT",
                        "MAIN_PHASE_2", "END_STEP", "CLEANUP").contains(request.targetPhase().toUpperCase(Locale.ROOT))
                || (request.reasoning() != null && request.reasoning().length() > 4000)) {
            throw badRequest("A supported target phase is required.");
        }
        GameSession game = activeGames.getActiveGame();
        
        LOG.info("Player {} proposes advancing to phase {}", playerSeat, request.targetPhase());

        String reason = String.format("Advance to phase: %s", request.targetPhase());

        CreateDecisionRequest decisionRequest = new CreateDecisionRequest(
                playerSeat,
                DecisionQueueItem.TYPE_PHASE_CHANGE,
                reason
        );

        CreateDecisionResponse response = orchestratorService.createDecision(decisionRequest);
        setActionPayload(response.decisionId(), Map.of(
                "action", "PHASE_ADVANCE",
                "targetPhase", request.targetPhase().toUpperCase(Locale.ROOT),
                "reasoning", request.reasoning() == null ? "" : request.reasoning().trim()));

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
        if (request == null || request.choiceId() == null
                || request.selectedOption() == null || request.selectedOption().isBlank()
                || request.selectedOption().length() > 255
                || (request.reasoning() != null && request.reasoning().length() > 4000)) {
            throw badRequest("A choice ID and selected option are required.");
        }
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
        setActionPayload(response.decisionId(), Map.of(
                "action", "CHOICE",
                "choiceId", request.choiceId().toString(),
                "selectedOption", request.selectedOption().trim(),
                "reasoning", request.reasoning() == null ? "" : request.reasoning().trim()));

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
        if (rejectionReason == null || rejectionReason.isBlank() || rejectionReason.length() > 4000) {
            throw badRequest("A rejection reason of at most 4000 characters is required.");
        }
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
        AiAdminQueueItem feedback = new AiAdminQueueItem();
        feedback.setGameSessionId(game.getId());
        feedback.setSenderSeat(item.getPlayerSeat());
        feedback.setKind("MOVE");
        feedback.setMove(new AiAdminQueueDtos.Move(List.of(),
                "Action rejected by administrator: " + rejectionReason.trim()));
        feedback.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
        feedback.setCreatedAt(clock.instant());
        queueItems.save(feedback);
    }

    private void setActionPayload(long decisionId, Map<String, String> payload) {
        GameSession game = activeGames.getActiveGame();
        DecisionQueueItem item = decisionQueueRepository.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Decision not found"));
        try {
            item.setActionPayload(objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize action proposal.", exception);
        }
    }

    private static PlayerGameState requirePlayer(GameSession game, int playerSeat) {
        return game.getPlayers().stream()
                .filter(player -> player.getPlayerId() == playerSeat)
                .findFirst()
                .orElseThrow(() -> badRequest("The proposing player seat does not exist."));
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}