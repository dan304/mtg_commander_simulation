package com.mtg.commander.service;

import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class FloatingManaService {
    public record Add(String slotKey, long gameVersion, String interactionKey, int seat, Map<String, Integer> mana) {}
    public record Expiration(String slotKey, long gameVersion, String interactionKey, int seat,
                             Boolean floatingManaExpires) {}
    public record State(String slotKey, String interactionKey, long gameVersion,
                        Map<Integer, Map<String, Integer>> pools, Map<Integer, Boolean> floatingManaExpires,
                        Long messageId) {}
    private final ActiveGameService games;
    private final GameMessageService messages;
    private final ActiveSessionEvents events;
    private final EntityManager entityManager;
    private final Clock clock;

    public FloatingManaService(ActiveGameService games, GameMessageService messages, ActiveSessionEvents events,
                               EntityManager entityManager, Clock clock) {
        this.games = games;
        this.messages = messages;
        this.events = events;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public State current() {
        GameSession game = games.getActiveGame();
        if (game.isDefaultTemplate()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no saved active game.");
        }
        return state(game, null);
    }

    @Transactional
    public State add(Add request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player and mana additions are required.");
        }
        Map<String, Integer> additions;
        try {
            additions = PlayerGameState.normalizeFloatingMana(request.mana());
            if (additions.isEmpty() || additions.values().stream().noneMatch((Integer amount) -> amount > 0)) {
                throw new IllegalArgumentException("Add at least one mana.");
            }
        } catch (IllegalArgumentException | ArithmeticException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
        GameSession game = gameForUpdate(request.slotKey(), request.gameVersion(), request.interactionKey());
        PlayerGameState player = player(game, request.seat());
        Map<String, Integer> combined = new HashMap<>(player.getFloatingMana());
        try {
            additions.forEach((String colour, Integer amount) -> combined.merge(colour, amount, Math::addExact));
        } catch (ArithmeticException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The mana pool would overflow.", exception);
        }
        player.setFloatingMana(combined);
        GameMessage message = messages.information(game, request.seat(),
                "Floating mana added: " + describe(additions) + ". Available floating mana: "
                + describe(combined) + ". No response is required.");
        changed(game);
        return state(game, message.getId());
    }

    @Transactional
    public State setExpiration(Expiration request) {
        if (request == null || request.floatingManaExpires() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player and expiration setting are required.");
        }
        GameSession game = gameForUpdate(request.slotKey(), request.gameVersion(), request.interactionKey());
        player(game, request.seat()).setFloatingManaExpires(request.floatingManaExpires());
        changed(game);
        return state(game, null);
    }

    static void expireAfterTurn(GameSession game, int previousTurn) {
        if (game.getTurnNumber() > previousTurn) {
            game.getPlayers().forEach(PlayerGameState::expireFloatingMana);
        }
    }

    private GameSession gameForUpdate(String slotKey, long version, String interactionKey) {
        GameSession game = games.activeGameForUpdate()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no saved active game."));
        games.validateInteractionKey(game, interactionKey);
        if (game.isDefaultTemplate() || !Objects.equals(game.getSlotKey(), slotKey) || game.getVersion() != version) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game changed. Refresh before updating mana.");
        }
        return game;
    }

    private static PlayerGameState player(GameSession game, int seat) {
        PlayerGameState player = game.getPlayerById(seat);
        if (player == null || seat < 1 || seat > game.getPlayerCount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select a player in the active game.");
        }
        return player;
    }

    private void changed(GameSession game) {
        game.setUpdatedAt(clock.instant());
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        events.changed();
    }

    private static State state(GameSession game, Long messageId) {
        Map<Integer, Map<String, Integer>> pools = new LinkedHashMap<>();
        Map<Integer, Boolean> expiration = new LinkedHashMap<>();
        for (PlayerGameState player : game.getPlayers()) {
            if (player.getPlayerId() <= game.getPlayerCount()) {
                pools.put(player.getPlayerId(), Map.copyOf(player.getFloatingMana()));
                expiration.put(player.getPlayerId(), player.isFloatingManaExpires());
            }
        }
        return new State(game.getSlotKey(), ActiveSessionEvents.key(game), game.getVersion(), pools, expiration, messageId);
    }

    static String describe(Map<String, ? extends Number> mana) {
        String description = mana.entrySet().stream()
                .filter((Map.Entry<String, ? extends Number> entry) -> entry.getValue().longValue() > 0)
                .sorted(Map.Entry.comparingByKey())
                .map((Map.Entry<String, ? extends Number> entry) -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(", "));
        return description.isEmpty() ? "none" : description;
    }
}
