package com.mtg.commander.controller;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.service.AiGameInformationService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4201")
public class AvailableAttackersController {
    private final AiGameInformationService gameInformationService;

    public AvailableAttackersController(AiGameInformationService gameInformationService) {
        this.gameInformationService = gameInformationService;
    }

    // Public endpoint: any of the four players' untapped, non-summoning-sick, non-stunned creatures.
    @GetMapping("/availableAttackers/{playerId}")
    public List<AiGameDtos.Card> getAvailableAttackers(@PathVariable int playerId) {
        return gameInformationService.getAvailableAttackers(playerId);
    }
}
