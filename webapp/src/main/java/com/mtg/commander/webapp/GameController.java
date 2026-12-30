package com.mtg.commander.webapp;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.GameSessionDto;
import com.mtg.commander.dto.NewSaveRequest;
import com.mtg.commander.dto.PlayerGameStateDto;
import com.mtg.commander.service.AutoSaveService;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.GameSnapshotService;
import com.mtg.commander.service.PlayerGameStateService;
import com.mtg.commander.dto.BattlefieldFeatureDtos;
import com.mtg.commander.service.BattlefieldFeatureService;
import com.mtg.commander.service.PlayableCardEstimateService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:4201")
public class GameController {
    private final GameStateService gameStateService;
    private final GameSnapshotService gameSnapshotService;
    private final PlayerGameStateService playerGameStates;
    private final BattlefieldFeatureService battlefieldFeatures;
    private final SeatAccessService seatAccess;
    private final AutoSaveService autoSave;

    public GameController(GameStateService gameStateService, GameSnapshotService gameSnapshotService,
            PlayerGameStateService playerGameStates, BattlefieldFeatureService battlefieldFeatures,
            SeatAccessService seatAccess, AutoSaveService autoSave) {
        this.gameStateService = gameStateService;
        this.gameSnapshotService = gameSnapshotService;
        this.playerGameStates = playerGameStates;
        this.battlefieldFeatures = battlefieldFeatures;
        this.seatAccess = seatAccess;
        this.autoSave = autoSave;
    }

    @GetMapping("/slots")
    public List<GameSessionDto> getSaveSlots() {
        return gameStateService.listSlots();
    }

    @GetMapping("/{slot}")
    public GameStateDto loadGame(@PathVariable String slot) {
        return seatAccess.projectGameState(gameStateService.load(autoSave.restore(slot)));
    }

    @GetMapping("/active-state")
    public GameStateDto activeState(@RequestParam String interactionKey) {
        return seatAccess.projectGameState(gameStateService.activeState(interactionKey));
    }

    @PostMapping("/playable-card-indices")
    public List<Integer> getPlayableCardIndices(@RequestBody GameStateDto state) {
        return getPlayableCardHints(state).handIndexes();
    }

    @PostMapping("/playable-card-hints")
    public PlayableCardEstimateService.PlayableHints getPlayableCardHints(@RequestBody GameStateDto state) {
        if (state == null || state.currentPlayerId() == null || state.players() == null) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Game state with a current player is required.");
        }
        int currentPlayerId = state.currentPlayerId();
        GameStateDto.PlayerStateDto currentPlayer = state.players().stream()
                .filter(player -> player != null && player.playerId() == currentPlayerId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST,
                        "The current player is missing from the game state."));
        seatAccess.authorizeSeat(currentPlayerId, "view playable card hints");
        if (!currentPlayer.humanPlayer()) {
            return new PlayableCardEstimateService.PlayableHints(List.of(), false, null, null);
        }
        return PlayableCardEstimateService.getPlayableHints(state, currentPlayerId, false, true);
    }

    @PostMapping("/saves")
    public GameStateDto createSave(@RequestBody NewSaveRequest request) {
        seatAccess.authorizeMutation("create a save");
        if (request == null || request.state() == null) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Save request is required.");
        }
        GameStateDto original = gameStateService.loadForSave(request.state().slotKey());
        GameStateDto state = seatAccess.mergeSeatSave(original, request.state());
        return seatAccess.projectGameState(gameStateService.createSave(request.title(), state));
    }

    @PutMapping("/latest")
    public GameStateDto saveLatest(@RequestBody GameStateDto state) {
        seatAccess.authorizeMutation("save the latest game");
        if (state == null) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Game state is required.");
        }
        GameStateDto original = gameStateService.loadForSave(state.slotKey());
        GameStateDto merged = seatAccess.mergeSeatSave(original, state);
        return seatAccess.projectGameState(gameStateService.saveLatest(merged));
    }

    @PutMapping("/{slot}")
    public GameStateDto saveGame(@PathVariable String slot, @RequestBody GameStateDto state) {
        seatAccess.authorizeMutation("save the game");
        if (state == null) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Game state is required.");
        }
        GameStateDto original = gameStateService.loadForSave(slot);
        GameStateDto merged = seatAccess.mergeSeatSave(original, state);
        return seatAccess.projectGameState(gameStateService.save(slot, merged));
    }

    @PostMapping("/{sourceSlot}/snapshots/{targetSlot}")
    public GameStateDto createSnapshot(@PathVariable String sourceSlot, @PathVariable String targetSlot) {
        seatAccess.authorizeAdminMutation("create a snapshot");
        return seatAccess.projectGameState(gameSnapshotService.createSnapshot(sourceSlot, targetSlot));
    }

    @GetMapping("/{slot}/player-states")
    public List<PlayerGameStateDto> getPlayerStates(@PathVariable String slot) {
        GameStateDto projected = seatAccess.projectGameState(gameStateService.load(autoSave.restore(slot)));
        return playerGameStates.findBySlot(projected.slotKey()).stream()
                .map(state -> projected.players().stream()
                        .filter(player -> player.playerId() == state.player().playerId())
                        .findFirst()
                        .map(player -> new PlayerGameStateDto(state.id(), state.playerId(),
                                state.slotKey(), state.version(), state.preparedDeckId(), player))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @PostMapping("/{slot}/tokens")
    public GameStateDto createTokens(@PathVariable String slot,
            @RequestBody BattlefieldFeatureDtos.CreateTokenRequest request) {
        if (request == null) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Token request is required.");
        }
        seatAccess.authorizeSeat(request.playerSeatId(), "create tokens");
        battlefieldFeatures.createTokens(slot, request);
        return seatAccess.projectGameState(gameStateService.load(slot));
    }

    @PostMapping("/{slot}/battlefield/stacks/action")
    public BattlefieldFeatureDtos.StackActionResult actOnStack(@PathVariable String slot,
            @RequestBody BattlefieldFeatureDtos.StackActionRequest request) {
        if (request == null) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Stack action is required.");
        }
        // This adds counters without a shared action, so only a logged-in administrator may use it.
        if (request.action() != null && "ADD_COUNTER".equalsIgnoreCase(request.action().trim())) {
            seatAccess.authorizeAdminMutation("add counters to a token stack");
        }
        seatAccess.authorizeCardInstance(slot, request.sourceInstanceId(), "act on the battlefield");
        return battlefieldFeatures.actOnStack(slot, request);
    }

    @DeleteMapping("/{slot}")
    public void deleteSaveSlot(@PathVariable String slot) {
        seatAccess.authorizeAdminMutation("delete a save");
        if (!autoSave.delete(slot)) {
            gameStateService.deleteSlot(slot);
        }
    }
}
