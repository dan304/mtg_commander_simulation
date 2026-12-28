package com.mtg.commander.service;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameActionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public abstract class GameActionService {
    protected final ActiveGameService activeGames;
    protected final GameActionRepository actions;
    protected final GameMessageService messages;
    protected final EntityManager entityManager;
    protected final Clock clock;

    protected GameActionService(ActiveGameService activeGames, GameActionRepository actions,
            GameMessageService messages, EntityManager entityManager, Clock clock) {
        this.activeGames = activeGames;
        this.actions = actions;
        this.messages = messages;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    protected final GameSession activeGameForUpdate(String noGameMessage) {
        return activeGames.activeGameForUpdate()
                .orElseThrow(() -> conflictException(noGameMessage));
    }

    protected final GameSession lockActiveGame(String slotKey) {
        GameSession game = activeGames.activeGameForUpdate()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no active game."));
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || !Objects.equals(game.getSlotKey(), slotKey)) {
            throw conflictException("The active game has changed.");
        }
        return game;
    }

    protected final GameSession activeGame(String slotKey) {
        GameSession game = activeGames.getActiveGame();
        if (!game.isActiveGame() || !Objects.equals(game.getSlotKey(), slotKey)) {
            throw conflictException("The active game has changed.");
        }
        return game;
    }

    protected final PlayerGameState requirePlayer(GameSession game, int seat, String message) {
        PlayerGameState player = game.getPlayerById(seat);
        if (player == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return player;
    }

    protected final void requireNoPendingLibraryAction(GameSession game, int seat, String message) {
        if (actions.hasPendingLibraryAction(game.getId(), seat)) {
            throw conflictException(message);
        }
    }

    protected static List<Long> cardIds(List<GameCardInstance> cards) {
        return cards.stream().map(GameCardInstance::getId).toList();
    }

    protected static String encodeIds(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
    }

    protected static List<Long> decodeIds(String ids) {
        return ids == null || ids.isEmpty() ? List.of()
                : java.util.Arrays.stream(ids.split(",")).map(Long::valueOf).toList();
    }

    protected final GameAction createAction(GameSession game, PlayerGameState player, GameAction.Type type,
            GameAction.State state, int amount, Consumer<GameAction> actionSpecificSetup) {
        GameAction action = new GameAction();
        action.setGameSessionId(game.getId());
        action.setPlayerSeat(player.getPlayerId());
        action.setType(type);
        action.setState(state);
        action.setAmount(amount);
        action.setCreatedAt(clock.instant());
        Objects.requireNonNull(actionSpecificSetup, "Action-specific setup is required.").accept(action);
        return actions.saveAndFlush(action);
    }

    protected final GameMessage sendActionMessage(GameSession game, int seat, String text) {
        return sendActionMessage(game.getSlotKey(), seat, text, null);
    }

    protected final GameMessage sendActionMessage(String slotKey, int seat, String text, Long parentId) {
        return messages.send(slotKey, GameMessage.Participant.ADMIN,
                GameMessage.Participant.player(seat), text, parentId);
    }

    protected final GameMessage replyToActionMessage(String slotKey, int seat, String text, Long parentId) {
        return messages.replyToAdminPrompt(slotKey, seat, text, parentId);
    }

    private static ResponseStatusException conflictException(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
