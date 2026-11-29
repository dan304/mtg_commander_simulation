package com.mtg.commander.webapp;

import com.mtg.commander.dto.DeckAssignmentRequest;
import com.mtg.commander.dto.PlayerDeckAssignmentDto;
import com.mtg.commander.service.PlayerService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/game/deck-assignments")
@CrossOrigin(origins = "http://localhost:4201")
public class DeckAssignmentController {
    private final PlayerService playerService;

    public DeckAssignmentController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public List<PlayerDeckAssignmentDto> loadAssignments() {
        return playerService.getDefaultDeckAssignments();
    }

    @PutMapping
    public List<PlayerDeckAssignmentDto> saveAssignments(@RequestBody DeckAssignmentRequest request) {
        return playerService.saveDefaultDeckAssignments(request);
    }
}
