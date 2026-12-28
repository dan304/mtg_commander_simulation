package com.mtg.commander.webapp;

import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.SearchActionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/player/search-actions")
public class PlayerSearchActionController {
    private final SearchActionService searches;
    private final SeatAccessService access;
    private final PlayerSeatService seats;

    public PlayerSearchActionController(SearchActionService searches, SeatAccessService access,
            PlayerSeatService seats) {
        this.searches = searches;
        this.access = access;
        this.seats = seats;
    }

    @GetMapping
    public List<SearchActionService.View> pending(@RequestParam String slotKey, @RequestParam int seat) {
        requireSeat(seat, true);
        return searches.pendingForHuman(slotKey, seat);
    }

    @PutMapping("/{id}")
    public SearchActionService.View update(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody SearchActionService.Selection selection) {
        requireSeat(seat, false);
        return searches.updateSelection(slotKey, seat, id, selection);
    }

    @PostMapping("/{id}/complete")
    public SearchActionService.View complete(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody Completion request) {
        requireSeat(seat, false);
        if (request == null || request.version() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A current search version is required.");
        }
        return searches.complete(slotKey, seat, id, request.version());
    }

    @PostMapping
    public void request(@RequestBody SearchActionService.Request request) {
        requireSeat(request.requesterSeat(), false);
        searches.request(request);
    }

    public record Completion(Long version) {}

    private void requireSeat(int seat, boolean readOnly) {
        boolean admin = access.authenticatedAsHumanAdmin();
        Integer authenticatedSeat = access.authenticatedPlayerSeat();
        if (!admin && !Integer.valueOf(seat).equals(authenticatedSeat)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Log in as the target player or as an administrator.");
        }
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat
                && ((admin && readOnly) || (entry.human() && (admin || entry.pinEnabled()))))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The target is not an available human seat.");
        }
    }
}
