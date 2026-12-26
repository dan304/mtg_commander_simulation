package com.mtg.commander.webapp;

import com.mtg.commander.service.DiscardDecisionService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DiscardDecisionController {
    private final DiscardDecisionService discards;
    private final SeatAccessService access;
    private final PlayerSeatService seats;

    public DiscardDecisionController(DiscardDecisionService discards, SeatAccessService access,
            PlayerSeatService seats) {
        this.discards = discards;
        this.access = access;
        this.seats = seats;
    }

    @PostMapping("/admin/discards")
    public DiscardDecisionService.View start(@RequestBody DiscardDecisionService.Start request) {
        access.authorizeAdminMutation("request a discard");
        return discards.start(request);
    }

    @GetMapping("/admin/discards")
    public List<DiscardDecisionService.View> adminPending(@RequestParam String slotKey, @RequestParam int seat) {
        return discards.pending(slotKey, seat);
    }

    @GetMapping("/player/discards")
    public List<DiscardDecisionService.View> pending(@RequestParam String slotKey, @RequestParam int seat) {
        requireHumanSeat(seat);
        return discards.pending(slotKey, seat);
    }

    @PostMapping("/player/discards/{id}/select")
    public DiscardDecisionService.View select(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody DiscardDecisionService.Selection selection) {
        requireHumanSeat(seat);
        return discards.select(slotKey, seat, id, selection);
    }

    @GetMapping("/ai/v1/me/discards")
    public List<DiscardDecisionService.View> aiPending(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey, @RequestParam String slotKey) {
        return discards.pending(slotKey, requireAiSeat(apiKey));
    }

    @PostMapping("/ai/v1/me/discards/{id}/select")
    public DiscardDecisionService.View aiSelect(@RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @PathVariable long id, @RequestParam String slotKey, @RequestBody DiscardDecisionService.Selection selection) {
        return discards.select(slotKey, requireAiSeat(apiKey), id, selection);
    }

    @PostMapping("/admin/discards/{id}/approve")
    public DiscardDecisionService.View approve(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody DiscardDecisionService.Resolution resolution) {
        access.authorizeAdminMutation("approve a discard");
        return discards.resolve(slotKey, seat, id, resolution, true);
    }

    @PostMapping("/admin/discards/{id}/deny")
    public DiscardDecisionService.View deny(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody DiscardDecisionService.Resolution resolution) {
        access.authorizeAdminMutation("deny a discard");
        return discards.resolve(slotKey, seat, id, resolution, false);
    }

    @PostMapping("/admin/discards/{id}/resend")
    public DiscardDecisionService.View resend(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody DiscardDecisionService.Resolution resolution) {
        access.authorizeAdminMutation("resend a discard");
        return discards.resend(slotKey, seat, id, resolution);
    }

    @GetMapping("/admin/discards/hand-limit")
    public DiscardDecisionService.HandLimit handLimit(@RequestParam String slotKey, @RequestParam int seat) {
        return discards.handLimit(slotKey, seat);
    }

    @GetMapping("/admin/discards/seats")
    public List<Integer> discardSeats(@RequestParam String slotKey) {
        return discards.seats(slotKey);
    }

    @PostMapping("/admin/discards/hand-limit")
    public DiscardDecisionService.HandLimit setHandLimit(@RequestParam String slotKey, @RequestParam int seat,
            @RequestBody DiscardDecisionService.HandLimit limit) {
        access.authorizeAdminMutation("change maximum hand size");
        return discards.setHandLimit(slotKey, seat, limit);
    }

    private void requireHumanSeat(int seat) {
        boolean admin = access.authenticatedAsHumanAdmin();
        if (!admin && !Integer.valueOf(seat).equals(access.authenticatedPlayerSeat())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Log in as the target player or administrator.");
        }
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat
                && entry.human() && (admin || entry.pinEnabled()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The target is not an available human seat.");
        }
    }

    private int requireAiSeat(String apiKey) {
        int seat = seats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid API key is required."));
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && !entry.human())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The target seat is not AI-controlled.");
        }
        return seat;
    }
}
