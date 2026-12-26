package com.mtg.commander.webapp;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.service.CommanderReturnService;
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
public class CommanderReturnController {
    private final CommanderReturnService commanders;
    private final SeatAccessService access;
    private final PlayerSeatService seats;

    public CommanderReturnController(CommanderReturnService commanders, SeatAccessService access, PlayerSeatService seats) {
        this.commanders = commanders;
        this.access = access;
        this.seats = seats;
    }

    @PostMapping("/admin/commander-removals")
    public CommanderReturnService.View remove(@RequestBody CommanderReturnService.Move request) {
        access.authorizeAdminMutation("move a commander after administrator-resolved removal");
        return commanders.remove(request);
    }

    @PostMapping("/player/commander-removals")
    public CommanderReturnService.View playerRemove(@RequestBody CommanderReturnService.Move request) {
        if (request == null || request.actingSeat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The controlling player is required.");
        }
        requireHumanSeat(request.actingSeat());
        return commanders.remove(request);
    }

    @GetMapping("/admin/commander-returns")
    public List<CommanderReturnService.View> adminPending(@RequestParam String slotKey, @RequestParam int seat) {
        return commanders.pending(slotKey, seat);
    }

    @PostMapping("/admin/commander-returns/{id}/choose")
    public CommanderReturnService.View adminChoose(@RequestParam String slotKey, @RequestParam int seat,
            @PathVariable long id, @RequestBody CommanderReturnService.Choice choice) {
        access.authorizeAdminMutation("answer a commander-return choice");
        return commanders.choose(slotKey, seat, id, choice);
    }

    @GetMapping("/player/commander-returns")
    public List<CommanderReturnService.View> pending(@RequestParam String slotKey, @RequestParam int seat) {
        requireHumanSeat(seat);
        return commanders.pending(slotKey, seat);
    }

    @PostMapping("/player/commander-returns/{id}/choose")
    public CommanderReturnService.View choose(@RequestParam String slotKey, @RequestParam int seat,
            @PathVariable long id, @RequestBody CommanderReturnService.Choice choice) {
        requireHumanSeat(seat);
        return commanders.choose(slotKey, seat, id, choice);
    }

    @GetMapping("/ai/v1/me/commander-returns")
    public List<CommanderReturnService.View> aiPending(@RequestParam String slotKey,
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey) {
        return commanders.pending(slotKey, requireAiSeat(apiKey));
    }

    @PostMapping("/ai/v1/me/commander-returns/{id}/choose")
    public CommanderReturnService.View aiChoose(@RequestParam String slotKey,
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @PathVariable long id, @RequestBody CommanderReturnService.Choice choice) {
        return commanders.choose(slotKey, requireAiSeat(apiKey), id, choice);
    }

    private void requireHumanSeat(int seat) {
        boolean admin = access.authenticatedAsHumanAdmin();
        access.authorizeSeat(seat, "answer this commander's choice");
        if (seats.listSeats().stream().noneMatch((PlayerSeatDto entry) -> entry.seat() == seat && entry.human()
                && (admin || !seats.hasProtectedSeats() || entry.pinEnabled()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The target is not an available human seat.");
        }
    }

    private int requireAiSeat(String apiKey) {
        int seat = seats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid AI API key is required."));
        if (seats.listSeats().stream().noneMatch((PlayerSeatDto entry) -> entry.seat() == seat && !entry.human())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The target is not an AI-controlled seat.");
        }
        return seat;
    }
}
