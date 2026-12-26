package com.mtg.commander.service;

import com.mtg.commander.dto.OrchestratorDtos.RecentEvent;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PublicGameEvent;
import com.mtg.commander.repository.PublicGameEventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

@Service
public class PublicGameEventService {
    private static final int LIMIT = 20;
    private final PublicGameEventRepository events;
    private final ActiveGameService activeGames;
    private final Clock clock;
    private final ActiveSessionEvents sessionEvents;

    public PublicGameEventService(PublicGameEventRepository events, ActiveGameService activeGames, Clock clock,
            ActiveSessionEvents sessionEvents) {
        this.events = events;
        this.activeGames = activeGames;
        this.clock = clock;
        this.sessionEvents = sessionEvents;
    }

    @Transactional(readOnly = true)
    public List<RecentEvent> recent(Long gameId) {
        List<RecentEvent> result = new ArrayList<>(events.findByGameSessionIdOrderByIdDesc(gameId,
                PageRequest.of(0, LIMIT)).stream().map(event -> new RecentEvent(event.getDescription(),
                        event.getCreatedAt().toString(), event.getTurnNumber(), event.getPhase(), event.getSource())).toList());
        Collections.reverse(result);
        return result;
    }

    @Transactional(readOnly = true)
    public List<RecentEvent> recentForActiveGame(String slotKey) {
        return recent(requireActive(slotKey).getId());
    }

    @Transactional
    public void addManual(String slotKey, String description) {
        if (description == null || description.isBlank() || description.trim().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Public event must contain 1 to 1000 characters.");
        }
        record(requireActive(slotKey), "ADMIN", description.trim());
    }

    @Transactional
    public void recordAutomatic(GameSession game, String description) {
        record(game, "AUTOMATIC", description);
    }

    private GameSession requireActive(String slotKey) {
        GameSession game = activeGames.getActiveGame();
        if (slotKey == null || !slotKey.equals(game.getSlotKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game changed. Refresh and retry.");
        }
        return game;
    }

    private void record(GameSession game, String source, String description) {
        PublicGameEvent event = new PublicGameEvent();
        event.setGameSessionId(game.getId());
        event.setTurnNumber(game.getTurnNumber());
        event.setPhase(game.getCurrentPhase());
        event.setSource(source);
        event.setDescription(description);
        event.setCreatedAt(clock.instant());
        events.save(event);
        sessionEvents.changed();
    }
}
