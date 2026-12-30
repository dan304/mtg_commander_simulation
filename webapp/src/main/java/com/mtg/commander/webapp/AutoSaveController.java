package com.mtg.commander.webapp;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.service.AutoSaveService;
import com.mtg.commander.service.GameStateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game/auto-save")
@CrossOrigin(origins = "http://localhost:4201")
public class AutoSaveController {
    private static final Logger LOG = LoggerFactory.getLogger(AutoSaveController.class);

    private final AutoSaveService autoSave;
    private final GameStateService gameStates;
    private final SeatAccessService seatAccess;

    public AutoSaveController(AutoSaveService autoSave, GameStateService gameStates, SeatAccessService seatAccess) {
        this.autoSave = autoSave;
        this.gameStates = gameStates;
        this.seatAccess = seatAccess;
    }

    public record Heartbeat(GameStateDto board) {}

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void heartbeat(@RequestParam String client, @RequestBody Heartbeat heartbeat) {
        autoSave.heartbeat(client, permittedBoard(heartbeat.board()));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void stop(@RequestParam String client) {
        autoSave.stop(client);
    }

    /** A player only sees their own hidden zones, so other seats are taken from the server. */
    private GameStateDto permittedBoard(GameStateDto board) {
        if (board == null || board.slotKey() == null || board.players() == null) {
            return null;
        }
        try {
            // Checked first because loadForSave reloads the default template as a side effect.
            boolean active = gameStates.listSlots().stream().anyMatch(slot -> slot.activeGame()
                    && !slot.defaultTemplate() && slot.slotKey().equals(board.slotKey()));
            if (!active) {
                return null;
            }
            seatAccess.authorizeMutation("auto save the game");
            return seatAccess.mergeSeatSave(gameStates.loadForSave(board.slotKey()), board);
        } catch (RuntimeException exception) {
            LOG.debug("Ignoring the unsaved browser board for auto save.", exception);
            return null;
        }
    }
}
