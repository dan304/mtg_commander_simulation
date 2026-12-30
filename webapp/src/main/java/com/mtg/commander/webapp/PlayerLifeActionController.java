package com.mtg.commander.webapp;

import com.mtg.commander.service.LifeActionService;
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

import java.util.List;

@RestController
@RequestMapping("/api/player/life-actions")
public class PlayerLifeActionController {
    private final LifeActionService life;
    private final SeatAccessService access;
    private final PlayerSeatService seats;

    public PlayerLifeActionController(LifeActionService life, SeatAccessService access, PlayerSeatService seats) {
        this.life = life;
        this.access = access;
        this.seats = seats;
    }

    @GetMapping
    public List<LifeActionService.View> pending(@RequestParam String slotKey, @RequestParam int seat) {
        requireHumanSeat(seat);
        return life.pending(slotKey, seat);
    }

    @PostMapping("/request")
    public void request(@RequestBody LifeActionService.Request request) {
        if (request == null || request.seat() == null
                || !request.seat().equals(access.authenticatedPlayerSeat())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the logged-in player may request life.");
        }
        requireHumanSeat(request.seat());
        life.request(request);
    }

    @PostMapping("/direct")
    public LifeActionService.View direct(@RequestBody LifeActionService.Start request) {
        if (request == null || request.seat() == null || access.authenticatedAsHumanAdmin()
                || access.authenticatedPlayerSeat() != null || seats.hasProtectedSeats()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only an unprotected player may act directly.");
        }
        requireHumanSeat(request.seat());
        return life.start(new LifeActionService.Start(request.slotKey(), request.gameVersion(), request.seat(),
                request.amount(), request.direction(), false));
    }

    @PostMapping("/{id}/decision")
    public LifeActionService.View choose(@PathVariable long id, @RequestBody LifeActionService.Choice choice) {
        if (choice == null || choice.seat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player is required.");
        }
        requireHumanSeat(choice.seat());
        return life.choose(id, choice);
    }

    @PostMapping("/{id}/ack")
    public void acknowledge(@PathVariable long id, @RequestBody Acknowledgement body) {
        if (body == null || body.seat() == null || body.slotKey() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player and session are required.");
        }
        requireHumanSeat(body.seat());
        life.acknowledge(body.slotKey(), body.seat(), id);
    }

    public record Acknowledgement(String slotKey, Integer seat) {}

    private void requireHumanSeat(int seat) {
        access.authorizeSeat(seat, "use life actions");
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && entry.human())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This action requires a human seat.");
        }
    }
}
