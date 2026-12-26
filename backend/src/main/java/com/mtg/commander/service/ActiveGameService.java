package com.mtg.commander.service;

import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.AccessLeaseStatus;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class ActiveGameService {
    private final GameSessionRepository gameSessions;
    private final AccessRequestRepository requests;
    private final AccessLeaseRepository leases;
    private final Clock clock;
    private final ActiveSessionEvents events;
    private final DecisionCopyService decisionCopies;

    public ActiveGameService(GameSessionRepository gameSessions, AccessRequestRepository requests,
                             AccessLeaseRepository leases, Clock clock, ActiveSessionEvents events,
                             DecisionCopyService decisionCopies) {
        this.gameSessions = gameSessions;
        this.requests = requests;
        this.leases = leases;
        this.clock = clock;
        this.events = events;
        this.decisionCopies = decisionCopies;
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

        Instant now = clock.instant();
        Map<Long, Long> previousVersions = new HashMap<>();
        activeSessions.forEach((GameSession active) -> {
            previousVersions.put(active.getId(), active.getVersion());
            active.setActiveGame(false);
            active.setInactiveSince(now);
        });
        gameSessions.flush();
        activeSessions.forEach((GameSession active) ->
                decisionCopies.rebaseHumanInteractions(active, previousVersions.get(active.getId())));
        GameSession target = gameSessions.findByIdForUpdate(session.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game session not found."));
        resumePermissions(target, now);
        long previousVersion = target.getVersion();
        target.setActiveGame(true);
        target.setInteractionRevision(target.getInteractionRevision() + 1);
        target.setInactiveSince(null);
        gameSessions.saveAndFlush(target);
        decisionCopies.rebaseHumanInteractions(target, previousVersion);
        events.changed();
    }

    @Transactional
    public void clearActiveGame() {
        List<GameSession> activeSessions = gameSessions.findAllByActiveGameTrue();
        if (activeSessions.isEmpty()) {
            return;
        }
        Instant now = clock.instant();
        Map<Long, Long> previousVersions = new HashMap<>();
        activeSessions.forEach((GameSession active) -> {
            previousVersions.put(active.getId(), active.getVersion());
            active.setActiveGame(false);
            active.setInactiveSince(now);
        });
        gameSessions.flush();
        activeSessions.forEach((GameSession active) ->
                decisionCopies.rebaseHumanInteractions(active, previousVersions.get(active.getId())));
        events.changed();
    }

    public void interactionsReplaced(GameSession session) {
        long previousVersion = session.getVersion();
        session.setInteractionRevision(session.getInteractionRevision() + 1);
        gameSessions.flush();
        decisionCopies.rebaseHumanInteractions(session, previousVersion);
        if (session.isActiveGame()) {
            events.changed();
        }
    }

    public void validateInteractionKey(GameSession session, String interactionKey) {
        if (interactionKey != null && (!session.isActiveGame() || !interactionKey.equals(ActiveSessionEvents.key(session)))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The active session changed. Reload the game before saving.");
        }
    }

    @Transactional
    public Optional<GameSession> activeGameForUpdate() {
        return gameSessions.findAllByActiveGameTrue().stream()
                .filter(session -> !session.isDefaultTemplate()).findFirst();
    }

    private void resumePermissions(GameSession game, Instant now) {
        Instant pausedAt = game.getInactiveSince();
        if (pausedAt == null || !now.isAfter(pausedAt)) {
            return;
        }
        Duration paused = Duration.between(pausedAt, now);
        requests.findByGameSessionIdAndStatusOrderByCreatedAtAsc(game.getId(), AccessRequestStatus.PENDING)
                .stream().filter(request -> request.getExpiresAt().isAfter(pausedAt))
                .forEach(request -> request.setExpiresAt(request.getExpiresAt().plus(paused)));
        leases.findByGameSessionIdAndStatusOrderByCreatedAtAsc(game.getId(), AccessLeaseStatus.ACTIVE)
                .stream().filter(lease -> lease.getExpiresAt().isAfter(pausedAt))
                .forEach(lease -> lease.setExpiresAt(lease.getExpiresAt().plus(paused)));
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
