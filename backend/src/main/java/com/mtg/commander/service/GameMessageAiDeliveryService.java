package com.mtg.commander.service;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameMessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@Service
public class GameMessageAiDeliveryService {
    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final GameMessageService messages;
    private final GameMessageRepository repository;
    private final ContextAssemblyService context;
    private final GameMessageAiWorker worker;
    private final TransactionTemplate transactions;
    private final String defaultModel;

    public GameMessageAiDeliveryService(ActiveGameService activeGames, PlayerSeatService seats,
                                        GameMessageService messages, GameMessageRepository repository,
                                        ContextAssemblyService context, GameMessageAiWorker worker,
                                        TransactionTemplate transactions,
                                        @Value("${app.ollama.model:qwen3:8b}") String defaultModel) {
        this.activeGames = activeGames;
        this.seats = seats;
        this.messages = messages;
        this.repository = repository;
        this.context = context;
        this.worker = worker;
        this.transactions = transactions;
        this.defaultModel = defaultModel;
    }

    public GameMessage send(String slotKey, int seat, String text, Long parentId) {
        requireNoTransaction();
        Delivery delivery = transactions.execute(status -> {
            GameSession game = activeGame(slotKey);
            PlayerSeatDto target = seat(seat);
            String model = target.human() ? null : model(seat);
            GameMessage message = messages.send(slotKey, GameMessage.Participant.ADMIN,
                    GameMessage.Participant.player(seat), text, parentId);
            String prompt = target.human() ? null
                    : context.assembleMessage(game.getId(), seat, text, message.getId());
            if (model != null) {
                message.setAiResponseStatus(GameMessage.AiResponseStatus.PENDING);
            }
            return new Delivery(message, game.getId(), seat, model, prompt);
        });
        return dispatch(delivery);
    }

    public GameMessage retry(String slotKey, long id) {
        return deliverExisting(slotKey, id, true);
    }

    public GameMessage deliverExisting(String slotKey, long id) {
        return deliverExisting(slotKey, id, false);
    }

    private GameMessage deliverExisting(String slotKey, long id, boolean retry) {
        requireNoTransaction();
        Delivery delivery = transactions.execute(status -> {
            GameSession game = activeGame(slotKey);
            GameMessage message = repository.findForUpdate(id, game.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found."));
            if (message.getSender() != GameMessage.Participant.ADMIN
                    || message.getStatus() != GameMessage.Status.SENT
                    || (retry ? message.getAiResponseStatus() != GameMessage.AiResponseStatus.FAILED
                        : message.getAiResponseStatus() != null)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "This message cannot be retried.");
            }
            int seat = message.getRecipient().seat();
            if (seat(seat).human() && retry) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The player is no longer AI-controlled.");
            }
            if (seat(seat).human()) {
                return new Delivery(message, game.getId(), seat, null, null);
            }
            String model = model(seat);
            String prompt = context.assembleMessage(game.getId(), seat, message.getText(), message.getId());
            message.setAiResponseStatus(GameMessage.AiResponseStatus.PENDING);
            message.setAiResponseError(null);
            return new Delivery(message, game.getId(), seat, model, prompt);
        });
        return dispatch(delivery);
    }

    private GameMessage dispatch(Delivery delivery) {
        if (delivery == null) {
            throw new IllegalStateException("Could not prepare the message delivery.");
        }
        if (delivery.model() != null) {
            try {
                if (delivery.message().isResponseRequired()) {
                    worker.process(delivery.message().getId(), delivery.gameId(), delivery.seat(),
                            delivery.model(), delivery.prompt());
                } else {
                    worker.inform(delivery.message().getId(), delivery.gameId(), delivery.seat(),
                            delivery.model(), delivery.prompt());
                }
            } catch (TaskRejectedException exception) {
                worker.fail(delivery.message().getId(), delivery.gameId(),
                        "The AI message queue is full. Retry the response.");
                delivery.message().setAiResponseStatus(GameMessage.AiResponseStatus.FAILED);
                delivery.message().setAiResponseError("The AI message queue is full. Retry the response.");
            }
        }
        return delivery.message();
    }

    private GameSession activeGame(String slotKey) {
        GameSession game = activeGames.activeGameForUpdate()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no active game."));
        if (!Objects.equals(game.getSlotKey(), slotKey)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        return game;
    }

    private PlayerSeatDto seat(int number) {
        return seats.listSeats().stream().filter(entry -> entry.seat() == number).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "The player seat is unavailable."));
    }

    private String model(int seat) {
        String assigned = seats.getOllamaModel(seat);
        String model = assigned == null || assigned.isBlank() ? defaultModel : assigned;
        if (model == null || model.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No Ollama model is configured.");
        }
        return model;
    }

    private static void requireNoTransaction() {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("Message delivery must start outside a transaction.");
        }
    }

    private record Delivery(GameMessage message, Long gameId, int seat, String model, String prompt) {}
}
