package com.mtg.commander.webapp;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.GameSessionDto;
import com.mtg.commander.dto.NewSaveRequest;
import com.mtg.commander.dto.PlayerGameStateDto;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.GameSnapshotService;
import com.mtg.commander.service.PlayerGameStateService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:4201")
public class GameController {
    private final GameStateService gameStateService;
    private final GameSnapshotService gameSnapshotService;
    private final PlayerGameStateService playerGameStates;

    public GameController(GameStateService gameStateService, GameSnapshotService gameSnapshotService,
            PlayerGameStateService playerGameStates) {
        this.gameStateService = gameStateService;
        this.gameSnapshotService = gameSnapshotService;
        this.playerGameStates = playerGameStates;
    }

    @GetMapping("/slots")
    public List<GameSessionDto> getSaveSlots() {
        return gameStateService.listSlots();
    }

    @GetMapping("/{slot}")
    public GameStateDto loadGame(@PathVariable String slot) {
        return gameStateService.load(slot);
    }

    @PostMapping("/saves")
    public GameStateDto createSave(@RequestBody NewSaveRequest request) {
        return gameStateService.createSave(request.title(), request.state());
    }

    @PutMapping("/latest")
    public GameStateDto saveLatest(@RequestBody GameStateDto state) {
        return gameStateService.saveLatest(state);
    }

    @PutMapping("/{slot}")
    public GameStateDto saveGame(@PathVariable String slot, @RequestBody GameStateDto state) {
        return gameStateService.save(slot, state);
    }

    @PostMapping("/{sourceSlot}/snapshots/{targetSlot}")
    public GameStateDto createSnapshot(@PathVariable String sourceSlot, @PathVariable String targetSlot) {
        return gameSnapshotService.createSnapshot(sourceSlot, targetSlot);
    }

    @GetMapping("/{slot}/player-states")
    public List<PlayerGameStateDto> getPlayerStates(@PathVariable String slot) {
        return playerGameStates.findBySlot(slot);
    }
}
