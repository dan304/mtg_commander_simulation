package com.mtg.commander.service;

import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.List;

/**
 * Service responsible for routing decisions to the appropriate controller (human or AI)
 * based on seat configuration.
 */
@Service
public class DecisionRoutingService {
    private static final Logger LOG = LoggerFactory.getLogger(DecisionRoutingService.class);

    private final OrchestratorService orchestratorService;
    private final PlayerSeatService playerSeatService;
    private final ActiveGameService activeGames;
    private final DecisionQueueRepository decisionQueueRepository;
    private final AiAdminQueueItemRepository messages;
    private final ContextAssemblyService context;
    private final DecisionMessageWorker worker;
    private final TransactionTemplate transactions;
    private final Clock clock;
    private final String defaultModel;

    public DecisionRoutingService(OrchestratorService orchestratorService,
                                  PlayerSeatService playerSeatService,
                                  ActiveGameService activeGames,
                                  DecisionQueueRepository decisionQueueRepository,
                                  AiAdminQueueItemRepository messages, ContextAssemblyService context,
                                  DecisionMessageWorker worker, TransactionTemplate transactions, Clock clock,
                                  @Value("${app.ollama.model:qwen3:8b}") String defaultModel) {
        this.orchestratorService = orchestratorService;
        this.playerSeatService = playerSeatService;
        this.activeGames = activeGames;
        this.decisionQueueRepository = decisionQueueRepository;
        this.messages = messages;
        this.context = context;
        this.worker = worker;
        this.transactions = transactions;
        this.clock = clock;
        this.defaultModel = defaultModel;
    }

    public void routeDecision(long decisionId) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("Decision routing must start outside a transaction.");
        }
        Delivery delivery = transactions.execute(status -> prepareDelivery(decisionId));
        if (delivery == null) {
            throw new IllegalStateException("Could not prepare decision delivery.");
        }
        try {
            if (delivery.model() == null) {
                return;
            }
            worker.process(delivery.decisionId(), delivery.messageId(), delivery.gameId(),
                    delivery.gameVersion(), delivery.seat(), delivery.model(), delivery.prompt());
        } catch (TaskRejectedException exception) {
            worker.fail(delivery.decisionId(), delivery.messageId(), delivery.gameId(),
                    "The AI message queue is full. Retry the decision.");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The AI message queue is full. Retry the decision.", exception);
        }
    }

    private Delivery prepareDelivery(long decisionId) {
        GameSession game = activeGames.getActiveGame();
        DecisionQueueItem decision = decisionQueueRepository.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Decision not found in the active game."));
        if (!DecisionQueueItem.STATUS_PENDING.equals(decision.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The decision has already been delivered.");
        }
        if (decision.getActionPayload() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Action proposals require administrator review.");
        }
        int seat = decision.getPlayerSeat();
        boolean isHuman = playerSeatService.listSeats().stream()
                .filter(s -> s.seat() == seat)
                .findFirst()
                .map(s -> s.human())
                .orElseThrow(() -> new IllegalStateException("Player seat not found: " + seat));

        LOG.info("Routing decision {} for player {} (human={})", decisionId, seat, isHuman);

        if (isHuman) {
            AiAdminQueueItem message = new AiAdminQueueItem();
            message.setGameSessionId(game.getId());
            message.setSenderSeat(seat);
            message.setKind("DECISION");
            message.setDecision(null);
            message.setMove(null);
            message.setAdminMessage(decision.getDecisionReason());
            message.setStatus(AiAdminQueueItem.STATUS_PENDING);
            message.setCreatedAt(clock.instant());
            message = messages.save(message);
            decision.setMessageQueueItemId(message.getId());
            decision.setStatus(DecisionQueueItem.STATUS_WAITING);
            return new Delivery(decisionId, message.getId(), game.getId(), game.getVersion(), seat, null, null);
        }
        String assigned = playerSeatService.getOllamaModel(seat);
        String model = assigned == null || assigned.isBlank() ? defaultModel : assigned;
        if (model == null || model.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No Ollama model is configured.");
        }
        String prompt = context.assembleContext(orchestratorService.toDecisionView(decision));
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setGameSessionId(game.getId());
        message.setSenderSeat(seat);
        message.setKind("MOVE");
        message.setMove(new AiAdminQueueDtos.Move(List.of(), decision.getDecisionReason()));
        message.setAdminMessage(decision.getDecisionReason());
        message.setStatus(AiAdminQueueItem.STATUS_PENDING);
        message.setCreatedAt(clock.instant());
        message = messages.save(message);
        decision.setMessageQueueItemId(message.getId());
        decision.setStatus(DecisionQueueItem.STATUS_WAITING);
        return new Delivery(decisionId, message.getId(), game.getId(), game.getVersion(), seat, model, prompt);
    }

    private record Delivery(long decisionId, long messageId, long gameId, long gameVersion,
                            int seat, String model, String prompt) {}

    /**
     * Get the next pending decision for a player, considering their controller type.
     * 
     * @param playerSeat The player seat number
     * @return The next pending decision, or null if none exists
     */
    @Transactional(readOnly = true)
    public DecisionView getNextDecisionForPlayer(int playerSeat) {
        return orchestratorService.getNextPendingDecision(playerSeat);
    }

    /**
     * Check if a player has any pending decisions.
     * 
     * @param playerSeat The player seat number
     * @return true if the player has pending decisions
     */
    @Transactional(readOnly = true)
    public boolean hasPendingDecisions(int playerSeat) {
        GameSession game = activeGames.getActiveGame();
        
        long count = decisionQueueRepository.countPendingDecisions(
                game.getId(),
                playerSeat,
                DecisionQueueItem.STATUS_PENDING
        );
        
        return count > 0;
    }
}