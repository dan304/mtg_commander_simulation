package com.mtg.commander.service;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PendingScry;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.PendingScryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class HumanScryService {
    private final ActiveGameService activeGames;
    private final PendingScryRepository scries;
    private final AiAdminQueueItemRepository messages;
    private final PlayerSeatService seats;
    private final EntityManager entityManager;
    private final Clock clock;

    public HumanScryService(ActiveGameService activeGames, PendingScryRepository scries,
            AiAdminQueueItemRepository messages, PlayerSeatService seats, EntityManager entityManager, Clock clock) {
        this.activeGames = activeGames;
        this.scries = scries;
        this.messages = messages;
        this.seats = seats;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    public record Start(String slotKey, long gameVersion, int seat, int amount, List<Long> libraryIds) {}
    public record Layout(long version, List<Long> stack, List<Long> top, List<Long> bottom) {}
    public record CardView(long id, String name, String imagePath) {}
    public record View(long id, String slotKey, int seat, int amount, long version,
            List<CardView> cards, List<Long> stack, List<Long> top, List<Long> bottom, boolean stale) {}
    public record Result(long previousGameVersion, long gameVersion, List<Long> libraryIds) {}

    @Transactional
    public View start(Start request) {
        if (request == null || request.amount() < 1 || request.amount() > 999
                || request.seat() < 1 || request.seat() > 4 || request.libraryIds() == null) {
            throw badRequest("Choose a player and a scry amount between 1 and 999.");
        }
        GameSession game = lockGame(request.slotKey());
        if (game.getVersion() != request.gameVersion()) {
            throw conflict("The game changed. Reload it before starting a scry.");
        }
        PlayerGameState player = player(game, request.seat());
        if (!player.isHumanPlayer() || seats.listSeats().stream()
                .noneMatch(seat -> seat.seat() == request.seat() && seat.human())) {
            throw badRequest("This scry notification is only available for human players.");
        }
        if (scries.existsByGameSessionIdAndPlayerSeatAndCompletedFalse(game.getId(), request.seat())) {
            throw conflict("This player already has a scry awaiting a choice.");
        }
        List<Long> library = ids(player.getDeck());
        if (!library.equals(request.libraryIds())) {
            throw conflict("The library has unsaved changes. Save the game before starting a scry.");
        }
        if (library.isEmpty()) {
            throw conflict("There are no cards in this player's library.");
        }
        List<Long> preview = library.subList(0, Math.min(request.amount(), library.size()));
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setGameSessionId(game.getId());
        message.setSenderSeat(request.seat());
        message.setKind("MOVE");
        message.setMove(new AiAdminQueueDtos.Move(List.of(), "Scry " + request.amount() + " awaiting player choice."));
        message.setAdminMessage("Action sent by Admin: Scry " + request.amount());
        message.setStatus(AiAdminQueueItem.STATUS_PENDING);
        message.setCreatedAt(clock.instant());
        messages.saveAndFlush(message);
        PendingScry scry = new PendingScry();
        scry.setGameSessionId(game.getId());
        scry.setPlayerSeat(request.seat());
        scry.setAmount(request.amount());
        scry.setPreviewIds(encode(preview));
        scry.setStackIds(encode(preview));
        scry.setMessageId(message.getId());
        scry.setCreatedAt(clock.instant());
        scries.saveAndFlush(scry);
        return view(game, player, scry);
    }

    @Transactional(readOnly = true)
    public List<View> pending(String slotKey, int seat) {
        GameSession game = activeGames.getActiveGame();
        if (!Objects.equals(game.getSlotKey(), slotKey)) {
            throw conflict("The active game has changed.");
        }
        PlayerGameState player = player(game, seat);
        return scries.findByGameSessionIdAndPlayerSeatAndCompletedFalseOrderByIdAsc(game.getId(), seat)
                .stream().map(scry -> view(game, player, scry)).toList();
    }

    @Transactional
    public View update(String slotKey, int seat, long id, Layout layout) {
        GameSession game = lockGame(slotKey);
        PendingScry scry = find(game, seat, id);
        validateLayout(scry, layout);
        requirePreview(player(game, seat), scry);
        scry.setStackIds(encode(layout.stack()));
        scry.setTopIds(encode(layout.top()));
        scry.setBottomIds(encode(layout.bottom()));
        scries.flush();
        return view(game, player(game, seat), scry);
    }

    @Transactional
    public Result complete(String slotKey, int seat, long id, Layout layout) {
        GameSession game = lockGame(slotKey);
        long previousGameVersion = game.getVersion();
        PendingScry scry = find(game, seat, id);
        validateLayout(scry, layout);
        if (!layout.stack().isEmpty()) {
            throw badRequest("Assign all inspected cards before confirming.");
        }
        PlayerGameState player = player(game, seat);
        requirePreview(player, scry);
        Map<Long, GameCardInstance> cards = new HashMap<>();
        player.getDeck().forEach(card -> cards.put(card.getId(), card));
        List<GameCardInstance> reordered = new ArrayList<>();
        layout.top().forEach(card -> reordered.add(cards.get(card)));
        reordered.addAll(player.getDeck().subList(decode(scry.getPreviewIds()).size(), player.getDeck().size()));
        layout.bottom().forEach(card -> reordered.add(cards.get(card)));
        AiAdminQueueItem message = messages.findByIdAndGameSessionId(scry.getMessageId(), game.getId())
                .orElseGet(() -> {
                    AiAdminQueueItem replacement = new AiAdminQueueItem();
                    replacement.setGameSessionId(game.getId());
                    replacement.setSenderSeat(seat);
                    replacement.setKind("MOVE");
                    replacement.setCreatedAt(clock.instant());
                    replacement.setStatus(AiAdminQueueItem.STATUS_PENDING);
                    return replacement;
                });
        if (!AiAdminQueueItem.STATUS_PENDING.equals(message.getStatus())) {
            throw conflict("The scry's administration queue message is no longer pending.");
        }
        player.getDeck().clear();
        entityManager.flush();
        player.getDeck().addAll(reordered);
        scry.setCompleted(true);
        message.setMove(new AiAdminQueueDtos.Move(List.of(), "Scry " + scry.getAmount() + " completed: "
                + layout.top().size() + " top, " + layout.bottom().size() + " bottom."));
        message.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
        messages.save(message);
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return new Result(previousGameVersion, game.getVersion(), ids(player.getDeck()));
    }

    private GameSession lockGame(String slotKey) {
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || !Objects.equals(slotKey, game.getSlotKey())) {
            throw conflict("The active game has changed.");
        }
        return game;
    }

    private PendingScry find(GameSession game, int seat, long id) {
        return scries.findByIdAndGameSessionIdAndPlayerSeatAndCompletedFalse(id, game.getId(), seat)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pending scry not found."));
    }

    private static PlayerGameState player(GameSession game, int seat) {
        return game.getPlayers().stream().filter(candidate -> candidate.getPlayerId() == seat).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Player seat not found."));
    }

    private static View view(GameSession game, PlayerGameState player, PendingScry scry) {
        List<Long> preview = decode(scry.getPreviewIds());
        boolean stale = !matchesPreview(player, preview);
        List<CardView> cards = stale ? List.of() : player.getDeck().subList(0, preview.size()).stream()
                .map(card -> new CardView(card.getId(), card.getName(), card.getCatalogCard() == null ? null
                        : CardArtPaths.safeFilename(card.getCatalogCard().getImagePath()))).toList();
        return new View(scry.getId(), game.getSlotKey(), scry.getPlayerSeat(), scry.getAmount(), scry.getVersion(),
                cards, decode(scry.getStackIds()), decode(scry.getTopIds()), decode(scry.getBottomIds()), stale);
    }

    private static void validateLayout(PendingScry scry, Layout layout) {
        if (layout == null || layout.stack() == null || layout.top() == null || layout.bottom() == null) {
            throw badRequest("All scry zones are required.");
        }
        if (layout.version() != scry.getVersion()) {
            throw conflict("The scry changed in another window. Reload the decision.");
        }
        List<Long> all = new ArrayList<>(layout.stack());
        all.addAll(layout.top());
        all.addAll(layout.bottom());
        List<Long> preview = decode(scry.getPreviewIds());
        if (all.stream().anyMatch(Objects::isNull) || all.size() != preview.size()
                || new HashSet<>(all).size() != all.size() || !new HashSet<>(all).equals(new HashSet<>(preview))) {
            throw badRequest("The scry must contain each inspected card exactly once.");
        }
    }

    private static void requirePreview(PlayerGameState player, PendingScry scry) {
        if (!matchesPreview(player, decode(scry.getPreviewIds()))) {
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

    private static String encode(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private static List<Long> decode(String ids) {
        return ids.isEmpty() ? List.of() : java.util.Arrays.stream(ids.split(",")).map(Long::valueOf).toList();
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
