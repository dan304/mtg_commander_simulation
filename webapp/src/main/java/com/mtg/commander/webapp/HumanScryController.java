package com.mtg.commander.webapp;

import com.mtg.commander.service.HumanScryService;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
public class HumanScryController {
    private final HumanScryService scries;
    private final SeatAccessService access;
    private final PlayerSeatService seats;

    public HumanScryController(HumanScryService scries, SeatAccessService access, PlayerSeatService seats) {
        this.scries = scries;
        this.access = access;
        this.seats = seats;
    }

    @PostMapping("/admin/scry")
    public HumanScryService.View start(@RequestBody HumanScryService.Start request) {
        access.authorizeAdminMutation("start a scry");
        return scries.start(request);
    }

    @GetMapping("/player/scry")
    public List<HumanScryService.View> pending(@RequestParam String slotKey, @RequestParam int seat) {
        requireSeat(seat, true);
        return scries.pending(slotKey, seat);
    }

    @PutMapping("/player/scry/{id}")
    public HumanScryService.View update(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody HumanScryService.Layout layout) {
        requireSeat(seat, false);
        return scries.update(slotKey, seat, id, layout);
    }

    @PostMapping("/player/scry/{id}/complete")
    public HumanScryService.Result complete(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody HumanScryService.Layout layout) {
        requireSeat(seat, false);
        return scries.complete(slotKey, seat, id, layout);
    }

    @PostMapping("/player/surveil")
    public HumanScryService.View startSurveil(@RequestBody HumanScryService.Start request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A surveil request is required.");
        }
        requireSurveilSeat(request.seat(), false);
        if (!access.authenticatedAsHumanAdmin() && access.authenticatedPlayerSeat() != null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Submit a surveil interaction for administrator approval before choosing cards.");
        }
        return scries.startSurveil(request);
    }

    @GetMapping("/player/surveil")
    public List<HumanScryService.View> pendingSurveil(@RequestParam String slotKey, @RequestParam int seat) {
        requireSurveilSeat(seat, true);
        return scries.pending(slotKey, seat, GameAction.Type.SURVEIL);
    }

    @PutMapping("/player/surveil/{id}")
    public HumanScryService.View updateSurveil(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody HumanScryService.Layout layout) {
        requireSurveilSeat(seat, false);
        return scries.update(slotKey, seat, id, layout, GameAction.Type.SURVEIL);
    }

    @PostMapping("/player/surveil/{id}/complete")
    public HumanScryService.Result completeSurveil(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat, @RequestBody HumanScryService.Layout layout) {
        requireSurveilSeat(seat, false);
        return scries.complete(slotKey, seat, id, layout, GameAction.Type.SURVEIL);
    }

    private void requireSurveilSeat(int seat, boolean readOnly) {
        if (access.authenticatedAsHumanAdmin() || access.authenticatedPlayerSeat() != null) {
            requireSeat(seat, readOnly);
            return;
        }
        access.authorizeSeat(seat, "use surveil");
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && entry.human())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The target is not an available human seat.");
        }
    }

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
