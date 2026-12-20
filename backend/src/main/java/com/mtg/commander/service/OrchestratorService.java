package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.OrchestratorDtos.*;
import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.DecisionHistory;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.DecisionHistoryRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.model.AiAdminQueueItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Core orchestrator service that manages the decision queue and routes decisions
 * between human and AI players.
 */
@Service
public class OrchestratorService {
    private static final Logger LOG = LoggerFactory.getLogger(OrchestratorService.class);
    private static final Set<String> DECISION_TYPES = Set.of(DecisionQueueItem.TYPE_PLAYER_ACTION,
            DecisionQueueItem.TYPE_CARD_TRIGGER, DecisionQueueItem.TYPE_ADMIN_REQUEST,
            DecisionQueueItem.TYPE_STACK_RESOLUTION, DecisionQueueItem.TYPE_PHASE_CHANGE);
    private static final Set<String> RESULTS = Set.of(DecisionHistory.RESULT_APPROVED,
            DecisionHistory.RESULT_REJECTED, DecisionHistory.RESULT_TIMEOUT);
    private static final List<String> ACTIVE_STATUSES = List.of(
            DecisionQueueItem.STATUS_PENDING, DecisionQueueItem.STATUS_WAITING);

    private final ActiveGameService activeGames;
    private final DecisionQueueRepository decisionQueue;
    private final DecisionHistoryRepository decisionHistory;
    private final AiAdminQueueItemRepository messages;
    private final Clock clock;
    private final ObjectMapper objectMapper;

    public OrchestratorService(ActiveGameService activeGames,
                               DecisionQueueRepository decisionQueue,
                               DecisionHistoryRepository decisionHistory,
                               AiAdminQueueItemRepository messages,
                               Clock clock, ObjectMapper objectMapper) {
        this.activeGames = activeGames;
        this.decisionQueue = decisionQueue;
        this.decisionHistory = decisionHistory;
        this.messages = messages;
        this.clock = clock;
        this.objectMapper = objectMapper;
    }

    /**
     * Create a new decision request for a player.
     */
    @Transactional
    public CreateDecisionResponse createDecision(CreateDecisionRequest request) {
        return createDecision(request, null);
    }

    @Transactional
    public CreateDecisionResponse createDecision(CreateDecisionRequest request, String expectedSlotKey) {
        return createDecision(request, expectedSlotKey, 4000);
    }

    @Transactional
    public CreateDecisionResponse createChoiceDecision(CreateChoiceDecisionRequest request, String expectedSlotKey) {
        if (request == null) {
            throw badRequest("A choice request is required.");
        }
        List<ChoiceOption> options = ChoiceDecisions.validate(request.options());
        CreateDecisionResponse response = createDecision(new CreateDecisionRequest(request.playerSeat(),
                DecisionQueueItem.TYPE_ADMIN_REQUEST, request.decisionReason()), expectedSlotKey, 4000);
        DecisionQueueItem item = decisionQueue.findById(response.decisionId()).orElseThrow();
        item.setDecisionType(DecisionQueueItem.TYPE_CHOICE);
        item.setChoiceOptions(ChoiceDecisions.toJson(options));
        decisionQueue.save(item);
        return response;
    }

    @Transactional
    CreateDecisionResponse createSearchDecision(CreateDecisionRequest request) {
        return createDecision(request, null, 30000);
    }

    private CreateDecisionResponse createDecision(CreateDecisionRequest request, String expectedSlotKey, int maxReasonLength) {
        GameSession game = activeGames.getActiveGame();
        if (expectedSlotKey != null && !expectedSlotKey.equals(game.getSlotKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        
        // Validate seat exists and is valid
        if (request == null || request.playerSeat() == null
                || request.playerSeat() < 1 || request.playerSeat() > PlayerSeatService.SEAT_COUNT) {
            throw badRequest("A valid player seat is required.");
        }
        if (request.decisionType() == null || !DECISION_TYPES.contains(request.decisionType())
                || request.decisionReason() == null || request.decisionReason().isBlank()
                || request.decisionReason().length() > maxReasonLength) {
            throw badRequest("A valid decision type and reason of at most " + maxReasonLength + " characters are required.");
        }

        // Create the decision item
        DecisionQueueItem item = new DecisionQueueItem();
        item.setGameSessionId(game.getId());
        item.setPlayerSeat(request.playerSeat());
        item.setDecisionType(request.decisionType());
        item.setDecisionReason(request.decisionReason());
        item.setStatus(DecisionQueueItem.STATUS_PENDING);
        item.setCreatedAt(clock.instant());

        DecisionQueueItem saved = decisionQueue.save(item);
        
        LOG.info("Created decision {} for player {} in game {}: {}", 
                saved.getId(), request.playerSeat(), game.getId(), request.decisionType());

        return new CreateDecisionResponse(
                saved.getId(),
                saved.getStatus(),
                saved.getCreatedAt()
        );
    }

    /**
     * Get all pending decisions for a specific player.
     */
    @Transactional(readOnly = true)
    public List<DecisionView> getPendingDecisions(int playerSeat) {
        GameSession game = activeGames.getActiveGame();
        
        return decisionQueue.findByGameSessionIdAndPlayerSeatAndStatusInOrderByCreatedAtAscIdAsc(
                        game.getId(), playerSeat, ACTIVE_STATUSES)
                .stream()
                .map(this::toDecisionView)
                .collect(Collectors.toList());
    }

    /**
     * Get all pending decisions for the active game.
     */
    @Transactional(readOnly = true)
    public List<DecisionView> getAllPendingDecisions() {
        return getAllPendingDecisions(null);
    }

    @Transactional(readOnly = true)
    public List<DecisionView> getAllPendingDecisions(String expectedSlotKey) {
        GameSession game = activeGames.getActiveGame();
        if (expectedSlotKey != null && !expectedSlotKey.equals(game.getSlotKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        
        return decisionQueue.findByGameSessionIdAndStatusInOrderByCreatedAtAscIdAsc(game.getId(), ACTIVE_STATUSES)
                .stream()
                .map(this::toDecisionView)
                .collect(Collectors.toList());
    }

    /**
     * Resolve a decision (approve/reject/timeout).
     */
    @Transactional
    public void resolveDecision(long decisionId, ResolveDecisionRequest request) {
        resolveDecision(decisionId, request, false);
    }

    @Transactional
    void resolveExecutedAction(long decisionId) {
        resolveDecision(decisionId, new ResolveDecisionRequest("APPROVED", null, null), true);
    }

    @Transactional
    void resolveDirectAction(long decisionId) {
        resolveDecision(decisionId, new ResolveDecisionRequest(DecisionHistory.RESULT_COMPLETED, null,
                "Executed directly without administrator approval."), true);
    }

    private void resolveDecision(long decisionId, ResolveDecisionRequest request, boolean executed) {
        GameSession game = activeGames.getActiveGame();
        if (request == null || request.result() == null
                || (!RESULTS.contains(request.result())
                    && !(executed && DecisionHistory.RESULT_COMPLETED.equals(request.result())))
                || (request.decisionText() != null && request.decisionText().length() > 4000)
                || (request.rejectionReason() != null && request.rejectionReason().length() > 4000)
                || (DecisionHistory.RESULT_REJECTED.equals(request.result())
                    && (request.rejectionReason() == null || request.rejectionReason().isBlank()))) {
            throw badRequest("A valid result and rejection reason, if rejected, are required.");
        }
        
        DecisionQueueItem item = decisionQueue.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Decision not found in the active game."));

        if (!DecisionQueueItem.STATUS_PENDING.equals(item.getStatus())
                && !DecisionQueueItem.STATUS_WAITING.equals(item.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                    "Decision is already resolved.");
        }
        AiAdminQueueItem delivery = null;
        if (item.getMessageQueueItemId() != null) {
            delivery = messages.findById(item.getMessageQueueItemId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                            "The decision message is missing; retry the decision."));
            if (!AiAdminQueueItem.STATUS_COMPLETED.equals(delivery.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The AI response is not complete.");
            }
        }
        if (DecisionHistory.RESULT_APPROVED.equals(request.result()) && !executed
                && (item.getActionPayload() != null
                    || (!item.isStructuredResponse()
                        && (DecisionQueueItem.TYPE_PLAYER_ACTION.equals(item.getDecisionType())
                            || DecisionQueueItem.TYPE_PHASE_CHANGE.equals(item.getDecisionType()))))) {
            throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                    "Action execution is not yet available; the proposal remains pending.");
        }

        // Create history record
        DecisionHistory history = new DecisionHistory();
        history.setGameSessionId(game.getId());
        history.setTurnNumber(game.getTurnNumber());
        history.setPhase(game.getCurrentPhase());
        history.setPlayerSeat(item.getPlayerSeat());
        history.setDecisionType(item.getDecisionType());
        history.setDecisionReason(item.getDecisionReason());
        history.setDecisionText(request.decisionText() == null && delivery != null && delivery.getMove() != null
                ? delivery.getMove().comment() : request.decisionText());
        history.setResult(request.result());
        history.setRejectionReason(request.rejectionReason());
        history.setCreatedAt(item.getCreatedAt());
        history.setResolvedAt(clock.instant());

        decisionHistory.save(history);
        notifyHumanRejection(item, request);

        // Remove from queue (or mark as resolved)
        decisionQueue.delete(item);

        LOG.info("Resolved decision {} for player {} in game {}: {}", 
                decisionId, item.getPlayerSeat(), game.getId(), request.result());
    }

    private void notifyHumanRejection(DecisionQueueItem item, ResolveDecisionRequest request) {
        if (!DecisionHistory.RESULT_REJECTED.equals(request.result()) || item.getActionPayload() == null) {
            return;
        }
        try {
            JsonNode payload = objectMapper.readTree(item.getActionPayload());
            if (payload == null || !"HUMAN_INTERACTION".equals(payload.path("action").asText())) {
                return;
            }
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not read the stored action proposal.", exception);
        }
        String text = "Your interaction was rejected: " + request.rejectionReason().trim()
                + ". Reload the game to see the current state.";
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setGameSessionId(item.getGameSessionId());
        message.setSenderSeat(item.getPlayerSeat());
        message.setKind("MOVE");
        message.setMove(new AiAdminQueueDtos.Move(List.of(), text));
        message.setAdminMessage(text);
        message.setHumanDirectMessage(true);
        message.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
        message.setCreatedAt(clock.instant());
        messages.save(message);
    }

    /**
     * Get the next pending decision for a player.
     */
    @Transactional(readOnly = true)
    public DecisionView getNextPendingDecision(int playerSeat) {
        GameSession game = activeGames.getActiveGame();
        
        return decisionQueue.findFirstByGameSessionIdAndPlayerSeatAndStatusOrderByCreatedAtAscIdAsc(
                        game.getId(), playerSeat, DecisionQueueItem.STATUS_PENDING)
                .map(this::toDecisionView)
                .orElse(null);
    }

    /**
     * Get decision history for a game session.
     */
    @Transactional(readOnly = true)
    public List<DecisionHistoryView> getDecisionHistory(Long gameSessionId) {
        return decisionHistory.findByGameSessionIdOrderByCreatedAtAsc(gameSessionId)
                .stream()
                .map(this::toHistoryView)
                .collect(Collectors.toList());
    }

    /**
     * Get recent decision history for a specific player.
     */
    @Transactional(readOnly = true)
    public List<DecisionHistoryView> getPlayerDecisionHistory(int playerSeat, int limit) {
        GameSession game = activeGames.getActiveGame();
        
        return decisionHistory.findByGameSessionIdAndPlayerSeatOrderByCreatedAtDesc(
                        game.getId(), 
                        playerSeat)
                .stream()
                .limit(limit)
                .map(this::toHistoryView)
                .collect(Collectors.toList());
    }

    // ==================== Helper Methods ====================

    DecisionView toDecisionView(DecisionQueueItem item) {
        return new DecisionView(
                item.getId(),
                item.getGameSessionId(),
                item.getPlayerSeat(),
                item.getDecisionType(),
                item.getDecisionReason(),
                item.getStatus(),
                item.getCreatedAt(),
                item.getExpiresAt(),
                item.getMessageQueueItemId(),
                item.getActionPayload() != null,
                item.isStructuredResponse(),
                ChoiceDecisions.fromJson(item.getChoiceOptions())
        );
    }

    private DecisionHistoryView toHistoryView(DecisionHistory history) {
        return new DecisionHistoryView(
                history.getId(),
                history.getGameSessionId(),
                history.getTurnNumber(),
                history.getPhase(),
                history.getPlayerSeat(),
                history.getDecisionType(),
                history.getDecisionReason(),
                history.getDecisionText(),
                history.getResult(),
                history.getRejectionReason(),
                history.getCreatedAt(),
                history.getResolvedAt()
        );
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}