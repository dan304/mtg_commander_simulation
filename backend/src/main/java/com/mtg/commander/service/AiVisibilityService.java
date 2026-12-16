package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.AiVisibilityGrant;
import com.mtg.commander.model.AiVisibilityGrantStatus;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AiVisibilityGrantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class AiVisibilityService {
    public static final int MAX_TOP_CARDS = 10;

    private final ActiveGameService activeGameService;
    private final AiVisibilityGrantRepository grants;
    private final Clock clock;
    private final AiMemoryService memory;

    public AiVisibilityService(ActiveGameService activeGameService, AiVisibilityGrantRepository grants, Clock clock,
                               AiMemoryService memory) {
        this.activeGameService = activeGameService;
        this.grants = grants;
        this.clock = clock;
        this.memory = memory;
    }

    public record GrantDefinition(int viewerSeat, int targetSeat, long sourcePermanentInstanceId,
                                  int maxTopCards) {
    }

    public record GrantView(Long id, Long gameSessionId, int viewerSeat, int targetSeat,
                            long sourcePermanentInstanceId, int maxTopCards, String status,
                            Instant createdAt, Instant revokedAt) {
    }

    public record VisibleLibrary(Long grantId, int targetSeat, long sourcePermanentInstanceId,
                                 List<AiGameDtos.PrivateCard> cards) {
    }

    @Transactional
    public GrantView create(GrantDefinition input) {
        requireSeat(input.viewerSeat());
        requireSeat(input.targetSeat());
        if (input.maxTopCards() < 1 || input.maxTopCards() > MAX_TOP_CARDS) {
            throw badRequest("maxTopCards must be between 1 and " + MAX_TOP_CARDS + ".");
        }
        GameSession game = activeGameService.getActiveGame();
        PlayerGameState viewer = requirePlayer(game, input.viewerSeat());
        boolean sourceOnBattlefield = viewer.getBattlefield().stream()
                .anyMatch(card -> card.getId() != null && card.getId() == input.sourcePermanentInstanceId()
                        && !card.isFaceDown());
        if (!sourceOnBattlefield) {
            throw badRequest("The source permanent must be face up on the viewer's battlefield.");
        }
        AiVisibilityGrant grant = new AiVisibilityGrant();
        grant.setGameSessionId(game.getId());
        grant.setViewerSeat(input.viewerSeat());
        grant.setTargetSeat(input.targetSeat());
        grant.setSourcePermanentInstanceId(input.sourcePermanentInstanceId());
        grant.setMaxTopCards(input.maxTopCards());
        grant.setCreatedAt(clock.instant());
        return toView(grants.save(grant));
    }

    @Transactional(readOnly = true)
    public List<GrantView> list() {
        return grants.findByGameSessionIdOrderByCreatedAtDesc(activeGameService.getActiveGame().getId()).stream()
                .map(AiVisibilityService::toView)
                .toList();
    }

    @Transactional
    public GrantView revoke(long grantId) {
        GameSession game = activeGameService.getActiveGame();
        AiVisibilityGrant grant = grants.findById(grantId)
                .filter(found -> found.getGameSessionId().equals(game.getId()))
                .orElseThrow(AiVisibilityService::notFound);
        if (grant.getStatus() != AiVisibilityGrantStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only an active visibility grant can be revoked.");
        }
        grant.setStatus(AiVisibilityGrantStatus.REVOKED);
        grant.setRevokedAt(clock.instant());
        return toView(grant);
    }

    @Transactional
    public void expireSourcesLeavingPlay(GameSession game) {
        grants.findByGameSessionIdAndStatus(game.getId(), AiVisibilityGrantStatus.ACTIVE).stream()
                .filter(grant -> !sourceStillInPlay(game, grant, grant.getViewerSeat()))
                .forEach(grant -> grant.setStatus(AiVisibilityGrantStatus.SOURCE_LEFT_PLAY));
    }

    @Transactional
    public List<VisibleLibrary> getVisibleLibraries(int viewerSeat) {
        requireSeat(viewerSeat);
        GameSession game = activeGameService.getActiveGame();
        List<AiVisibilityGrant> active = grants.findByGameSessionIdAndViewerSeatAndStatusOrderByCreatedAtAsc(
                game.getId(), viewerSeat, AiVisibilityGrantStatus.ACTIVE);
        return active.stream().filter(grant -> sourceStillInPlay(game, grant, viewerSeat))
                .map(grant -> {
            PlayerGameState viewer = requirePlayer(game, viewerSeat);
                    PlayerGameState target = requirePlayer(game, grant.getTargetSeat());
                    List<AiGameDtos.PrivateCard> cards = target.getDeck().stream()
                            .limit(grant.getMaxTopCards())
                            .map(AiVisibilityService::privateCard)
                            .toList();
                    String sourceName = viewer.getBattlefield().stream()
                            .filter(card -> card.getId() != null
                                    && card.getId().equals(grant.getSourcePermanentInstanceId()))
                            .map(GameCardInstance::getName)
                            .findFirst()
                            .orElseThrow(AiVisibilityService::notFound);
                    memory.recordObservation(game, viewerSeat, grant.getTargetSeat(), sourceName, "LIBRARY", cards);
                    return new VisibleLibrary(grant.getId(), grant.getTargetSeat(),
                            grant.getSourcePermanentInstanceId(), cards);
                }).toList();
    }

    private boolean sourceStillInPlay(GameSession game, AiVisibilityGrant grant, int viewerSeat) {
        PlayerGameState viewer = requirePlayer(game, viewerSeat);
        boolean present = viewer.getBattlefield().stream()
                .anyMatch(card -> card.getId() != null
                        && card.getId().equals(grant.getSourcePermanentInstanceId()) && !card.isFaceDown());
        if (!present) {
            grant.setStatus(AiVisibilityGrantStatus.SOURCE_LEFT_PLAY);
        }
        return present;
    }

    private static AiGameDtos.PrivateCard privateCard(GameCardInstance card) {
        return new AiGameDtos.PrivateCard(card.getId(), card.getName(), card.getText(), card.getManaCostString(),
                card.getTypeLine(), card.isFaceDown(), card.isForetold());
    }

    private static PlayerGameState requirePlayer(GameSession game, int seat) {
        return game.getPlayers().stream().filter(player -> player.getPlayerId() == seat).findFirst()
                .orElseThrow(AiVisibilityService::notFound);
    }

    private static void requireSeat(int seat) {
        if (seat < 1 || seat > 4) {
            throw badRequest("Seat must be between 1 and 4.");
        }
    }

    private static GrantView toView(AiVisibilityGrant grant) {
        return new GrantView(grant.getId(), grant.getGameSessionId(), grant.getViewerSeat(), grant.getTargetSeat(),
                grant.getSourcePermanentInstanceId(), grant.getMaxTopCards(), grant.getStatus().name(),
                grant.getCreatedAt(), grant.getRevokedAt());
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Visibility grant or seat not found.");
    }
}
