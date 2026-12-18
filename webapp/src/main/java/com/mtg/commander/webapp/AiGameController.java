package com.mtg.commander.webapp;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.service.AiGameInformationService;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ai/v1")
public class AiGameController {
    private final AiGameInformationService gameInformation;
    private final PlayerSeatService playerSeats;
    
    public AiGameController(AiGameInformationService gameInformation, PlayerSeatService playerSeats) {
        this.gameInformation = gameInformation;
        this.playerSeats = playerSeats;
    }

    @GetMapping("/plannedplay")
    public AiGameDtos.PlannedPlay getPlannedPlayAlias() {
        return gameInformation.getPlannedPlay();
    }

    @GetMapping("/game/planned-play")
    public AiGameDtos.PlannedPlay getPlannedPlay() {
        return gameInformation.getPlannedPlay();
    }

    @PutMapping("/game/planned-play")
    public AiGameDtos.PlannedPlay updatePlannedPlay(@RequestBody AiGameDtos.PlannedPlay plannedPlay) {
        return gameInformation.updatePlannedPlay(plannedPlay);
    }

    @GetMapping("/game/state")
    public AiGameDtos.GameState getGameState() {
        return gameInformation.getGameState();
    }

    @GetMapping("/game/players")
    public List<AiGameDtos.PlayerSummary> getPlayers() {
        return gameInformation.getPlayers();
    }

    @GetMapping("/game/battlefield")
    public List<AiGameDtos.PlayerZone> getBattlefield() {
        return gameInformation.getBattlefield();
    }

    @GetMapping("/game/battlefield/token-stacks")
    public List<AiGameDtos.PlayerTokenStacks> getBattlefieldTokenStacks() {
        return gameInformation.getBattlefieldTokenStacks();
    }

    @GetMapping("/game/graveyards")
    public List<AiGameDtos.PlayerZone> getGraveyards() {
        return gameInformation.getGraveyards();
    }

    @GetMapping("/game/command-zones")
    public List<AiGameDtos.PlayerZone> getCommandZones() {
        return gameInformation.getCommandZones();
    }

    @GetMapping("/game/lands")
    public List<AiGameDtos.PlayerZone> getLands() {
        return gameInformation.getLands();
    }

    @GetMapping("/game/exile")
    public List<AiGameDtos.PlayerZone> getPublicExile() {
        return gameInformation.getPublicExile();
    }

    @GetMapping("/game/insights")
    public AiGameDtos.Insights getInsights() {
        return gameInformation.getInsights();
    }

    @GetMapping("/me/hand")
    public AiGameDtos.PrivateCards getHand(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey) {
        return gameInformation.getHand(requireSeat(apiKey));
    }

    @GetMapping("/me/playable-cards")
    public List<AiGameDtos.PlayableCard> getPlayableCards(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey) {
        return gameInformation.getPlayableCards(requireSeat(apiKey));
    }

    @GetMapping("/me/foretold-cards")
    public AiGameDtos.PrivateCards getForetoldCards(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey) {
        return gameInformation.getForetoldCards(requireSeat(apiKey));
    }

    private int requireSeat(String apiKey) {
        return playerSeats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "A valid X-Api-Key header is required."));
    }
}
