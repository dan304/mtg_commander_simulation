package com.mtg.commander.webapp;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.service.AiAdminQueueService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ai/v1/me/queue")
public class AiAdminQueueController {
    private final AiAdminQueueService queue;
    private final PlayerSeatService seats;

    public AiAdminQueueController(AiAdminQueueService queue, PlayerSeatService seats) {
        this.queue = queue;
        this.seats = seats;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AiAdminQueueDtos.Receipt submit(@RequestHeader(value = "X-Api-Key", required = false) String apiKey,
                                           @RequestBody(required = false) AiAdminQueueDtos.Submission body) {
        int seat = seats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid X-Api-Key header is required."));
        return queue.submit(seat, body);
    }
}
