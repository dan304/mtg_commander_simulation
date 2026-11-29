package com.mtg.commander.webapp;

import com.mtg.commander.service.AiVisibilityService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ai/v1/me/visible-library")
public class AiVisibilityController {
    private final AiVisibilityService visibility;
    private final PlayerSeatService playerSeats;

    public AiVisibilityController(AiVisibilityService visibility, PlayerSeatService playerSeats) {
        this.visibility = visibility;
        this.playerSeats = playerSeats;
    }

    @GetMapping
    public List<AiVisibilityService.VisibleLibrary> getVisibleLibraries(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey) {
        int seat = playerSeats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "A valid X-Api-Key header is required."));
        return visibility.getVisibleLibraries(seat);
    }
}
