package com.mtg.commander.webapp;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** Human administration of seats; authorization is enforced by the /api/admin/** security rules. */
@RestController
@RequestMapping("/api/admin/seats")
public class PlayerSeatController {
    private final PlayerSeatService seatService;

    public PlayerSeatController(PlayerSeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping
    public List<PlayerSeatDto> listSeats() {
        return seatService.listSeats();
    }

    @PutMapping("/{seat}/human")
    public PlayerSeatDto setHuman(@PathVariable int seat, @RequestBody Map<String, Boolean> body) {
        return seatService.setHuman(seat, Boolean.TRUE.equals(body.get("human")));
    }

    @PutMapping("/{seat}/ollama-model")
    public PlayerSeatDto setOllamaModel(@PathVariable int seat, @RequestBody Map<String, Object> body) {
        Object model = body.get("ollamaModel");
        if (!body.containsKey("ollamaModel") || (model != null && !(model instanceof String))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ollamaModel must be a string or null.");
        }
        return seatService.setOllamaModel(seat, (String) model);
    }

    @GetMapping("/{seat}/api-key")
    public Map<String, String> getApiKey(@PathVariable int seat) {
        return Map.of("apiKey", seatService.getApiKey(seat));
    }

    @PostMapping("/{seat}/api-key")
    public Map<String, String> regenerateApiKey(@PathVariable int seat) {
        return Map.of("apiKey", seatService.regenerateApiKey(seat));
    }

    @PutMapping("/{seat}/pin")
    public Map<String, Object> setPin(@PathVariable int seat,
                                      @RequestBody Map<String, Boolean> body) {
        if (!body.containsKey("enabled")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "enabled is required.");
        }
        if (Boolean.TRUE.equals(body.get("enabled"))) {
            String pin = seatService.enablePin(seat);
            return Map.of("pinEnabled", true, "pin", pin);
        }
        seatService.disablePin(seat);
        return Map.of("pinEnabled", false);
    }

    @PostMapping("/{seat}/pin")
    public Map<String, Object> regeneratePin(@PathVariable int seat) {
        String pin = seatService.regeneratePin(seat);
        return Map.of("pinEnabled", true, "pin", pin);
    }
}
