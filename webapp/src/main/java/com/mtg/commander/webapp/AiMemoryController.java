package com.mtg.commander.webapp;

import com.mtg.commander.service.AiMemoryService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ai/v1/me")
public class AiMemoryController {
    private final AiMemoryService memory;
    private final PlayerSeatService playerSeats;

    public AiMemoryController(AiMemoryService memory, PlayerSeatService playerSeats) {
        this.memory = memory;
        this.playerSeats = playerSeats;
    }

    public record NoteBody(String content) {
    }

    @GetMapping("/notes")
    public AiMemoryService.Note getNote(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey) {
        return memory.getNote(requireSeat(apiKey));
    }

    @PutMapping("/notes")
    public AiMemoryService.Note putNote(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @RequestBody(required = false) NoteBody body) {
        return memory.putNote(requireSeat(apiKey), body == null ? null : body.content());
    }

    @GetMapping("/revealed-information")
    public List<AiMemoryService.RevealedInformation> getRevealedInformation(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @RequestParam(defaultValue = "false") boolean includeOutdated) {
        return memory.getRevealedInformation(requireSeat(apiKey), includeOutdated);
    }

    private int requireSeat(String apiKey) {
        return playerSeats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "A valid X-Api-Key header is required."));
    }
}
