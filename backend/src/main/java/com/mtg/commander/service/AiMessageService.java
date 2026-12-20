package com.mtg.commander.service;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.List;

@Service
public class AiMessageService {
    private static final int MAX_MESSAGE_LENGTH = 4000;

    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final AiMessageWorker worker;
    private final AiAdminQueueItemRepository items;
    private final TransactionTemplate transactions;
    private final Clock clock;
    private final String defaultModel;
    private final AiConversationService conversationService;
    private final ContextAssemblyService contextAssembly;

    public AiMessageService(ActiveGameService activeGames, PlayerSeatService seats, AiMessageWorker worker,
                            AiAdminQueueItemRepository items, TransactionTemplate transactions, Clock clock,
                            @Value("${app.ollama.model:qwen3:8b}") String defaultModel,
                            AiConversationService conversationService, ContextAssemblyService contextAssembly) {
        this.activeGames = activeGames;
        this.seats = seats;
        this.worker = worker;
        this.items = items;
        this.transactions = transactions;
        this.clock = clock;
        this.defaultModel = defaultModel;
        this.conversationService = conversationService;
        this.contextAssembly = contextAssembly;
    }

    public AiAdminQueueItem sendMessage(int targetSeat, String message) {
        if (targetSeat < 1 || targetSeat > PlayerSeatService.SEAT_COUNT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid target seat.");
        }
        if (message == null || message.isBlank() || message.length() > MAX_MESSAGE_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Message must be nonblank and at most " + MAX_MESSAGE_LENGTH + " characters.");
        }
        GameSession game = activeGames.getActiveGame();
        
        // Check if target is human - if so, skip Ollama and just queue the message
        boolean isHumanTarget = seats.listSeats().stream()
                .filter(seat -> seat.seat() == targetSeat)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Target seat is unavailable."))
                .human();
        
        String model = null;
        if (!isHumanTarget) {
            String assignedModel = seats.getOllamaModel(targetSeat);
            model = assignedModel == null || assignedModel.isBlank() ? defaultModel : assignedModel;
            if (model == null || model.isBlank()) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No Ollama model is configured.");
            }
        }

        AiAdminQueueItem pending = transactions.execute(status -> {
            AiAdminQueueItem item = new AiAdminQueueItem();
            item.setGameSessionId(game.getId());
            item.setSenderSeat(targetSeat);
            item.setKind("MOVE");
            item.setMove(new AiAdminQueueDtos.Move(List.of(), message));
            item.setAdminMessage(message);
            item.setHumanDirectMessage(isHumanTarget);
            // For human targets, mark as COMPLETED immediately (no AI processing needed)
            item.setStatus(isHumanTarget ? AiAdminQueueItem.STATUS_COMPLETED : AiAdminQueueItem.STATUS_PENDING);
            item.setCreatedAt(clock.instant());
            return items.save(item);
        });
        if (pending == null) {
            throw new IllegalStateException("Could not create the pending AI message.");
        }
        
        // Only process with Ollama worker if target is AI-controlled
        if (!isHumanTarget) {
            try {
                // Assemble prompt with conversation memory and trigger summarization if needed
                String fullPrompt = contextAssembly.assembleMessage(game.getId(), targetSeat, message);
                conversationService.triggerSummarizationIfNeeded(game.getId(), targetSeat);
                
                worker.process(pending.getId(), game.getId(), targetSeat, model, fullPrompt);
            } catch (TaskRejectedException exception) {
                worker.fail(pending.getId(), "The AI message queue is full. Please try again later.");
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "The AI message queue is full. Please try again later.", exception);
            } catch (RuntimeException exception) {
                worker.fail(pending.getId(), "Could not prepare the AI message. Check the server logs and retry.");
                throw exception;
            }
        }
        return pending;
    }
}
