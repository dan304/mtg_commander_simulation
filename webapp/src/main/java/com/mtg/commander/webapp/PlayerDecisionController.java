package com.mtg.commander.webapp;

import com.mtg.commander.dto.OrchestratorDtos;
import com.mtg.commander.model.DecisionQueueItem;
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
@RequestMapping("/api/player/decisions")
public class PlayerDecisionController {
    private final SeatAccessService access;
    private final PlayerSeatService seats;
    private final HumanDecisionController decisions;

    public PlayerDecisionController(SeatAccessService access, PlayerSeatService seats,
                                    HumanDecisionController decisions) {
        this.access = access;
        this.seats = seats;
        this.decisions = decisions;
    }

    public record StructuredResponse(int seat, String slotKey, String response) { }

    @GetMapping
    public List<OrchestratorDtos.DecisionView> pending(@RequestParam int seat) {
        requireSeat(seat);
        return decisions.pendingForSeat(seat).stream()
                .filter(item -> DecisionQueueItem.STATUS_WAITING.equals(item.status())
                        && item.messageQueueItemId() != null && !item.actionProposal())
                .toList();
    }

    @PostMapping("/{decisionId}/respond")
    public void respond(@PathVariable long decisionId, @RequestBody(required = false) StructuredResponse body) {
        if (body == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A response is required.");
        }
        requireSeat(body.seat());
        decisions.respondStructured(body.seat(), decisionId, body.slotKey(), body.response());
    }

    private void requireSeat(int seat) {
        Integer authenticatedSeat = access.authenticatedPlayerSeat();
        boolean admin = access.authenticatedAsHumanAdmin();
        if (!admin && (authenticatedSeat == null || authenticatedSeat != seat)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Log in as the target player or as an administrator.");
        }
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && entry.human()
                && (admin || entry.pinEnabled()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The target is not an available human seat.");
        }
    }
}
