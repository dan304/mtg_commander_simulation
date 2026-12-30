package com.mtg.commander.webapp;

import com.mtg.commander.service.CounterActionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/actions/counters")
public class CounterActionController {
    private final CounterActionService counters;
    private final SeatAccessService access;

    public CounterActionController(CounterActionService counters, SeatAccessService access) {
        this.counters = counters;
        this.access = access;
    }

    @PostMapping
    public CounterActionService.View start(@RequestBody CounterActionService.Start request) {
        access.authorizeAdminMutation("start a counter action");
        return counters.start(request);
    }

    @GetMapping("/reviews")
    public List<CounterActionService.AdminView> reviews(@RequestParam String slotKey) {
        return counters.reviews(slotKey);
    }

    @PostMapping("/{id}/review")
    public void review(@PathVariable long id, @RequestBody CounterActionService.Review review) {
        access.authorizeAdminMutation("review a counter request");
        counters.review(id, review);
    }
}
