package com.mtg.commander.webapp;

import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.DrawActionService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@RestController
@RequestMapping("/api/player/draw-actions")
public class PlayerDrawActionController {
    private final SeatAccessService access;
    private final PlayerSeatService seats;
    private final ActiveGameService games;
    private final AccessRecordService accessRecords;
    private final DrawActionService draws;

    public PlayerDrawActionController(SeatAccessService access, PlayerSeatService seats, ActiveGameService games,
            AccessRecordService accessRecords, DrawActionService draws) {
        this.access = access;
        this.seats = seats;
        this.games = games;
        this.accessRecords = accessRecords;
        this.draws = draws;
    }

    public record LeaseRequest(String slotKey, Integer seat, Integer amount) {}

    @GetMapping
    public java.util.List<DrawActionService.View> pending(@RequestParam String slotKey, @RequestParam int seat) {
        requireHumanSeat(seat);
        return draws.pendingForHuman(slotKey, seat);
    }

    @PostMapping("/request-lease")
    public void requestLease(@RequestBody LeaseRequest request) {
        if (request == null || request.seat() == null || request.amount() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player and draw amount are required.");
        }
        int authenticatedSeat = access.authenticatedPlayerSeat() == null ? -1 : access.authenticatedPlayerSeat();
        if (authenticatedSeat != request.seat()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the logged-in player may request this draw lease.");
        }
        requireHumanSeat(request.seat());
        GameSession game = games.getActiveGame();
        if (!game.isActiveGame() || !Objects.equals(game.getSlotKey(), request.slotKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        PlayerGameState player = game.getPlayerById(request.seat());
        if (request.amount() < 1 || request.amount() > 99 || player.getDeck().size() < request.amount()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The requested draw must be between 1 and 99 cards and no greater than the available library.");
        }
        accessRecords.createHumanDrawRequest(new AccessRecordService.NewRequest(request.seat(), request.seat(),
                AccessScope.DRAW, "Human player draw request",
                "The player requests permission to draw " + request.amount() + " card(s).",
                request.amount(), null));
    }

    @PostMapping("/direct")
    public DrawActionService.View drawDirectly(@RequestBody DrawActionService.Start request) {
        if (request == null || request.seat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player seat is required.");
        }
        if (access.authenticatedAsHumanAdmin() || access.authenticatedPlayerSeat() != null
                || seats.hasProtectedSeats()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only an unprotected shared-device player may draw directly.");
        }
        access.authorizeSeat(request.seat(), "draw cards");
        requireHumanSeat(request.seat());
        DrawActionService.Start direct = new DrawActionService.Start(request.slotKey(), request.gameVersion(),
                request.seat(), request.amount(), false);
        return draws.start(direct);
    }

    @PostMapping("/{id}/decision")
    public DrawActionService.View decide(@PathVariable long id, @RequestBody DrawActionService.Choice choice) {
        if (choice == null || choice.seat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player seat is required.");
        }
        access.authorizeSeat(choice.seat(), "respond to a draw offer");
        return draws.chooseForHuman(choice, id);
    }

    @PostMapping("/{id}/ack")
    public void acknowledge(@PathVariable long id, @RequestBody Acknowledgement body) {
        if (body == null || body.seat() == null || body.slotKey() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player and session slot are required.");
        }
        access.authorizeSeat(body.seat(), "acknowledge a draw result");
        draws.acknowledgeHumanResult(body.slotKey(), body.seat(), id);
    }

    public record Acknowledgement(Integer seat, String slotKey) {}

    private void requireHumanSeat(int seat) {
        access.authorizeSeat(seat, "use draw actions");
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && entry.human())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This action is available to human seats only.");
        }
    }
}
