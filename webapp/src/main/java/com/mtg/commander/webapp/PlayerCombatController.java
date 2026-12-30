package com.mtg.commander.webapp;

import com.mtg.commander.service.CombatService;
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
@RequestMapping("/api/player/combat")
public class PlayerCombatController {
    private final CombatService combat;
    private final SeatAccessService access;
    private final PlayerSeatService seats;

    public PlayerCombatController(CombatService combat, SeatAccessService access, PlayerSeatService seats) {
        this.combat = combat;
        this.access = access;
        this.seats = seats;
    }

    @GetMapping
    public List<CombatService.View> pending(@RequestParam String slotKey, @RequestParam int seat) {
        requireHumanSeat(seat);
        return combat.pending(slotKey, seat);
    }

    @GetMapping("/options")
    public CombatService.Options options(@RequestParam String slotKey, @RequestParam int seat) {
        requireHumanSeat(seat);
        return combat.options(slotKey, seat);
    }

    @PostMapping("/attack")
    public CombatService.View attack(@RequestBody CombatService.Declaration declaration) {
        requireHumanSeat(declaration == null ? null : declaration.seat());
        return combat.declare(declaration);
    }

    @GetMapping("/{id}/blocking")
    public CombatService.Blocking blocking(@PathVariable long id, @RequestParam String slotKey,
            @RequestParam int seat) {
        requireHumanSeat(seat);
        return combat.blocking(slotKey, seat, id);
    }

    @PostMapping("/{id}/draft")
    public CombatService.Blocking draft(@PathVariable long id, @RequestBody CombatService.Blocks blocks) {
        requireHumanSeat(blocks == null ? null : blocks.seat());
        return combat.draft(id, blocks);
    }

    @PostMapping("/{id}/confirm")
    public CombatService.Blocking confirm(@PathVariable long id, @RequestBody CombatService.Blocks blocks) {
        requireHumanSeat(blocks == null ? null : blocks.seat());
        return combat.confirm(id, blocks);
    }

    private void requireHumanSeat(Integer seat) {
        if (seat == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player is required.");
        }
        access.authorizeSeat(seat, "declare combat");
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && entry.human())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This action requires a human seat.");
        }
    }
}
