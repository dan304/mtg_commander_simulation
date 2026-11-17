package com.mtg.commander.webapp;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.PlayerService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:4201")
public class GameController {
    private final GameStateService gameStateService;

    public GameController(GameStateService gameStateService) {
        this.gameStateService = gameStateService;
    }

    @GetMapping("/slots")
    public List<String> getSaveSlots() {
        return List.of(PlayerService.DEFAULT_SLOT, PlayerService.LAST_SAVED_SLOT);
    }

    @GetMapping("/{slot}")
    public GameStateDto loadGame(@PathVariable String slot) {
        return gameStateService.load(slot);
    }

    @PutMapping("/{slot}")
    public GameStateDto saveGame(@PathVariable String slot, @RequestBody GameStateDto state) {
        return gameStateService.save(slot, state);
    }
}
