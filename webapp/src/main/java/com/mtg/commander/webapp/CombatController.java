package com.mtg.commander.webapp;

import com.mtg.commander.service.CombatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/actions/combat")
public class CombatController {
    private final CombatService combat;
    private final SeatAccessService access;

    public CombatController(CombatService combat, SeatAccessService access) {
        this.combat = combat;
        this.access = access;
    }

    @GetMapping("/reviews")
    public List<CombatService.AdminView> reviews(@RequestParam String slotKey) {
        return combat.reviews(slotKey);
    }

    @PostMapping("/prompt")
    public CombatService.View prompt(@RequestBody CombatService.Prompt prompt) {
        access.authorizeAdminMutation("ask a player to attack");
        return combat.prompt(prompt);
    }

    @PostMapping("/{id}/review")
    public void review(@PathVariable long id, @RequestBody CombatService.Review review) {
        access.authorizeAdminMutation("review a combat declaration");
        combat.review(id, review);
    }
}
