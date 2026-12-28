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
public class ScryActionService extends GameActionService {
    public record AiView(long id, long version, int amount, List<AiGameDtos.PrivateCard> cards,
            List<Long> top, List<Long> bottom, List<Long> graveyard, boolean stale) {}

    public ScryActionService(ActiveGameService activeGames, GameActionRepository actions,
            GameMessageService messages, EntityManager entityManager, Clock clock) {
        super(activeGames, actions, messages, entityManager, clock);
    }

    @Transactional
    public HumanScryService.View start(HumanScryService.Start request) {
        return start(request, GameAction.Type.SCRY);
    }

    @Transactional
    public HumanScryService.View start(HumanScryService.Start request, GameAction.Type type) {
        requireLibraryType(type);
        if (request == null || request.seat() < 1 || request.seat() > 4 || request.libraryIds() == null) {
            throw bad("Choose a player and provide the saved library.");
        }
        GameSession game = activeGameForUpdate("There is no active game.");
        PlayerGameState player = requirePlayer(game, request.seat(), "The player is not in this game.");
        if (!Objects.equals(game.getSlotKey(), request.slotKey()) || game.getVersion() != request.gameVersion()
                || !ids(player.getDeck()).equals(request.libraryIds())) {
            throw conflict("The game or library changed. Reload it before starting " + name(type) + ".");
        }
        return view(game, player, begin(game, player, request.amount(), request.seat(), type));
    }

    @Transactional
    public GameAction begin(GameSession game, PlayerGameState player, int amount, int recipientSeat) {
        return begin(game, player, amount, recipientSeat, GameAction.Type.SCRY);
    }

    @Transactional
    public GameAction begin(GameSession game, PlayerGameState player, int amount, int recipientSeat,
            GameAction.Type type) {
        requireLibraryType(type);
        if (amount < 1 || amount > 999) {
            throw bad("Choose a " + name(type) + " amount between 1 and 999.");
        }
        requireNoPendingLibraryAction(game, player.getPlayerId(),
                "This player already has a scry or surveil awaiting a choice.");
        if (player.getDeck().isEmpty()) {
            throw conflict("There are no cards in this player's library.");
        }
        GameMessage prompt = sendActionMessage(game, recipientSeat,
                name(type) + " " + amount + " for player " + player.getPlayerId()
                        + ": place every inspected card on top or "
                        + (type == GameAction.Type.SURVEIL ? "in the graveyard" : "at the bottom")
                        + ", in your chosen order.");
        return createAction(game, player, type, GameAction.State.LEASED, amount, action -> {
            action.setPreviewIds(encode(ids(player.getDeck().subList(0,
                    Math.min(amount, player.getDeck().size())))));
            action.setStackIds(action.getPreviewIds());
            action.setGameMessageId(prompt.getId());
        });
    }

    public void arrange(PlayerGameState player, GameAction action, HumanScryService.Layout layout) {
        validate(action, layout);
        requirePreview(player, action);
        action.setStackIds(encode(layout.stack()));
        action.setTopIds(encode(layout.top()));
        action.setBottomIds(encode(layout.bottom()));
        action.setGraveyardIds(encode(layout.graveyard()));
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
            GameMessage prompt = sendActionMessage(game, responderSeat,
                    name(action.getType()) + " " + action.getAmount() + ".");
            action.setGameMessageId(prompt.getId());
        }
        GameMessage reply = replyToActionMessage(game.getSlotKey(), responderSeat,
                name(action.getType()) + " " + action.getAmount() + " completed: " + layout.top().size()
                        + " top, " + other(action).size() + " " + destination(action) + ".",
                action.getGameMessageId());
        action.setResponseMessageId(reply.getId());
        player.getDeck().clear();
        entityManager.flush();
        player.getDeck().addAll(reordered);
        layout.graveyard().forEach(id -> player.getGraveyard().add(cards.get(id)));
        action.setState(GameAction.State.COMPLETED);
    }

    @Transactional
    public GameAction beginLease(GameSession game, PlayerGameState player, int amount, int requesterSeat,
            long leaseId, int use) {
        return beginLease(game, player, amount, requesterSeat, leaseId, use, GameAction.Type.SCRY);
    }

    @Transactional
    public GameAction beginLease(GameSession game, PlayerGameState player, int amount, int requesterSeat,
            long leaseId, int use, GameAction.Type type) {
        GameAction action = begin(game, player, amount, requesterSeat, type);
        action.setLeaseId(leaseId);
        action.setLeaseUse(use);
        actions.flush();
        return action;
    }

    public GameAction leaseAction(long gameId, long leaseId, int use) {
        return actions.findByGameSessionIdAndLeaseIdAndLeaseUse(gameId, leaseId, use)
                .orElseThrow(() -> conflict("The persisted library action preview is missing."));
    }

    public void selectLease(GameSession game, PlayerGameState player, GameAction action, int requesterSeat,
            List<Long> top, List<Long> bottom) {
        arrange(player, action, layout(action, action.getVersion(), top, bottom));
        GameMessage reply = replyToActionMessage(game.getSlotKey(), requesterSeat,
                name(action.getType()) + " choice: " + top.size() + " top, " + bottom.size()
                        + " " + destination(action) + "; administrator approval is required.", action.getGameMessageId());
        action.setResponseMessageId(reply.getId());
        action.setState(GameAction.State.RESPONDED);
        actions.flush();
    }

    public void rejectLease(GameSession game, GameAction action, int requesterSeat, String reason,
            List<Long> top, List<Long> bottom) {
        if (action.getState() != GameAction.State.RESPONDED
                || !decode(action.getTopIds()).equals(top) || !other(action).equals(bottom)) {
            throw conflict("The " + name(action.getType()) + " choice changed. Review the current choice.");
        }
        action.setState(GameAction.State.TRY_AGAIN);
        action.setResolutionReason(reason);
        sendActionMessage(game.getSlotKey(), requesterSeat,
                name(action.getType()) + " choice denied: " + reason.substring(0, Math.min(reason.length(), 3500)),
                action.getResponseMessageId());
    }

    public void applyLease(GameSession game, PlayerGameState player, GameAction action,
            int requesterSeat, List<Long> top, List<Long> bottom) {
        if (action.getState() != GameAction.State.RESPONDED
                || !decode(action.getTopIds()).equals(top) || !other(action).equals(bottom)) {
            throw conflict("The " + name(action.getType()) + " choice changed. Submit the current choice for approval.");
        }
        apply(game, player, action, layout(action, action.getVersion(), top, bottom),
                requesterSeat);
    }

    @Transactional
    public HumanScryService.Result aiChoice(int seat, long id, long version, List<Long> top, List<Long> bottom) {
        return aiChoice(seat, id, version, top, bottom, GameAction.Type.SCRY);
    }

    @Transactional
    public HumanScryService.Result aiChoice(int seat, long id, long version, List<Long> top, List<Long> second,
            GameAction.Type type) {
        requireLibraryType(type);
        GameSession game = activeGames.activeGameForUpdate()
                .orElseThrow(() -> conflict("There is no active game."));
        GameAction action = actions.pendingLibraryAction(id, game.getId(), seat, type)
                .filter(found -> found.getLeaseId() == null)
                .orElseThrow(() -> conflict("This " + name(type) + " is not available to this player."));
        PlayerGameState player = game.getPlayerById(seat);
        long previousVersion = game.getVersion();
        apply(game, player, action, layout(action, version, top, second), seat);
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return new HumanScryService.Result(previousVersion, game.getVersion(), ids(player.getDeck()), ids(player.getGraveyard()));
    }

    @Transactional(readOnly = true)
    public List<AiView> aiPending(long gameId, int seat) {
        return aiPending(gameId, seat, GameAction.Type.SCRY);
    }

    @Transactional(readOnly = true)
    public List<AiView> aiPending(long gameId, int seat, GameAction.Type type) {
        requireLibraryType(type);
        GameSession game = activeGames.getActiveGame();
        if (game.getId() != gameId) {
            throw conflict("The active game has changed.");
        }
        PlayerGameState player = game.getPlayerById(seat);
        return actions.pendingLibraryActions(game.getId(), seat, type).stream().filter(action -> action.getLeaseId() == null)
                .map(action -> {
                    HumanScryService.View view = view(game, player, action);
                    List<AiGameDtos.PrivateCard> cards = view.stale() ? List.of()
                            : player.getDeck().subList(0, view.cards().size()).stream()
                                .map(card -> new AiGameDtos.PrivateCard(card.getId(), card.getName(), card.getText(),
                                        card.getManaCostString(), card.getTypeLine(),
                                        card.isFaceDown(), card.isForetold())).toList();
                    return new AiView(action.getId(), action.getVersion(), action.getAmount(), cards,
                            view.top(), view.bottom(), view.graveyard(), view.stale());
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
                decode(action.getTopIds()), decode(action.getBottomIds()), stale, decode(action.getGraveyardIds()));
    }

    private static void validate(GameAction action, HumanScryService.Layout layout) {
        requireLibraryType(action.getType());
        if (layout == null || layout.stack() == null || layout.top() == null || layout.bottom() == null
                || layout.graveyard() == null) {
            throw bad("All library action zones are required.");
        }
        if (action.getType() == GameAction.Type.SURVEIL && !layout.bottom().isEmpty()
                || action.getType() == GameAction.Type.SCRY && !layout.graveyard().isEmpty()) {
            throw bad("The destination is not allowed for this action.");
        }
        if (action.getState() == GameAction.State.COMPLETED || action.getState() == GameAction.State.DISMISSED
                || layout.version() != action.getVersion()) {
            throw conflict("The " + name(action.getType()) + " changed in another window. Reload the decision.");
        }
        List<Long> all = new ArrayList<>(layout.stack());
        all.addAll(layout.top());
        all.addAll(layout.bottom());
        all.addAll(layout.graveyard());
        List<Long> preview = decode(action.getPreviewIds());
        if (all.stream().anyMatch(Objects::isNull) || all.size() != preview.size()
                || new HashSet<>(all).size() != all.size() || !new HashSet<>(all).equals(new HashSet<>(preview))) {
            throw bad("The " + name(action.getType()) + " must contain each inspected card exactly once.");
        }
    }

    private static void requirePreview(PlayerGameState player, GameAction action) {
        if (!matchesPreview(player, decode(action.getPreviewIds()))) {
            throw conflict("The library changed while " + name(action.getType()) + " was pending.");
        }
    }

    private static HumanScryService.Layout layout(GameAction action, long version, List<Long> top, List<Long> second) {
        return action.getType() == GameAction.Type.SURVEIL
                ? new HumanScryService.Layout(version, List.of(), top, List.of(), second)
                : new HumanScryService.Layout(version, List.of(), top, second);
    }

    private static List<Long> other(GameAction action) {
        return decode(action.getType() == GameAction.Type.SURVEIL ? action.getGraveyardIds() : action.getBottomIds());
    }

    private static String destination(GameAction action) {
        return action.getType() == GameAction.Type.SURVEIL ? "graveyard" : "bottom";
    }

    private static String name(GameAction.Type type) {
        return type == GameAction.Type.SURVEIL ? "Surveil" : "Scry";
    }

    private static void requireLibraryType(GameAction.Type type) {
        if (type != GameAction.Type.SCRY && type != GameAction.Type.SURVEIL) {
            throw bad("Only scry and surveil are supported by this library action.");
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
