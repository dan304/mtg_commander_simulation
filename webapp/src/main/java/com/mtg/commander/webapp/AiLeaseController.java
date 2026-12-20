package com.mtg.commander.webapp;

import com.mtg.commander.service.AiLeaseService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Spends a human-approved lease. Each accepted call is one use; a replay is rejected, so a client must
 * keep the response of a successful call.
 */
@RestController
@RequestMapping("/api/ai/v1/leases")
public class AiLeaseController {
    private final AiLeaseService leaseService;
    private final PlayerSeatService playerSeats;

    public AiLeaseController(AiLeaseService leaseService, PlayerSeatService playerSeats) {
        this.leaseService = leaseService;
        this.playerSeats = playerSeats;
    }

    @PostMapping("/{leaseId}/consume")
    public AiLeaseService.HiddenPayload consume(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey, @PathVariable long leaseId) {
        return leaseService.consumeRead(leaseId, requireSeat(apiKey));
    }

    @PostMapping("/{leaseId}/resolve")
    public AiLeaseService.ResolutionResult resolve(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey, @PathVariable long leaseId,
            @RequestBody(required = false) AiLeaseService.Resolution body) {
        return leaseService.resolveDirect(leaseId, requireSeat(apiKey), body);
    }

    private int requireSeat(String apiKey) {
        return playerSeats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "A valid X-Api-Key header is required."));
    }
}
