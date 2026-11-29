package com.mtg.commander.service;

import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameSessionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class ActiveGameService {
    private final GameSessionRepository gameSessions;

    public ActiveGameService(GameSessionRepository gameSessions) {
        this.gameSessions = gameSessions;
    }

    @Transactional
    public void activate(GameSession session) {
        if (session.isDefaultTemplate()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The default template cannot be the active game.");
        }

        List<GameSession> activeSessions = gameSessions.findAllByActiveGameTrue();
        if (activeSessions.size() == 1
                && Objects.equals(activeSessions.get(0).getId(), session.getId())) {
            return;
        }

        activeSessions.forEach(active -> active.setActiveGame(false));
        gameSessions.flush();
        session.setActiveGame(true);
        gameSessions.saveAndFlush(session);
    }

    @Transactional
    public void clearActiveGame() {
        List<GameSession> activeSessions = gameSessions.findAllByActiveGameTrue();
        if (activeSessions.isEmpty()) {
            return;
        }
        activeSessions.forEach(active -> active.setActiveGame(false));
        gameSessions.flush();
    }

    @Transactional(readOnly = true)
    public GameSession getActiveGame() {
        return gameSessions.findByActiveGameTrue()
                .filter(session -> !session.isDefaultTemplate())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no active game."));
    }

    @Transactional
    public GameSession setPlannedPlay(Object plannedPlay) {
        GameSession session = getActiveGame();
        try {
            session.setPlannedPlayJson(new ObjectMapper().writeValueAsString(plannedPlay));
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not serialize planned play.");
        }
        if (plannedPlay instanceof com.mtg.commander.dto.AiGameDtos.PlannedPlay plan) {
            if (plan.status() == null || !List.of("PENDING", "CONFIRMED", "INVALIDATED").contains(plan.status())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid planned-play status.");
            }
            if (plan.turnNumber() < 1 || plan.playerSeatId() < 1 || plan.playerSeatId() > 4) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid planned-play turn or seat.");
            }
            if (plan.turnNumber() != session.getTurnNumber()
                    || plan.playerSeatId() != (session.getCurrentPlayer() == null ? -1 : session.getCurrentPlayer().getPlayerId())
                    || plan.gameVersion() != session.getVersion()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "The planned play is stale for the active game.");
            }
            session.setPlannedPlayStatus(plan.status());
        }
        return gameSessions.saveAndFlush(session);
    }
}
