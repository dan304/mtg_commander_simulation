package com.mtg.commander.service;

import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameMessageRepository;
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
public class GameMessageAiWorker {
    private static final Logger LOG = LoggerFactory.getLogger(GameMessageAiWorker.class);
    private static final String INTERRUPTED = "AI processing was interrupted by a server restart. Retry the response.";
    private final OllamaClient ollama;
    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final GameMessageRepository repository;
    private final GameMessageService messages;
    private final AiActionCallService actions;
    private final AiConversationService conversations;
    private final TransactionTemplate transactions;

    public GameMessageAiWorker(OllamaClient ollama, ActiveGameService activeGames, PlayerSeatService seats,
                               GameMessageRepository repository, GameMessageService messages,
                               AiActionCallService actions, AiConversationService conversations,
                               TransactionTemplate transactions) {
        this.ollama = ollama;
        this.activeGames = activeGames;
        this.seats = seats;
        this.repository = repository;
        this.messages = messages;
        this.actions = actions;
        this.conversations = conversations;
        this.transactions = transactions;
    }

    @Async("aiMessageExecutor")
    public void process(long messageId, long gameId, int seat, String model, String prompt) {
        boolean completed = false;
        try {
            String response = ollama.generate(model, prompt);
            completed = Boolean.TRUE.equals(transactions.execute(status -> {
                GameSession game = activeGames.activeGameForUpdate()
                        .orElseThrow(() -> new IllegalStateException("There is no active game."));
                if (!Long.valueOf(gameId).equals(game.getId())) {
                    throw new IllegalStateException("The active game changed while the AI was responding.");
                }
                GameMessage message = repository.findForUpdate(messageId, gameId).orElse(null);
                if (message == null || message.getAiResponseStatus() != GameMessage.AiResponseStatus.PENDING
                        || message.getStatus() != GameMessage.Status.SENT) {
                    LOG.info("Discarded stale AI response for message {}", messageId);
                    return false;
                }
                if (message.getSender() != GameMessage.Participant.ADMIN
                        || message.getRecipient() != GameMessage.Participant.player(seat)
                        || seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && !entry.human())) {
                    throw new IllegalStateException("The target seat is no longer AI-controlled.");
                }
                AiActionCallService.ProcessedResponse processed = actions.process(seat, response);
                if (message.getStatus() == GameMessage.Status.SENT) {
                    messages.replyToAdminPrompt(game.getSlotKey(), seat, processed.text(), messageId);
                } else {
                    GameMessage reply = repository.findFirstByGameSessionIdAndParentIdAndSenderOrderByIdDesc(
                            gameId, messageId, GameMessage.Participant.player(seat))
                            .orElseThrow(() -> new IllegalStateException("The completed action's reply is missing."));
                    if (processed.text().length() > 4000) {
                        throw new IllegalStateException("The AI action response exceeds 4000 characters.");
                    }
                    reply.setText(processed.text());
                }
                return true;
            }));
        } catch (Exception exception) {
            LOG.error("AI response for message {} failed", messageId, exception);
            String reason = exception instanceof ResponseStatusException
                    ? ((ResponseStatusException) exception).getReason() : exception.getMessage();
            fail(messageId, gameId, reason == null || reason.isBlank()
                    ? "AI processing failed. Check the server logs." : reason);
        }
        if (completed) {
            try {
                conversations.triggerSummarizationIfNeeded(gameId, seat);
            } catch (RuntimeException exception) {
                LOG.error("Could not check the conversation summary for game {} seat {}", gameId, seat, exception);
            }
        }
    }

    @Async("aiMessageExecutor")
    public void inform(long messageId, long gameId, int seat, String model, String prompt) {
        boolean completed = false;
        try {
            ollama.generate(model, prompt);
            completed = Boolean.TRUE.equals(transactions.execute(status -> {
                GameSession game = activeGames.activeGameForUpdate()
                        .orElseThrow(() -> new IllegalStateException("There is no active game."));
                if (!Long.valueOf(gameId).equals(game.getId())) {
                    throw new IllegalStateException("The active game changed while the AI was receiving information.");
                }
                GameMessage message = repository.findForUpdate(messageId, gameId).orElse(null);
                if (message == null || message.getAiResponseStatus() != GameMessage.AiResponseStatus.PENDING
                        || message.getStatus() != GameMessage.Status.SENT || message.isResponseRequired()) {
                    LOG.info("Discarded stale AI information delivery for message {}", messageId);
                    return false;
                }
                if (message.getSender() != GameMessage.Participant.ADMIN
                        || message.getRecipient() != GameMessage.Participant.player(seat)
                        || seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && !entry.human())) {
                    throw new IllegalStateException("The target seat is no longer AI-controlled.");
                }
                message.setAiResponseStatus(GameMessage.AiResponseStatus.COMPLETED);
                return true;
            }));
        } catch (Exception exception) {
            LOG.error("AI information delivery for message {} failed", messageId, exception);
            String reason = exception instanceof ResponseStatusException
                    ? ((ResponseStatusException) exception).getReason() : exception.getMessage();
            fail(messageId, gameId, reason == null || reason.isBlank()
                    ? "AI information delivery failed. Check the server logs." : reason);
        }
        if (completed) {
            try {
                conversations.triggerSummarizationIfNeeded(gameId, seat);
            } catch (RuntimeException exception) {
                LOG.error("Could not check the conversation summary for game {} seat {}", gameId, seat, exception);
            }
        }
    }

    public void fail(long messageId, long gameId, String reason) {
        transactions.executeWithoutResult(status -> {
            GameMessage message = repository.findForUpdate(messageId, gameId).orElse(null);
            if (message != null && message.getStatus() == GameMessage.Status.SENT
                    && (message.getAiResponseStatus() == null
                        || message.getAiResponseStatus() == GameMessage.AiResponseStatus.PENDING)) {
                message.setAiResponseStatus(GameMessage.AiResponseStatus.FAILED);
                message.setAiResponseError(reason.length() > 1000 ? reason.substring(0, 1000) : reason);
            }
        });
    }

    public void closePrompt(long messageId, long gameId) {
        transactions.executeWithoutResult(status -> {
            GameMessage message = repository.findForUpdate(messageId, gameId).orElse(null);
            if (message != null && message.getStatus() == GameMessage.Status.SENT) {
                message.setStatus(GameMessage.Status.ANSWERED);
                if (message.getAiResponseStatus() != null) {
                    message.setAiResponseStatus(GameMessage.AiResponseStatus.COMPLETED);
                    message.setAiResponseError(null);
                }
            }
        });
    }

    @EventListener(ApplicationReadyEvent.class)
    public void recoverInterruptedMessages() {
        transactions.executeWithoutResult(status -> {
            List<GameMessage> pending = repository.findByAiResponseStatus(GameMessage.AiResponseStatus.PENDING);
            for (GameMessage message : pending) {
                message.setAiResponseStatus(GameMessage.AiResponseStatus.FAILED);
                message.setAiResponseError(INTERRUPTED);
            }
            if (!pending.isEmpty()) {
                LOG.warn("Marked {} interrupted game-message responses as failed", pending.size());
            }
        });
    }
}
