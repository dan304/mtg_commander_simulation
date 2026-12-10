package com.mtg.commander.webapp;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.service.AiGameInformationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/active-game")
public class AdminActiveGameController {
    private final AiGameInformationService gameInformation;

    public AdminActiveGameController(AiGameInformationService gameInformation) {
        this.gameInformation = gameInformation;
    }

    @GetMapping
    public AiGameDtos.GameState getActiveGame() {
        return gameInformation.getGameState();
    }
}
