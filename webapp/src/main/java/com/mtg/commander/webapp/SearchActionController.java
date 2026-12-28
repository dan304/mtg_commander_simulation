package com.mtg.commander.webapp;

import com.mtg.commander.service.SearchActionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@RestController
@RequestMapping("/api/admin/actions/search")
public class SearchActionController {
    private final SearchActionService searches;
    private final SeatAccessService access;

    public SearchActionController(SearchActionService searches, SeatAccessService access) {
        this.searches = searches;
        this.access = access;
    }

    @PostMapping
    public SearchActionService.View start(@RequestBody SearchActionService.Start request) {
        access.authorizeAdminMutation("start a search action");
        return searches.start(request);
    }

    @GetMapping("/reviews")
    public List<SearchActionService.AdminView> reviews(@RequestParam String slotKey) {
        return searches.reviews(slotKey);
    }

    @PostMapping("/{id}/review")
    public SearchActionService.Completion review(@PathVariable long id,
            @RequestBody SearchActionService.Review request) {
        access.authorizeAdminMutation("review a search action");
        return searches.review(id, request);
    }
}
