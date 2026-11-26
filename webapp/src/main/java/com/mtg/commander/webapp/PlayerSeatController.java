package com.mtg.commander.webapp;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seats")
@CrossOrigin(origins = "http://localhost:4201")
public class PlayerSeatController {
    private final PlayerSeatService seatService;
    private final HumanRequestGuard guard;

    public PlayerSeatController(PlayerSeatService seatService, HumanRequestGuard guard) {
        this.seatService = seatService;
        this.guard = guard;
    }

    @GetMapping
    public List<PlayerSeatDto> listSeats(HttpServletRequest request) {
        guard.requireHuman(request);
        return seatService.listSeats();
    }

    @PutMapping("/{seat}/human")
    public PlayerSeatDto setHuman(@PathVariable int seat, @RequestBody Map<String, Boolean> body,
                                  HttpServletRequest request) {
        guard.requireHuman(request);
        return seatService.setHuman(seat, Boolean.TRUE.equals(body.get("human")));
    }

    @GetMapping("/{seat}/api-key")
    public Map<String, String> getApiKey(@PathVariable int seat, HttpServletRequest request) {
        guard.requireHuman(request);
        return Map.of("apiKey", seatService.getApiKey(seat));
    }

    @PostMapping("/{seat}/api-key")
    public Map<String, String> regenerateApiKey(@PathVariable int seat, HttpServletRequest request) {
        guard.requireHuman(request);
        return Map.of("apiKey", seatService.regenerateApiKey(seat));
    }
}
