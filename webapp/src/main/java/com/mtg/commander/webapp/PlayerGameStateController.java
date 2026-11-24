package com.mtg.commander.webapp;

import com.mtg.commander.dto.PlayerGameStateDto;
import com.mtg.commander.service.PlayerGameStateService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/game/player-states")
@CrossOrigin(origins = "http://localhost:4201")
public class PlayerGameStateController {
    private final PlayerGameStateService service;

    public PlayerGameStateController(PlayerGameStateService service) {
        this.service = service;
    }

    @GetMapping
    public List<PlayerGameStateDto> findByPlayer(@RequestParam Long playerId) {
        return service.findByPlayer(playerId);
    }

    @GetMapping("/{id}")
    public PlayerGameStateDto load(@PathVariable Long id) {
        return service.load(id);
    }

    @PutMapping("/{id}")
    public PlayerGameStateDto save(@PathVariable Long id, @RequestBody PlayerGameStateDto state) {
        return service.save(id, state);
    }
}
