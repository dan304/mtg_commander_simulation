package com.mtg.commander.service;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameMessageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Administrator messages a human player has not dismissed yet. */
@Service
public class PlayerNoticeService {
    public record Notice(long id, String slotKey, int seat, String message, Instant createdAt) {}

    private final ActiveGameService activeGames;
    private final GameMessageRepository messages;
    private final GameActionRepository actions;

    public PlayerNoticeService(ActiveGameService activeGames, GameMessageRepository messages,
                               GameActionRepository actions) {
        this.activeGames = activeGames;
        this.messages = messages;
        this.actions = actions;
    }

    @Transactional(readOnly = true)
    public List<Notice> unacknowledged(int seat) {
        GameSession game = activeGames.getActiveGame();
        Set<Long> shownByAction = shownByAction(game);
        GameMessage.Participant player = GameMessage.Participant.player(seat);
        return messages.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(message -> isUnread(message, player) && !shownByAction.contains(message.getId()))
                .map(message -> new Notice(message.getId(), game.getSlotKey(), seat, message.getText(),
                        message.getSentAt()))
                .toList();
    }

    @Transactional
    public void acknowledge(String slotKey, int seat, long id) {
        GameSession game = activeGames.activeGameForUpdate()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no active game."));
        if (!Objects.equals(game.getSlotKey(), slotKey)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        GameMessage message = messages.findForUpdate(id, game.getId())
                .filter(found -> found.getRecipient() == GameMessage.Participant.player(seat))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found."));
        message.setRecipientAcknowledged(true);
    }

    private static boolean isUnread(GameMessage message, GameMessage.Participant player) {
        return message.getSender() == GameMessage.Participant.ADMIN && message.getRecipient() == player
                && !message.isRecipientAcknowledged() && message.getStatus() != GameMessage.Status.ANSWERED;
    }

    // Action prompts and pending results already have their own notification.
    private Set<Long> shownByAction(GameSession game) {
        Set<Long> ids = new HashSet<>();
        for (GameAction action : actions.findByGameSessionIdOrderByIdAsc(game.getId())) {
            ids.add(action.getGameMessageId());
            boolean resultHasOwnView = switch (action.getType()) {
                case DRAW, GAIN_LIFE, PAY_LIFE, COUNTERS -> true;
                default -> false;
            };
            if (action.getState() != GameAction.State.DISMISSED
                    && (action.getState() != GameAction.State.COMPLETED || resultHasOwnView)) {
                ids.add(action.getResponseMessageId());
            }
        }
        return ids;
    }
}
