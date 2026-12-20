package com.mtg.commander.webapp;

import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/player/messages")
public class PlayerMessageController {
    private final SeatAccessService access;
    private final PlayerSeatService seats;
    private final ActiveGameService games;
    private final AiAdminQueueItemRepository messages;
    private final EntityManager entityManager;

    public PlayerMessageController(SeatAccessService access, PlayerSeatService seats, ActiveGameService games,
            AiAdminQueueItemRepository messages, EntityManager entityManager) {
        this.access = access;
        this.seats = seats;
        this.games = games;
        this.messages = messages;
        this.entityManager = entityManager;
    }

    public record Message(long id, String slotKey, int seat, String message, Instant createdAt) {}
    public record Acknowledgement(Integer seat, String slotKey) {}

    @GetMapping
    @Transactional(readOnly = true)
    public List<Message> list(@RequestParam int seat) {
        requireSeat(seat);
        GameSession game = games.getActiveGame();
        return messages
                .findByGameSessionIdAndSenderSeatAndHumanDirectMessageTrueAndHumanMessageAcknowledgedFalseAndStatusOrderByIdAsc(
                        game.getId(), seat, AiAdminQueueItem.STATUS_COMPLETED).stream()
                .map(item -> new Message(item.getId(), game.getSlotKey(), seat, item.getAdminMessage(),
                        item.getCreatedAt())).toList();
    }

    @PostMapping("/{id}/ack")
    @Transactional
    public void acknowledge(@PathVariable long id, @RequestBody Acknowledgement body) {
        if (body == null || body.seat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A seat and slot are required.");
        }
        requireSeat(body.seat());
        GameSession game = games.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || !Objects.equals(body.slotKey(), game.getSlotKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        AiAdminQueueItem item = messages.findByIdAndGameSessionId(id, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found."));
        if (!item.isHumanDirectMessage() || item.getSenderSeat() != body.seat()
                || !AiAdminQueueItem.STATUS_COMPLETED.equals(item.getStatus())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found.");
        }
        item.setHumanMessageAcknowledged(true);
    }

    private void requireSeat(int seat) {
        boolean admin = access.authenticatedAsHumanAdmin();
        Integer authenticatedSeat = access.authenticatedPlayerSeat();
        if ((!admin && (authenticatedSeat == null || authenticatedSeat != seat))
                || seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && entry.human()
                    && (admin || entry.pinEnabled()))
                || (admin && !seats.adminControlledSeats().contains(seat))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This human seat is not available.");
        }
    }
}
