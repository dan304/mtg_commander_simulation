package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

@Service
public class AiMulliganService {
    private final ActiveGameService activeGames;
    private final EntityManager entityManager;

    public AiMulliganService(ActiveGameService activeGames, EntityManager entityManager) {
        this.activeGames = activeGames;
        this.entityManager = entityManager;
    }

    public record Status(int seat, String status, int mulliganCount, int cardsToBottom) {}
    public record Result(Status request, List<AiGameDtos.PrivateCard> cards, long gameVersion) {}

    @Transactional(readOnly = true)
    public Status status(int seat) {
        GameSession game = activeGames.getActiveGame();
        return status(game, player(game, seat));
    }

    @Transactional(readOnly = true)
    public List<Status> list() {
        GameSession game = activeGames.getActiveGame();
        return game.getPlayers().stream().map(player -> status(game, player)).toList();
    }

    @Transactional
    public Status decide(int seat, boolean approve) {
        GameSession game = lockGame();
        requireOpen(game);
        PlayerGameState player = player(game, seat);
        if (!"PENDING".equals(player.getMulliganStatus())) {
            throw conflict("There is no pending mulligan request for this seat.");
        }
        player.setMulliganStatus(approve ? "APPROVED" : "DENIED");
        return status(game, player);
    }

    @Transactional
    public Result requestOrDraw(int seat) {
        GameSession game = lockGame();
        requireOpen(game);
        PlayerGameState player = player(game, seat);
        if (player.isMulliganKept() || player.getMulliganCount() >= 8) {
            throw conflict("This player cannot mulligan again.");
        }
        if (player.getHand().size() != 7 || player.getHand().size() + player.getDeck().size() < 7) {
            throw conflict("A mulligan requires a seven-card hand and at least seven cards in hand and library.");
        }
        if ("APPROVED".equals(player.getMulliganStatus())) {
            player.getDeck().addAll(player.getHand());
            player.getHand().clear();
            Collections.shuffle(player.getDeck());
            for (int i = 0; i < 7; i++) {
                player.getHand().add(player.getDeck().remove(0));
            }
            player.setMulliganCount(player.getMulliganCount() + 1);
            player.setMulliganStatus("NONE");
            bumpVersion(game);
            return new Result(status(game, player), player.getHand().stream().map(AiMulliganService::privateCard).toList(),
                    game.getVersion());
        }
        if (!"PENDING".equals(player.getMulliganStatus())) {
            player.setMulliganStatus("PENDING");
        }
        return new Result(status(game, player), List.of(), game.getVersion());
    }

    @Transactional
    public Result bottom(int seat, List<Long> cardIds) {
        GameSession game = lockGame();
        requireOpen(game);
        PlayerGameState player = player(game, seat);
        int required = player.getMulliganCount() - 1;
        if (required < 1 || player.isMulliganKept()
                || "PENDING".equals(player.getMulliganStatus()) || "APPROVED".equals(player.getMulliganStatus())
                || player.getHand().size() != 7) {
            throw conflict("There is no mulligan hand awaiting a bottom-card selection.");
        }
        if (cardIds == null || cardIds.size() != required || cardIds.stream().anyMatch(java.util.Objects::isNull)
                || new HashSet<>(cardIds).size() != required) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select exactly " + required + " distinct card IDs.");
        }
        List<GameCardInstance> chosen = new ArrayList<>();
        for (Long id : cardIds) {
            chosen.add(player.getHand().stream().filter(card -> id.equals(card.getId())).findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Every selected card must be in your hand.")));
        }
        player.getHand().removeAll(chosen);
        player.getDeck().addAll(chosen);
        player.setMulliganKept(true);
        player.setMulliganStatus("NONE");
        bumpVersion(game);
        return new Result(status(game, player), player.getHand().stream().map(AiMulliganService::privateCard).toList(),
                game.getVersion());
    }

    private GameSession lockGame() {
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || game.isDefaultTemplate()) {
            throw conflict("The active game changed.");
        }
        return game;
    }

    private void bumpVersion(GameSession game) {
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
    }

    private static void requireOpen(GameSession game) {
        if (game.isMulliganClosed() || game.getTurnNumber() >= 2) {
            throw conflict("Mulligans are closed from turn 2.");
        }
    }

    private static PlayerGameState player(GameSession game, int seat) {
        return game.getPlayers().stream().filter(player -> player.getPlayerId() == seat).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seat is not in the active game."));
    }

    private static Status status(GameSession game, PlayerGameState player) {
        String state = game.isMulliganClosed() || game.getTurnNumber() >= 2 ? "CLOSED" : player.getMulliganStatus();
        int toBottom = player.isMulliganKept() ? 0 : Math.max(0, player.getMulliganCount() - 1);
        return new Status(player.getPlayerId(), state, player.getMulliganCount(), toBottom);
    }

    private static AiGameDtos.PrivateCard privateCard(GameCardInstance card) {
        return new AiGameDtos.PrivateCard(card.getId(), card.getName(), card.getText(), card.getManaCostString(),
                card.getTypeLine(), card.isFaceDown(), card.isForetold());
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
