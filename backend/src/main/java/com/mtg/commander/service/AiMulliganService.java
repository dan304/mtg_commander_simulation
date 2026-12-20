package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.PendingScryRepository;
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
import java.util.stream.Collectors;

@Service
public class AiMulliganService {
    private final ActiveGameService activeGames;
    private final EntityManager entityManager;
    private final PendingScryRepository pendingScries;

    public AiMulliganService(ActiveGameService activeGames, EntityManager entityManager,
            PendingScryRepository pendingScries) {
        this.activeGames = activeGames;
        this.entityManager = entityManager;
        this.pendingScries = pendingScries;
    }

    public record ChoiceCard(long id, String name) {}
    public record Status(int seat, String status, int mulliganCount, int cardsToBottom,
                         List<ChoiceCard> selectedCards) {
        public Status(int seat, String status, int mulliganCount, int cardsToBottom) {
            this(seat, status, mulliganCount, cardsToBottom, List.of());
        }
    }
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
        if ("BOTTOM_PENDING".equals(player.getMulliganStatus())) {
            if (approve) {
                requireLibraryUnlocked(game, seat);
                List<GameCardInstance> chosen = validateStoredChoice(player);
                player.getHand().removeAll(chosen);
                player.getDeck().addAll(chosen);
                player.setMulliganKept(true);
                player.setMulliganStatus("NONE");
                bumpVersion(game);
            } else {
                player.setMulliganStatus("BOTTOM_DENIED");
            }
            player.setMulliganChoice(null);
        } else if ("PENDING".equals(player.getMulliganStatus())) {
            player.setMulliganStatus(approve ? "APPROVED" : "DENIED");
        } else {
            throw conflict("There is no pending mulligan request or bottom-card choice for this seat.");
        }
        return status(game, player);
    }

    @Transactional
    public Result requestOrDraw(int seat) {
        GameSession game = lockGame();
        requireOpen(game);
        PlayerGameState player = player(game, seat);
        if (player.isMulliganKept() || player.getMulliganCount() >= 9) {
            throw conflict("This player cannot mulligan again.");
        }
        if ("BOTTOM_PENDING".equals(player.getMulliganStatus())) {
            throw conflict("The bottom-card choice is awaiting administrator review.");
        }
        if (player.getHand().size() != 7 || player.getDeck().size() < 7) {
            throw conflict("A mulligan requires a seven-card hand and at least seven other cards in the library.");
        }
        if ("APPROVED".equals(player.getMulliganStatus())) {
            requireLibraryUnlocked(game, seat);
            player.getDeck().addAll(player.getHand());
            player.getHand().clear();
            for (int i = 0; i < 7; i++) {
                player.getHand().add(player.getDeck().remove(0));
            }

            Collections.shuffle(player.getDeck());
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
        int required = Math.max(0, player.getMulliganCount() - 2);
        if (player.isMulliganKept() || "BOTTOM_PENDING".equals(player.getMulliganStatus())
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
        player.setMulliganChoice(encodeIds(player.getHand()) + "|" + encodeIds(chosen));
        player.setMulliganStatus("BOTTOM_PENDING");
        return new Result(status(game, player), List.of(), game.getVersion());
    }

    private GameSession lockGame() {
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || game.isDefaultTemplate()) {
            throw conflict("The active game changed.");
        }
        return game;
    }

    private void requireLibraryUnlocked(GameSession game, int seat) {
        if (pendingScries.existsByGameSessionIdAndPlayerSeatAndCompletedFalse(game.getId(), seat)) {
            throw conflict("The library cannot change while this player has a pending scry.");
        }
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
        int toBottom = player.isMulliganKept() ? 0 : Math.max(0, player.getMulliganCount() - 2);
        List<ChoiceCard> selected = List.of();
        if ("BOTTOM_PENDING".equals(state)) {
            selected = choiceIds(player).stream().map(id -> new ChoiceCard(id, player.getHand().stream()
                    .filter(card -> id.equals(card.getId())).map(GameCardInstance::getName).findFirst()
                    .orElse("(card no longer in hand)"))).toList();
        }
        return new Status(player.getPlayerId(), state, player.getMulliganCount(), toBottom, selected);
    }

    private static String encodeIds(List<GameCardInstance> cards) {
        return cards.stream().map(card -> Long.toString(card.getId())).collect(Collectors.joining(","));
    }

    private static List<Long> choiceIds(PlayerGameState player) {
        String stored = player.getMulliganChoice();
        if (stored == null || !stored.contains("|")) {
            throw new IllegalStateException("The saved mulligan choice is invalid.");
        }
        String choices = stored.substring(stored.indexOf('|') + 1);
        if (choices.isEmpty()) {
            return List.of();
        }
        try {
            return java.util.Arrays.stream(choices.split(",", -1)).map(Long::valueOf).toList();
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("The saved mulligan choice is invalid.", exception);
        }
    }

    private static List<GameCardInstance> validateStoredChoice(PlayerGameState player) {
        String stored = player.getMulliganChoice();
        List<Long> ids = choiceIds(player);
        if (!stored.substring(0, stored.indexOf('|')).equals(encodeIds(player.getHand()))
                || ids.size() != Math.max(0, player.getMulliganCount() - 2)
                || new HashSet<>(ids).size() != ids.size()) {
            throw conflict("The mulligan hand or choice has changed; reject it and submit a new choice.");
        }
        List<GameCardInstance> chosen = new ArrayList<>();
        for (Long id : ids) {
            chosen.add(player.getHand().stream().filter(card -> id.equals(card.getId())).findFirst()
                    .orElseThrow(() -> conflict("A selected card is no longer in the mulligan hand.")));
        }
        return chosen;
    }

    private static AiGameDtos.PrivateCard privateCard(GameCardInstance card) {
        return new AiGameDtos.PrivateCard(card.getId(), card.getName(), card.getText(), card.getManaCostString(),
                card.getTypeLine(), card.isFaceDown(), card.isForetold());
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
