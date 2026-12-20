package com.mtg.commander.service;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DecisionMessageWorker {
    private static final Logger LOG = LoggerFactory.getLogger(DecisionMessageWorker.class);
    private static final String INTERRUPTED = "AI decision processing was interrupted by a server restart. Retry the decision.";

    private final OllamaClient ollama;
    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final DecisionQueueRepository decisions;
    private final AiAdminQueueItemRepository messages;
    private final TransactionTemplate transactions;
    private final AiConversationService conversations;
    private final AiActionCallService actionCalls;
    private final EntityManager entityManager;

    public DecisionMessageWorker(OllamaClient ollama, ActiveGameService activeGames, PlayerSeatService seats,
                                 DecisionQueueRepository decisions, AiAdminQueueItemRepository messages,
                                 TransactionTemplate transactions, AiConversationService conversations,
                                 AiActionCallService actionCalls, EntityManager entityManager) {
        this.ollama = ollama;
        this.activeGames = activeGames;
        this.seats = seats;
        this.decisions = decisions;
        this.messages = messages;
        this.transactions = transactions;
        this.conversations = conversations;
        this.actionCalls = actionCalls;
        this.entityManager = entityManager;
    }

    @Async("aiMessageExecutor")
    public void process(long decisionId, long messageId, long gameId, long gameVersion,
                        int seat, String model, String prompt) {
        boolean completed = false;
        try {
            String response = ollama.generate(model, prompt);
            completed = Boolean.TRUE.equals(transactions.execute(status -> {
                DecisionQueueItem decision = decisions.findByIdAndGameSessionId(decisionId, gameId).orElse(null);
                if (!isCurrentDelivery(decision, messageId)) {
                    LOG.info("Discarded response for decision {} because its delivery is no longer active", decisionId);
                    return false;
                }
                requireOriginalGame(gameId, gameVersion);
                if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && !entry.human())) {
                    throw new IllegalStateException("The target seat is no longer AI-controlled.");
                }
                AiAdminQueueItem message = messages.findById(messageId)
                        .orElseThrow(() -> new IllegalStateException("The decision message no longer exists."));
                if (!AiAdminQueueItem.STATUS_PENDING.equals(message.getStatus())) {
                    LOG.info("Discarded duplicate response for decision {}", decisionId);
                    return false;
                }
                AiActionCallService.ProcessedResponse processed =
                        DecisionQueueItem.TYPE_CHOICE.equals(decision.getDecisionType())
                                ? actionCalls.process(seat, response,
                                        ChoiceDecisions.fromJson(decision.getChoiceOptions()))
                                : actionCalls.process(seat, response);
                decision.setStructuredResponse(processed.structured());
                message.setMove(new AiAdminQueueDtos.Move(List.of(), processed.text()));
                message.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
                return true;
            }));
        } catch (Exception exception) {
            LOG.error("AI decision {} failed", decisionId, exception);
            String reason = exception instanceof ResponseStatusException
                    ? ((ResponseStatusException) exception).getReason() : exception.getMessage();
            fail(decisionId, messageId, gameId,
                    reason == null || reason.isBlank() ? "AI processing failed. Check the server logs." : reason);
        }
        if (completed) {
            try {
                conversations.triggerSummarizationIfNeeded(gameId, seat);
            } catch (RuntimeException exception) {
                LOG.error("Could not check conversation summary for game {} seat {}", gameId, seat, exception);
            }
        }
    }

    public void fail(long decisionId, long messageId, long gameId, String reason) {
        transactions.executeWithoutResult(status -> {
            DecisionQueueItem decision = decisions.findByIdAndGameSessionId(decisionId, gameId).orElse(null);
            if (!isCurrentDelivery(decision, messageId)) {
                LOG.info("Decision {} no longer has the failed delivery", decisionId);
                return;
            }
            AiAdminQueueItem message = messages.findById(messageId).orElse(null);
            if (message != null && AiAdminQueueItem.STATUS_COMPLETED.equals(message.getStatus())) {
                return;
            }
            if (message != null) {
                message.setStatus(AiAdminQueueItem.STATUS_FAILED);
                message.setErrorMessage(reason.length() > 1000 ? reason.substring(0, 1000) : reason);
            }
            decision.setStatus(DecisionQueueItem.STATUS_PENDING);
            decision.setMessageQueueItemId(null);
        });
    }

    @EventListener(ApplicationReadyEvent.class)
    public void recoverInterruptedDecisions() {
        transactions.executeWithoutResult(status -> {
            for (DecisionQueueItem decision :
                    decisions.findByStatusAndMessageQueueItemIdIsNotNull(DecisionQueueItem.STATUS_WAITING)) {
                AiAdminQueueItem message = messages.findById(decision.getMessageQueueItemId()).orElse(null);
                if (message == null || !AiAdminQueueItem.STATUS_COMPLETED.equals(message.getStatus())) {
                    if (message != null && "DECISION".equals(message.getKind())
                            && AiAdminQueueItem.STATUS_PENDING.equals(message.getStatus())) {
                        continue;
                    }
                    if (message != null && AiAdminQueueItem.STATUS_PENDING.equals(message.getStatus())) {
                        message.setStatus(AiAdminQueueItem.STATUS_FAILED);
                        message.setErrorMessage(INTERRUPTED);
                    }
                    decision.setStatus(DecisionQueueItem.STATUS_PENDING);
                    decision.setMessageQueueItemId(null);
                    LOG.warn("Recovered interrupted decision {}", decision.getId());
                }
            }
        });
    }

    private void requireOriginalGame(long gameId, long gameVersion) {
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || !Long.valueOf(gameId).equals(game.getId())
                || game.getVersion() != gameVersion) {
            throw new IllegalStateException("The active game changed while the AI was responding. Retry the decision.");
        }
    }

    private static boolean isCurrentDelivery(DecisionQueueItem decision, long messageId) {
        return decision != null && DecisionQueueItem.STATUS_WAITING.equals(decision.getStatus())
                && Long.valueOf(messageId).equals(decision.getMessageQueueItemId());
    }
}
