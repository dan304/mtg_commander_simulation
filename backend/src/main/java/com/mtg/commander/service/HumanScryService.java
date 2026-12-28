package com.mtg.commander.service;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.GameActionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

@Service
public class HumanScryService {
    private final ActiveGameService activeGames;
    private final GameActionRepository scries;
    private final AiAdminQueueItemRepository messages;
    private final PlayerSeatService seats;
    private final EntityManager entityManager;
    private final Clock clock;
    private final ScryActionService actions;

    public HumanScryService(ActiveGameService activeGames, GameActionRepository scries,
            AiAdminQueueItemRepository messages, PlayerSeatService seats, EntityManager entityManager, Clock clock,
            ScryActionService actions) {
        this.activeGames = activeGames;
        this.scries = scries;
        this.messages = messages;
        this.seats = seats;
        this.entityManager = entityManager;
        this.clock = clock;
        this.actions = actions;
    }

    public record Start(String slotKey, long gameVersion, int seat, int amount, List<Long> libraryIds) {}
    public record Layout(long version, List<Long> stack, List<Long> top, List<Long> bottom, List<Long> graveyard) {
        public Layout(long version, List<Long> stack, List<Long> top, List<Long> bottom) {
            this(version, stack, top, bottom, List.of());
        }

        public Layout {
            if (graveyard == null) {
                graveyard = List.of();
            }
        }
    }
    public record CardView(long id, String name, String imagePath) {}
    public record View(long id, String slotKey, int seat, int amount, long version,
            List<CardView> cards, List<Long> stack, List<Long> top, List<Long> bottom, boolean stale,
            List<Long> graveyard) {}
    public record Result(long previousGameVersion, long gameVersion, List<Long> libraryIds, List<Long> graveyardIds) {}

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
        List<Long> library = ids(player.getDeck());
        if (!library.equals(request.libraryIds())) {
            throw conflict("The library has unsaved changes. Save the game before starting a scry.");
        }
        GameAction scry = actions.begin(game, player, request.amount(), request.seat());
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setGameSessionId(game.getId());
        message.setSenderSeat(request.seat());
        message.setKind("MOVE");
        message.setMove(new AiAdminQueueDtos.Move(List.of(), "Scry " + request.amount() + " awaiting player choice."));
        message.setAdminMessage("Action sent by Admin: Scry " + request.amount());
        message.setStatus(AiAdminQueueItem.STATUS_PENDING);
        message.setCreatedAt(clock.instant());
        messages.saveAndFlush(message);
        scry.setLegacyQueueMessageId(message.getId());
        scries.saveAndFlush(scry);
        return ScryActionService.view(game, player, scry);
    }

    @Transactional
    public View startSurveil(Start request) {
        if (request == null) {
            throw badRequest("A surveil request is required.");
        }
        GameSession game = lockGame(request.slotKey());
        PlayerGameState player = player(game, request.seat());
        if (!player.isHumanPlayer() || seats.listSeats().stream()
                .noneMatch(seat -> seat.seat() == request.seat() && seat.human())) {
            throw badRequest("This notification is only available for human players.");
        }
        return actions.start(request, GameAction.Type.SURVEIL);
    }

    @Transactional(readOnly = true)
    public List<View> pending(String slotKey, int seat) {
        return pending(slotKey, seat, GameAction.Type.SCRY);
    }

    @Transactional(readOnly = true)
    public List<View> pending(String slotKey, int seat, GameAction.Type type) {
        GameSession game = activeGames.getActiveGame();
        if (!Objects.equals(game.getSlotKey(), slotKey)) {
            throw conflict("The active game has changed.");
        }
        PlayerGameState player = player(game, seat);
        return scries.pendingLibraryActions(game.getId(), seat, type)
                .stream().filter(scry -> scry.getLeaseId() == null)
                .map(scry -> ScryActionService.view(game, player, scry)).toList();
    }

    @Transactional
    public View update(String slotKey, int seat, long id, Layout layout) {
        return update(slotKey, seat, id, layout, GameAction.Type.SCRY);
    }

    @Transactional
    public View update(String slotKey, int seat, long id, Layout layout, GameAction.Type type) {
        GameSession game = lockGame(slotKey);
        GameAction scry = find(game, seat, id, type);
        actions.arrange(player(game, seat), scry, layout);
        scries.flush();
        return ScryActionService.view(game, player(game, seat), scry);
    }

    @Transactional
    public Result complete(String slotKey, int seat, long id, Layout layout) {
        return complete(slotKey, seat, id, layout, GameAction.Type.SCRY);
    }

    @Transactional
    public Result complete(String slotKey, int seat, long id, Layout layout, GameAction.Type type) {
        GameSession game = lockGame(slotKey);
        long previousGameVersion = game.getVersion();
        GameAction scry = find(game, seat, id, type);
        PlayerGameState player = player(game, seat);
        actions.apply(game, player, scry, layout, seat);
        if (scry.getLegacyQueueMessageId() != null) {
            AiAdminQueueItem message = messages.findByIdAndGameSessionId(scry.getLegacyQueueMessageId(), game.getId())
                    .orElseThrow(() -> conflict("The scry's administration queue message is missing."));
            if (!AiAdminQueueItem.STATUS_PENDING.equals(message.getStatus())) {
                throw conflict("The scry's administration queue message is no longer pending.");
            }
            message.setMove(new AiAdminQueueDtos.Move(List.of(), "Scry " + scry.getAmount() + " completed: "
                    + layout.top().size() + " top, " + layout.bottom().size() + " bottom."));
            message.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
            messages.save(message);
        }
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return new Result(previousGameVersion, game.getVersion(), ids(player.getDeck()), ids(player.getGraveyard()));
    }

    private GameSession lockGame(String slotKey) {
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || !Objects.equals(slotKey, game.getSlotKey())) {
            throw conflict("The active game has changed.");
        }
        return game;
    }

    private GameAction find(GameSession game, int seat, long id, GameAction.Type type) {
        return scries.pendingLibraryAction(id, game.getId(), seat, type)
                .filter(scry -> scry.getLeaseId() == null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pending scry not found."));
    }

    private static PlayerGameState player(GameSession game, int seat) {
        return game.getPlayers().stream().filter(candidate -> candidate.getPlayerId() == seat).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Player seat not found."));
    }

    private static List<Long> ids(List<GameCardInstance> cards) {
        return cards.stream().map(GameCardInstance::getId).toList();
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
