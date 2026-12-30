package com.mtg.commander.webapp;

import com.mtg.commander.service.LifeActionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/actions/life")
public class LifeActionController {
    private final LifeActionService life;
    private final SeatAccessService access;

    public LifeActionController(LifeActionService life, SeatAccessService access) {
        this.life = life;
        this.access = access;
    }

    @PostMapping
    public LifeActionService.View start(@RequestBody LifeActionService.Start request) {
        access.authorizeAdminMutation("start a life action");
        return life.start(request);
    }

    @GetMapping("/reviews")
    public List<LifeActionService.AdminView> reviews(@RequestParam String slotKey) {
        return life.reviews(slotKey);
    }

    @PostMapping("/{id}/review")
    public void review(@PathVariable long id, @RequestBody LifeActionService.Review review) {
        access.authorizeAdminMutation("review a life request");
        life.review(id, review);
    }
}
