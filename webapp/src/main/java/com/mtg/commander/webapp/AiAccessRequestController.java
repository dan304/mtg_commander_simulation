package com.mtg.commander.webapp;

import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** AI-facing request API: an AI can ask, read its own request status and cancel, but never decide. */
@RestController
@RequestMapping("/api/ai/v1/access-requests")
public class AiAccessRequestController {
    private final AccessRecordService accessRecords;
    private final PlayerSeatService playerSeats;

    public AiAccessRequestController(AccessRecordService accessRecords, PlayerSeatService playerSeats) {
        this.accessRecords = accessRecords;
        this.playerSeats = playerSeats;
    }

    public record CreateRequest(AccessScope scope, Integer targetSeat, String sourceCardName, String reason,
                                Integer amount, String cardFilter) {
    }

    public record RequestStatus(Long id, String status) {
        static RequestStatus of(AccessRequest request) {
            return new RequestStatus(request.getId(), request.getStatus().name());
        }
    }

    @PostMapping
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public RequestStatus create(@RequestHeader(value = "X-Api-Key", required = false) String apiKey,
                                @RequestBody CreateRequest body) {
        int seat = requireSeat(apiKey);
        if (body.targetSeat() == null || body.amount() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "targetSeat and amount are required.");
        }
        return RequestStatus.of(accessRecords.createRequest(new AccessRecordService.NewRequest(
                seat, body.targetSeat(), body.scope(), body.sourceCardName(), body.reason(), body.amount(),
                body.cardFilter())));
    }

    @GetMapping("/{id}")
    public RequestStatus get(@RequestHeader(value = "X-Api-Key", required = false) String apiKey,
                             @PathVariable long id) {
        return RequestStatus.of(accessRecords.getRequestForRequester(id, requireSeat(apiKey)));
    }

    @PostMapping("/{id}/cancel")
    public RequestStatus cancel(@RequestHeader(value = "X-Api-Key", required = false) String apiKey,
                                @PathVariable long id) {
        return RequestStatus.of(accessRecords.cancelRequest(id, requireSeat(apiKey)));
    }

    private int requireSeat(String apiKey) {
        return playerSeats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "A valid X-Api-Key header is required."));
    }
}
