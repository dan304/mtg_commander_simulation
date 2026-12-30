package com.mtg.commander.webapp;

import com.mtg.commander.model.GameMessage;
import com.mtg.commander.service.GameMessageService;
import com.mtg.commander.service.GameMessageAiDeliveryService;
import com.mtg.commander.service.PlayerNoticeService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class GameMessageController {
    private final GameMessageService messages;
    private final PlayerSeatService seats;
    private final SeatAccessService access;
    private final GameMessageAiDeliveryService delivery;
    private final PlayerNoticeService notices;

    public GameMessageController(GameMessageService messages, PlayerSeatService seats, SeatAccessService access,
                                 GameMessageAiDeliveryService delivery, PlayerNoticeService notices) {
        this.messages = messages;
        this.seats = seats;
        this.access = access;
        this.delivery = delivery;
        this.notices = notices;
    }

    public record SendText(String slotKey, Integer seat, String text, Long parentId) {}
    public record Acknowledgement(String slotKey, Integer seat) {}

    @GetMapping("/admin/messages")
    public GameMessageService.MessageList adminMessages() {
        return messages.list(GameMessage.Participant.ADMIN);
    }

    @PostMapping("/admin/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public GameMessage sendAdminMessage(@RequestBody SendText request) {
        return delivery.send(request.slotKey(), player(request.seat()).seat(), request.text(), request.parentId());
    }

    @PostMapping("/admin/messages/{id}/retry")
    public GameMessage retryAdminMessage(@PathVariable long id, @RequestBody SendText request) {
        return delivery.retry(request.slotKey(), id);
    }

    @GetMapping("/player/messages/conversation")
    public GameMessageService.MessageList playerMessages(@RequestParam int seat) {
        requireHumanSeat(seat);
        return messages.list(player(seat));
    }

    @PostMapping("/player/messages/conversation")
    @ResponseStatus(HttpStatus.CREATED)
    public GameMessage sendPlayerMessage(@RequestBody SendText request) {
        int seat = requireHumanSeat(request.seat());
        return messages.send(request.slotKey(), player(seat), GameMessage.Participant.ADMIN,
                request.text(), request.parentId());
    }

    @GetMapping("/player/messages/notices")
    public java.util.List<PlayerNoticeService.Notice> playerNotices(@RequestParam int seat) {
        return notices.unacknowledged(requireHumanSeat(seat));
    }

    @PostMapping("/player/messages/notices/{id}/ack")
    public void acknowledgeNotice(@PathVariable long id, @RequestBody Acknowledgement request) {
        notices.acknowledge(request.slotKey(), requireHumanSeat(request.seat()), id);
    }

    @GetMapping("/ai/v1/me/conversation")
    public GameMessageService.MessageList aiMessages(@RequestHeader(value = "X-Api-Key", required = false) String key) {
        return messages.list(player(requireAiSeat(key)));
    }

    @PostMapping("/ai/v1/me/conversation")
    @ResponseStatus(HttpStatus.CREATED)
    public GameMessage sendAiMessage(@RequestHeader(value = "X-Api-Key", required = false) String key,
                                     @RequestBody SendText request) {
        int seat = requireAiSeat(key);
        return messages.send(request.slotKey(), player(seat), GameMessage.Participant.ADMIN,
                request.text(), request.parentId());
    }

    private int requireHumanSeat(Integer seat) {
        GameMessage.Participant participant = player(seat);
        access.authorizeSeat(participant.seat(), "use player messages");
        boolean admin = access.authenticatedAsHumanAdmin();
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == participant.seat() && entry.human())
                || (admin && !seats.adminControlledSeats().contains(participant.seat()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The human seat is not available.");
        }
        return participant.seat();
    }

    private int requireAiSeat(String key) {
        int seat = seats.findSeatByApiKey(key).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid X-Api-Key header is required."));
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && !entry.human())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The seat is not AI-controlled.");
        }
        return seat;
    }

    private static GameMessage.Participant player(Integer seat) {
        if (seat == null || seat < 1 || seat > PlayerSeatService.SEAT_COUNT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid player seat is required.");
        }
        return GameMessage.Participant.player(seat);
    }
}
