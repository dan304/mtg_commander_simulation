package com.mtg.commander.service;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameActionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ScryActionService {
    private final ActiveGameService activeGames;
    private final GameActionRepository actions;
    private final GameMessageService messages;
    private final EntityManager entityManager;
    private final Clock clock;

    public record AiView(long id, long version, int amount, List<AiGameDtos.PrivateCard> cards,
            List<Long> top, List<Long> bottom, boolean stale) {}

    public ScryActionService(ActiveGameService activeGames, GameActionRepository actions,
            GameMessageService messages, EntityManager entityManager, Clock clock) {
        this.activeGames = activeGames;
        this.actions = actions;
        this.messages = messages;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    @Transactional
    public HumanScryService.View start(HumanScryService.Start request) {
        if (request == null || request.seat() < 1 || request.seat() > 4 || request.libraryIds() == null) {
            throw bad("Choose a player and provide the saved library.");
        }
        GameSession game = activeGames.activeGameForUpdate()
                .orElseThrow(() -> conflict("There is no active game."));
        PlayerGameState player = game.getPlayerById(request.seat());
        if (!Objects.equals(game.getSlotKey(), request.slotKey()) || game.getVersion() != request.gameVersion()
                || player == null || !ids(player.getDeck()).equals(request.libraryIds())) {
            throw conflict("The game or library changed. Reload it before starting a scry.");
        }
        return view(game, player, begin(game, player, request.amount(), request.seat()));
    }

    @Transactional
    public GameAction begin(GameSession game, PlayerGameState player, int amount, int recipientSeat) {
        if (amount < 1 || amount > 999) {
            throw bad("Choose a scry amount between 1 and 999.");
        }
        if (actions.hasPendingScry(game.getId(), player.getPlayerId())) {
            throw conflict("This player already has a scry awaiting a choice.");
        }
        if (player.getDeck().isEmpty()) {
            throw conflict("There are no cards in this player's library.");
        }
        GameMessage prompt = messages.send(game.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.player(recipientSeat),
                "Scry " + amount + " for player " + player.getPlayerId()
                        + ": place every inspected card on top or at the bottom, in your chosen order.", null);
        GameAction action = new GameAction();
        action.setType(GameAction.Type.SCRY);
        action.setState(GameAction.State.LEASED);
        action.setGameSessionId(game.getId());
        action.setPlayerSeat(player.getPlayerId());
        action.setAmount(amount);
        action.setPreviewIds(encode(ids(player.getDeck().subList(0, Math.min(amount, player.getDeck().size())))));
        action.setStackIds(action.getPreviewIds());
        action.setGameMessageId(prompt.getId());
        action.setCreatedAt(clock.instant());
        return actions.saveAndFlush(action);
    }

    public void arrange(PlayerGameState player, GameAction action, HumanScryService.Layout layout) {
        validate(action, layout);
        requirePreview(player, action);
        action.setStackIds(encode(layout.stack()));
        action.setTopIds(encode(layout.top()));
        action.setBottomIds(encode(layout.bottom()));
    }

    public void apply(GameSession game, PlayerGameState player, GameAction action,
            HumanScryService.Layout layout, int responderSeat) {
        arrange(player, action, layout);
        if (!layout.stack().isEmpty()) {
            throw bad("Assign all inspected cards before confirming.");
        }
        Map<Long, GameCardInstance> cards = new HashMap<>();
        player.getDeck().forEach(card -> cards.put(card.getId(), card));
        List<GameCardInstance> reordered = new ArrayList<>();
        layout.top().forEach(id -> reordered.add(cards.get(id)));
        reordered.addAll(player.getDeck().subList(decode(action.getPreviewIds()).size(), player.getDeck().size()));
        layout.bottom().forEach(id -> reordered.add(cards.get(id)));
        if (action.getGameMessageId() == null) {
            GameMessage prompt = messages.send(game.getSlotKey(), GameMessage.Participant.ADMIN,
                    GameMessage.Participant.player(responderSeat), "Scry " + action.getAmount() + ".", null);
            action.setGameMessageId(prompt.getId());
        }
        GameMessage reply = messages.replyToAdminPrompt(game.getSlotKey(), responderSeat,
                "Scry " + action.getAmount() + " completed: " + layout.top().size()
                        + " top, " + layout.bottom().size() + " bottom.",
                action.getGameMessageId());
        action.setResponseMessageId(reply.getId());
        player.getDeck().clear();
        entityManager.flush();
        player.getDeck().addAll(reordered);
        action.setState(GameAction.State.COMPLETED);
    }

    @Transactional
    public GameAction beginLease(GameSession game, PlayerGameState player, int amount, int requesterSeat,
            long leaseId, int use) {
        GameAction action = begin(game, player, amount, requesterSeat);
        action.setLeaseId(leaseId);
        action.setLeaseUse(use);
        actions.flush();
        return action;
    }

    public GameAction leaseAction(long gameId, long leaseId, int use) {
        return actions.findByGameSessionIdAndLeaseIdAndLeaseUse(gameId, leaseId, use)
                .orElseThrow(() -> conflict("The persisted scry preview is missing."));
    }

    public void selectLease(GameSession game, PlayerGameState player, GameAction action, int requesterSeat,
            List<Long> top, List<Long> bottom) {
        arrange(player, action, new HumanScryService.Layout(action.getVersion(), List.of(), top, bottom));
        GameMessage reply = messages.replyToAdminPrompt(game.getSlotKey(), requesterSeat,
                "Scry choice: " + top.size() + " top, " + bottom.size()
                        + " bottom; administrator approval is required.", action.getGameMessageId());
        action.setResponseMessageId(reply.getId());
        action.setState(GameAction.State.RESPONDED);
        actions.flush();
    }

    public void rejectLease(GameSession game, GameAction action, int requesterSeat, String reason,
            List<Long> top, List<Long> bottom) {
        if (action.getState() != GameAction.State.RESPONDED
                || !decode(action.getTopIds()).equals(top) || !decode(action.getBottomIds()).equals(bottom)) {
            throw conflict("The scry choice changed. Review the current choice.");
        }
        action.setState(GameAction.State.TRY_AGAIN);
        action.setResolutionReason(reason);
        messages.send(game.getSlotKey(), GameMessage.Participant.ADMIN, GameMessage.Participant.player(requesterSeat),
                "Scry choice denied: " + reason.substring(0, Math.min(reason.length(), 3500)),
                action.getResponseMessageId());
    }

    public void applyLease(GameSession game, PlayerGameState player, GameAction action,
            int requesterSeat, List<Long> top, List<Long> bottom) {
        if (action.getState() != GameAction.State.RESPONDED
                || !decode(action.getTopIds()).equals(top) || !decode(action.getBottomIds()).equals(bottom)) {
            throw conflict("The scry choice changed. Submit the current choice for approval.");
        }
        apply(game, player, action, new HumanScryService.Layout(action.getVersion(), List.of(), top, bottom),
                requesterSeat);
    }

    @Transactional
    public HumanScryService.Result aiChoice(int seat, long id, long version, List<Long> top, List<Long> bottom) {
        GameSession game = activeGames.activeGameForUpdate()
                .orElseThrow(() -> conflict("There is no active game."));
        GameAction action = actions.pendingScry(id, game.getId(), seat)
                .filter(found -> found.getLeaseId() == null)
                .orElseThrow(() -> conflict("This scry is not available to this player."));
        PlayerGameState player = game.getPlayerById(seat);
        long previousVersion = game.getVersion();
        apply(game, player, action, new HumanScryService.Layout(version, List.of(), top, bottom), seat);
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return new HumanScryService.Result(previousVersion, game.getVersion(), ids(player.getDeck()));
    }

    @Transactional(readOnly = true)
    public List<AiView> aiPending(long gameId, int seat) {
        GameSession game = activeGames.getActiveGame();
        if (game.getId() != gameId) {
            throw conflict("The active game has changed.");
        }
        PlayerGameState player = game.getPlayerById(seat);
        return actions.pendingScries(game.getId(), seat).stream().filter(action -> action.getLeaseId() == null)
                .map(action -> {
                    HumanScryService.View view = view(game, player, action);
                    List<AiGameDtos.PrivateCard> cards = view.stale() ? List.of()
                            : player.getDeck().subList(0, view.cards().size()).stream()
                                .map(card -> new AiGameDtos.PrivateCard(card.getId(), card.getName(), card.getText(),
                                        card.getManaCostString(), card.getTypeLine(),
                                        card.isFaceDown(), card.isForetold())).toList();
                    return new AiView(action.getId(), action.getVersion(), action.getAmount(), cards,
                            view.top(), view.bottom(), view.stale());
                }).toList();
    }

    public static HumanScryService.View view(GameSession game, PlayerGameState player, GameAction action) {
        List<Long> preview = decode(action.getPreviewIds());
        boolean stale = !matchesPreview(player, preview);
        List<HumanScryService.CardView> cards = stale ? List.of()
                : player.getDeck().subList(0, preview.size()).stream()
                    .map(card -> new HumanScryService.CardView(card.getId(), card.getName(),
                            card.getCatalogCard() == null ? null
                                    : CardArtPaths.safeFilename(card.getCatalogCard().getImagePath()))).toList();
        return new HumanScryService.View(action.getId(), game.getSlotKey(), action.getPlayerSeat(),
                action.getAmount(), action.getVersion(), cards, decode(action.getStackIds()),
                decode(action.getTopIds()), decode(action.getBottomIds()), stale);
    }

    private static void validate(GameAction action, HumanScryService.Layout layout) {
        if (layout == null || layout.stack() == null || layout.top() == null || layout.bottom() == null) {
            throw bad("All scry zones are required.");
        }
        if (action.getState() == GameAction.State.COMPLETED || action.getState() == GameAction.State.DISMISSED
                || layout.version() != action.getVersion()) {
            throw conflict("The scry changed in another window. Reload the decision.");
        }
        List<Long> all = new ArrayList<>(layout.stack());
        all.addAll(layout.top());
        all.addAll(layout.bottom());
        List<Long> preview = decode(action.getPreviewIds());
        if (all.stream().anyMatch(Objects::isNull) || all.size() != preview.size()
                || new HashSet<>(all).size() != all.size() || !new HashSet<>(all).equals(new HashSet<>(preview))) {
            throw bad("The scry must contain each inspected card exactly once.");
        }
    }

    private static void requirePreview(PlayerGameState player, GameAction action) {
        if (!matchesPreview(player, decode(action.getPreviewIds()))) {
            throw conflict("The library changed while scry was pending.");
        }
    }

    private static boolean matchesPreview(PlayerGameState player, List<Long> preview) {
        return player.getDeck().size() >= preview.size()
                && ids(player.getDeck().subList(0, preview.size())).equals(preview);
    }

    private static List<Long> ids(List<GameCardInstance> cards) {
        return cards.stream().map(GameCardInstance::getId).toList();
    }

    public static String encode(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public static List<Long> decode(String ids) {
        return ids.isEmpty() ? List.of() : Arrays.stream(ids.split(",")).map(Long::valueOf).toList();
    }

    private static ResponseStatusException bad(String text) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, text);
    }

    private static ResponseStatusException conflict(String text) {
        return new ResponseStatusException(HttpStatus.CONFLICT, text);
    }
}
