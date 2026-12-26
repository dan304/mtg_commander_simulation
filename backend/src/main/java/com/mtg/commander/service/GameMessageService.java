package com.mtg.commander.service;

import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameMessageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
public class GameMessageService {
    public record MessageList(String slotKey, List<GameMessage> messages) {}

    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final GameMessageRepository messages;
    private final Clock clock;

    public GameMessageService(ActiveGameService activeGames, PlayerSeatService seats,
                              GameMessageRepository messages, Clock clock) {
        this.activeGames = activeGames;
        this.seats = seats;
        this.messages = messages;
        this.clock = clock;
    }

    @Transactional
    public GameMessage send(String slotKey, GameMessage.Participant sender, GameMessage.Participant recipient,
                            String text, Long parentId) {
        return send(slotKey, sender, recipient, text, parentId, false);
    }

    @Transactional
    public GameMessage replyToAdminPrompt(String slotKey, int seat, String text, Long parentId) {
        if (parentId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An AI reply requires an administrator message.");
        }
        return send(slotKey, GameMessage.Participant.player(seat), GameMessage.Participant.ADMIN, text, parentId, true);
    }

    GameMessage actionPrompt(GameSession game, int seat, String text) {
        if (game.isActiveGame()) {
            return send(game.getSlotKey(), GameMessage.Participant.ADMIN, GameMessage.Participant.player(seat), text, null);
        }
        if (text == null || text.isBlank() || text.length() > 4000
                || game.getPlayers().stream().noneMatch((PlayerGameState player) ->
                    player.getPlayerId() == seat)) {
            throw new IllegalArgumentException("A valid action prompt and game participant are required.");
        }
        return store(game, GameMessage.Participant.ADMIN, GameMessage.Participant.player(seat), text,
                null, false, clock.instant());
    }

    private GameMessage send(String slotKey, GameMessage.Participant sender, GameMessage.Participant recipient,
                             String text, Long parentId, boolean automaticReply) {
        if (sender == null || recipient == null || sender == recipient
                || (sender != GameMessage.Participant.ADMIN && recipient != GameMessage.Participant.ADMIN)
                || text == null || text.isBlank() || text.length() > 4000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid sender, recipient and message are required.");
        }
        GameSession game = activeGames.activeGameForUpdate()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no active game."));
        if (!Objects.equals(game.getSlotKey(), slotKey)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        GameMessage.Participant player = sender == GameMessage.Participant.ADMIN ? recipient : sender;
        int seat = player.seat();
        if (game.getPlayers().stream().noneMatch(entry -> entry.getPlayerId() == seat)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The player is not in the active game.");
        }
        Instant now = clock.instant();
        boolean aiSender = sender != GameMessage.Participant.ADMIN
                && seats.listSeats().stream().anyMatch(entry -> entry.seat() == seat && !entry.human());
        if (aiSender && !automaticReply) {
            Instant latest = messages.findFirstBySenderAndRateCountedTrueOrderBySentAtDescIdDesc(sender)
                    .map(GameMessage::getSentAt).orElse(null);
            if ((latest != null && latest.plusSeconds(15).isAfter(now))
                    || messages.countBySenderAndRateCountedTrueAndSentAtAfter(
                            sender, now.minus(Duration.ofMinutes(2))) >= 6) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "AI text message rate limit reached.");
            }
        }
        GameMessage parent = null;
        if (parentId != null) {
            parent = messages.findForUpdate(parentId, game.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent message not found."));
            if (parent.getSender() != recipient || parent.getRecipient() != sender) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A reply must address the sender of its parent.");
            }
            parent.setStatus(GameMessage.Status.ANSWERED);
            if (parent.getAiResponseStatus() == GameMessage.AiResponseStatus.PENDING) {
                parent.setAiResponseStatus(GameMessage.AiResponseStatus.COMPLETED);
                parent.setAiResponseError(null);
            }
        }
        return store(game, sender, recipient, text, parentId, aiSender && !automaticReply, now);
    }

    GameMessage information(GameSession game, int seat, String text) {
        GameMessage message = actionPrompt(game, seat, text);
        message.setResponseRequired(false);
        return message;
    }

    private GameMessage store(GameSession game, GameMessage.Participant sender, GameMessage.Participant recipient,
            String text, Long parentId, boolean rateCounted, Instant now) {
        GameMessage message = new GameMessage();
        message.setGameSessionId(game.getId());
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setRecipientPlayerId(recipient == GameMessage.Participant.ADMIN ? null : recipient.seat());
        message.setText(text);
        message.setSentAt(now);
        message.setStatus(GameMessage.Status.SENT);
        message.setParentId(parentId);
        message.setRateCounted(rateCounted);
        return messages.save(message);
    }

    @Transactional(readOnly = true)
    public MessageList list(GameMessage.Participant participant) {
        GameSession game = activeGames.getActiveGame();
        List<GameMessage> found = messages.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(message -> participant == GameMessage.Participant.ADMIN
                        || message.getSender() == participant || message.getRecipient() == participant)
                .toList();
        return new MessageList(game.getSlotKey(), found);
    }
}
