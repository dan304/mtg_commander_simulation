package com.mtg.commander.webapp;

import com.mtg.commander.service.CounterActionService;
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
@RequestMapping("/api/player/counter-actions")
public class PlayerCounterActionController {
    private final CounterActionService counters;
    private final SeatAccessService access;
    private final PlayerSeatService seats;

    public PlayerCounterActionController(CounterActionService counters, SeatAccessService access, PlayerSeatService seats) {
        this.counters = counters;
        this.access = access;
        this.seats = seats;
    }

    @GetMapping
    public List<CounterActionService.View> pending(@RequestParam String slotKey, @RequestParam int seat) {
        requireHumanSeat(seat);
        return counters.pending(slotKey, seat);
    }

    @PostMapping("/request")
    public CounterActionService.View request(@RequestBody CounterActionService.Request request) {
        if (request == null || request.seat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A requesting player is required.");
        }
        requireHumanSeat(request.seat());
        return counters.request(request);
    }

    @PostMapping("/{id}/revise")
    public CounterActionService.View revise(@PathVariable long id,
            @RequestBody CounterActionService.Revision revision) {
        if (revision == null || revision.seat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A requesting player is required.");
        }
        requireHumanSeat(revision.seat());
        return counters.revise(id, revision);
    }

    @PostMapping("/{id}/decision")
    public CounterActionService.View choose(@PathVariable long id, @RequestBody CounterActionService.Choice choice) {
        if (choice == null || choice.seat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player is required.");
        }
        requireHumanSeat(choice.seat());
        return counters.choose(id, choice);
    }

    @PostMapping("/{id}/ack")
    public void acknowledge(@PathVariable long id, @RequestBody Acknowledgement body) {
        if (body == null || body.seat() == null || body.slotKey() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player and session are required.");
        }
        requireHumanSeat(body.seat());
        counters.acknowledge(body.slotKey(), body.seat(), id);
    }

    public record Acknowledgement(String slotKey, Integer seat) {}

    private void requireHumanSeat(int seat) {
        access.authorizeSeat(seat, "use counter actions");
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && entry.human())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This action requires a human seat.");
        }
    }
}
