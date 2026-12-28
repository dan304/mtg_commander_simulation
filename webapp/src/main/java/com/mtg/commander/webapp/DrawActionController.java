package com.mtg.commander.webapp;

import com.mtg.commander.service.DrawActionService;
import com.mtg.commander.service.GameMessageAiDeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/actions/draw")
public class DrawActionController {
    private final DrawActionService draws;
    private final GameMessageAiDeliveryService delivery;
    private final SeatAccessService access;

    public DrawActionController(DrawActionService draws, GameMessageAiDeliveryService delivery,
            SeatAccessService access) {
        this.draws = draws;
        this.delivery = delivery;
        this.access = access;
    }

    @PostMapping
    public DrawActionService.View start(@RequestBody DrawActionService.Start request) {
        access.authorizeAdminMutation("start a draw action");
        return draws.start(request);
    }

    @PostMapping("/{id}/retry")
    public void retry(@org.springframework.web.bind.annotation.PathVariable long id,
            @RequestBody Retry request) {
        access.authorizeAdminMutation("retry a draw action message");
        delivery.retry(request.slotKey(), id);
    }

    public record Retry(String slotKey) {
        public Retry {
            if (slotKey == null || slotKey.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A session slot is required.");
            }
        }
    }
}
