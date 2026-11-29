package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.PlayerGameStateDto;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.repository.PlayerGameStateRepository;
import com.mtg.commander.repository.PlayerRepository;
import com.mtg.commander.repository.PreparedDeckRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class PlayerGameStateService {
    private final PlayerGameStateRepository states;
    private final PlayerRepository players;
    private final PreparedDeckRepository decks;
    private final GameStateService gameStates;

    public PlayerGameStateService(PlayerGameStateRepository states, PlayerRepository players,
            PreparedDeckRepository decks, GameStateService gameStates) {
        this.states = states;
        this.players = players;
        this.decks = decks;
        this.gameStates = gameStates;
    }

    @Transactional(readOnly = true)
    public List<PlayerGameStateDto> findByPlayer(Long playerId) {
        if (!players.existsById(playerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found: " + playerId);
        }
        return states.findByPlayer_IdOrderById(playerId).stream().map(this::toDto).toList();
    }

    @Transactional
    public List<PlayerGameStateDto> findBySlot(String requestedSlot) {
        GameStateDto game = gameStates.load(requestedSlot);
        return states.findByGameSession_SlotKeyOrderBySeat(game.slotKey()).stream()
                .map(state -> toDto(state, game)).toList();
    }

    @Transactional(readOnly = true)
    public PlayerGameStateDto load(Long id) {
        return toDto(findState(id));
    }

    @Transactional
    public PlayerGameStateDto save(Long id, PlayerGameStateDto request) {
        PlayerGameState state = findState(id);
        if (request == null || request.player() == null
                || !Objects.equals(id, request.id())
                || !Objects.equals(state.getPlayer().getId(), request.playerId())
                || !Objects.equals(state.getGameSession().getSlotKey(), request.slotKey())
                || state.getPlayerId() != request.player().playerId()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Player state identity, slot and seat must match the saved state.");
        }
        PreparedDeck deck = request.preparedDeckId() == null ? null
                : decks.findById(request.preparedDeckId()).orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prepared deck not found."));
        GameStateDto game = gameStates.load(request.slotKey());
        List<GameStateDto.PlayerStateDto> updatedPlayers = new ArrayList<>(game.players());
        boolean found = false;
        for (int i = 0; i < updatedPlayers.size(); i++) {
            if (updatedPlayers.get(i).playerId() == state.getPlayerId()) {
                updatedPlayers.set(i, request.player());
                found = true;
                break;
            }
        }
        if (!found) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Player state is not in its game.");
        }
        GameStateDto saved = gameStates.save(request.slotKey(), new GameStateDto(game.slotKey(),
                game.turnNumber(), game.currentPhase(), game.currentPlayerId(), request.version(), updatedPlayers,
                game.rules()));
        state.setPreparedDeck(deck);
        return toDto(state, saved);
    }

    private PlayerGameState findState(Long id) {
        return states.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Player state not found: " + id));
    }

    private PlayerGameStateDto toDto(PlayerGameState state) {
        return toDto(state, gameStates.load(state.getGameSession().getSlotKey()));
    }

    private PlayerGameStateDto toDto(PlayerGameState state, GameStateDto game) {
        GameStateDto.PlayerStateDto player = game.players().stream()
                .filter(item -> item.playerId() == state.getPlayerId())
                .findFirst().orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.CONFLICT, "Player state is not in its game."));
        return new PlayerGameStateDto(state.getId(), state.getPlayer().getId(),
                game.slotKey(), game.version(),
                state.getPreparedDeck() == null ? null : state.getPreparedDeck().getId(), player);
    }
}
