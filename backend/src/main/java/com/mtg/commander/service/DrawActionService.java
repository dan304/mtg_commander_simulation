package com.mtg.commander.service;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.dto.PlayerSeatDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class DrawActionService extends GameActionService {
    public record AiDeliveryRequested(String slotKey, long messageId) {}

    public record Start(String slotKey, Long gameVersion, Integer seat, Integer amount, Boolean mayDraw) {}
    public record Choice(String slotKey, Integer seat, Long actionVersion, Boolean draw) {}
    public record Card(long id, String name) {}
    public record View(long id, int seat, int amount, long version, boolean mayDraw, String state,
                       List<Card> drawnCards, String result, Long gameMessageId) {}

    private final AccessRecordService accessRecords;
    private final AccessLeaseRepository leases;
    private final PlayerSeatService seats;
    private final ApplicationEventPublisher events;

    public DrawActionService(ActiveGameService activeGames, GameActionRepository actions,
            GameMessageService messages, AccessRecordService accessRecords, AccessLeaseRepository leases,
            PlayerSeatService seats, EntityManager entityManager, Clock clock, ApplicationEventPublisher events) {
        super(activeGames, actions, messages, entityManager, clock);
        this.accessRecords = accessRecords;
        this.leases = leases;
        this.seats = seats;
        this.events = events;
    }

    @Transactional
    public View start(Start request) {
        if (request == null) {
            throw bad("A draw action is required.");
        }
        GameSession game = lockActiveGame(request.slotKey());
        if (request.gameVersion() == null || request.gameVersion() != game.getVersion()
                || request.seat() == null || request.amount() == null || request.mayDraw() == null) {
            throw bad("A current game version, player, amount and draw-choice setting are required.");
        }
        PlayerGameState player = requirePlayer(game, request.seat(), "The player is not active in this game.");
        requireAmount(request.amount(), player);
        requireNoPendingLibraryAction(game, request.seat(),
                "The library cannot change while this player has a pending scry or surveil.");

        if (request.mayDraw()) {
            GameMessage prompt = sendActionMessage(game, request.seat(),
                    "You may draw " + request.amount() + " card(s). Choose whether to draw or decline.");
            GameAction action = createAction(game, player, GameAction.Type.DRAW, GameAction.State.LEASED,
                    request.amount(), created -> {
                        created.setDrawMayBeDeclined(true);
                        created.setPreviewIds(ids(player.getDeck().subList(0, request.amount())));
                        created.setGameMessageId(prompt.getId());
                    });
            if (!player.isHumanPlayer()) {
                events.publishEvent(new AiDeliveryRequested(game.getSlotKey(), prompt.getId()));
            }
            return view(action, List.of(), null);
        }

        List<GameCardInstance> drawn = draw(player, request.amount());
        GameMessage info = null;
        if (!player.isHumanPlayer()) {
            info = messages.information(game, request.seat(), resultText(request.amount(), drawn));
        }
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        GameMessage finalInfo = info;
        GameAction action = createAction(game, player, GameAction.Type.DRAW, GameAction.State.COMPLETED,
                request.amount(), created -> {
                    created.setPreviewIds(ids(drawn));
                    created.setResolutionReason("Draw completed by administrator.");
                    if (finalInfo != null) {
                        created.setGameMessageId(finalInfo.getId());
                    }
                });
        if (info != null) {
            events.publishEvent(new AiDeliveryRequested(game.getSlotKey(), info.getId()));
        }
        return view(action, drawn, "Draw completed.");
    }

    @Transactional(readOnly = true)
    public List<View> pendingForHuman(String slotKey, int seat) {
        GameSession game = activeGame(slotKey);
        PlayerGameState player = requirePlayer(game, seat, "The player is not active in this game.");
        if (!player.isHumanPlayer()) {
            throw forbidden();
        }
        List<View> pending = actions.pendingDraws(game.getId(), seat).stream()
                .map(action -> view(action, List.of(), null)).toList();
        List<View> results = actions.unacknowledgedDrawResults(game.getId(), seat).stream()
                .map(action -> view(action, cardsFromHand(player, action), action.getResolutionReason())).toList();
        List<View> combined = new ArrayList<>(pending);
        combined.addAll(results);
        return List.copyOf(combined);
    }

    @Transactional
    public View chooseForHuman(Choice choice, long actionId) {
        if (choice == null || choice.seat() == null || choice.actionVersion() == null || choice.draw() == null) {
            throw bad("A player, action version and draw choice are required.");
        }
        GameSession game = lockActiveGame(choice.slotKey());
        PlayerGameState player = requirePlayer(game, choice.seat(), "The player is not active in this game.");
        if (!player.isHumanPlayer()) {
            throw forbidden();
        }
        return decide(game, player, actionId, choice.actionVersion(), choice.draw());
    }

    @Transactional
    public View chooseForAi(int seat, long actionId, long actionVersion, boolean draw) {
        GameSession game = activeGames.activeGameForUpdate()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no active game."));
        return decide(game, requirePlayer(game, seat, "The player is not active in this game."),
                actionId, actionVersion, draw);
    }

    @Transactional(readOnly = true)
    public List<View> pendingForAi(long gameId, int seat) {
        GameSession game = activeGames.getActiveGame();
        if (!game.getId().equals(gameId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The request does not belong to the active game.");
        }
        return actions.pendingDraws(gameId, seat).stream()
                .map(action -> view(action, List.of(), null)).toList();
    }

    @Transactional
    public View resolveLease(long leaseId, int requesterSeat, int amount) {
        GameSession game = activeGames.activeGameForUpdate()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no active game."));
        AccessLease lease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(DrawActionService::forbidden);
        if (lease.getScope() != AccessScope.DRAW || !Objects.equals(lease.getGameSessionId(), game.getId())) {
            throw forbidden();
        }
        PlayerGameState player = requirePlayer(game, lease.getTargetSeat(), "The player is not active in this game.");
        int requestedAmount = amount;
        if (requestedAmount < 1) {
            throw bad("The draw amount must be positive.");
        }
        requireZone(lease);
        if (requestedAmount > lease.getMaxAmount() || requestedAmount > player.getDeck().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The draw amount exceeds the grant or the available library; no cards were drawn.");
        }
        requireNoPendingLibraryAction(game, player.getPlayerId(),
                "The library cannot change while this player has a pending scry or surveil.");
        accessRecords.consume(leaseId, requesterSeat);
        List<GameCardInstance> drawn = draw(player, requestedAmount);
        GameMessage info = null;
        if (!player.isHumanPlayer()) {
            info = messages.information(game, player.getPlayerId(), resultText(requestedAmount, drawn));
        }
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        GameMessage finalInfo = info;
        GameAction action = createAction(game, player, GameAction.Type.DRAW, GameAction.State.COMPLETED,
                requestedAmount, created -> {
                    created.setLeaseId(lease.getId());
                    created.setLeaseUse(lease.getUsesConsumed());
                    created.setPreviewIds(ids(drawn));
                    created.setResolutionReason("Draw completed using an approved lease.");
                    if (finalInfo != null) {
                        created.setGameMessageId(finalInfo.getId());
                    }
                });
        if (info != null) {
            events.publishEvent(new AiDeliveryRequested(game.getSlotKey(), info.getId()));
        }
        List<GameCardInstance> visibleCards = requesterSeat == player.getPlayerId() ? drawn : List.of();
        return view(action, visibleCards, "Draw completed.");
    }

    @Transactional
    public View approveHumanLeaseRequest(long requestId, int amount, String reason) {
        AccessRequest request = accessRecords.getPendingRequestForAdmin(requestId);
        if (request.getScope() != AccessScope.DRAW
                || seats.listSeats().stream().noneMatch((PlayerSeatDto seat) ->
                    seat.seat() == request.getRequesterSeat() && seat.human())
                || request.getTargetSeat() != request.getRequesterSeat()) {
            throw forbidden();
        }
        if (amount < 1 || amount > request.getRequestedAmount()
                || amount > activeGames.getActiveGame().getPlayerById(request.getTargetSeat()).getDeck().size()) {
            throw bad("The approved draw amount must not exceed the request or available library.");
        }
        List<AccessLease> issued = accessRecords.approve(requestId, "human",
                List.of(new AccessRecordService.GrantDefinition(AccessScope.DRAW, request.getTargetSeat(),
                        amount, "LIBRARY", null, Duration.ofMinutes(10), 1)), reason);
        return resolveLease(issued.get(0).getId(), request.getRequesterSeat(), amount);
    }

    @Transactional
    public boolean isHumanDrawRequest(long requestId) {
        AccessRequest request = accessRecords.getPendingRequestForAdmin(requestId);
        return request.getScope() == AccessScope.DRAW
                && request.getTargetSeat() == request.getRequesterSeat()
                && seats.listSeats().stream().anyMatch((PlayerSeatDto seat) ->
                    seat.seat() == request.getRequesterSeat() && seat.human());
    }

    @Transactional
    public void acknowledgeHumanResult(String slotKey, int seat, long actionId) {
        GameSession game = lockActiveGame(slotKey);
        PlayerGameState player = requirePlayer(game, seat, "The player is not active in this game.");
        if (!player.isHumanPlayer()) {
            throw forbidden();
        }
        GameAction action = actions.findByIdAndGameSessionIdAndPlayerSeatAndTypeAndStateIn(
                        actionId, game.getId(), seat, GameAction.Type.DRAW, List.of(GameAction.State.COMPLETED))
                .orElseThrow(DrawActionService::notFound);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (action.isDrawResultAcknowledged()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This draw result was already acknowledged.");
        }
        action.setDrawResultAcknowledged(true);
    }

    private View decide(GameSession game, PlayerGameState player, long actionId, long actionVersion, boolean draw) {
        GameAction action = actions.findByIdAndGameSessionIdAndPlayerSeatAndTypeAndStateIn(
                        actionId, game.getId(), player.getPlayerId(), GameAction.Type.DRAW,
                        List.of(GameAction.State.LEASED))
                .orElseThrow(DrawActionService::notFound);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (!action.isDrawMayBeDeclined() || action.getVersion() != actionVersion) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This draw offer is no longer available.");
        }

        String resultText;
        List<GameCardInstance> drawn = List.of();
        if (!draw) {
            action.setState(GameAction.State.DISMISSED);
            action.setResolutionReason("The player declined the draw.");
            resultText = "The player declined the draw.";
        } else if (!ids(player.getDeck().stream().limit(action.getAmount()).toList()).equals(action.getPreviewIds())
                || player.getDeck().size() < action.getAmount()) {
            action.setState(GameAction.State.DISMISSED);
            action.setResolutionReason("The draw offer expired because the library changed.");
            resultText = action.getResolutionReason();
        } else {
            drawn = draw(player, action.getAmount());
            action.setState(GameAction.State.COMPLETED);
            action.setPreviewIds(ids(drawn));
            action.setResolutionReason("Draw completed.");
            resultText = resultText(action.getAmount(), drawn);
            entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
            if (!player.isHumanPlayer()) {
                GameMessage info = messages.information(game, player.getPlayerId(), resultText);
                events.publishEvent(new AiDeliveryRequested(game.getSlotKey(), info.getId()));
            }
        }
        GameMessage reply = replyToActionMessage(game.getSlotKey(), player.getPlayerId(),
                resultText, action.getGameMessageId());
        action.setResponseMessageId(reply.getId());
        entityManager.flush();
        return view(action, drawn, action.getResolutionReason());
    }

    private List<GameCardInstance> draw(PlayerGameState player, int amount) {
        List<GameCardInstance> drawn = new ArrayList<>(player.getDeck().subList(0, amount));
        player.getDeck().subList(0, amount).clear();
        entityManager.flush();
        player.getHand().addAll(drawn);
        return List.copyOf(drawn);
    }

    private static void requireAmount(int amount, PlayerGameState player) {
        if (amount < 1 || amount > 999) {
            throw bad("The draw amount must be between 1 and 999.");
        }
        if (player.getDeck().size() < amount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The library has only " + player.getDeck().size() + " card(s); no cards were drawn.");
        }
    }

    private static void requireZone(AccessLease lease) {
        if (lease.getAllowedZones() == null
                || !List.of(lease.getAllowedZones().split(",")).contains("LIBRARY")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The draw lease does not permit library access.");
        }
    }

    private static View view(GameAction action, List<GameCardInstance> cards, String result) {
        List<Card> drawn = cards.stream().map(card -> new Card(card.getId(), card.getName())).toList();
        return new View(action.getId(), action.getPlayerSeat(), action.getAmount(), action.getVersion(),
                action.isDrawMayBeDeclined(), action.getState().name(), drawn, result, action.getGameMessageId());
    }

    private static List<GameCardInstance> cardsFromHand(PlayerGameState player, GameAction action) {
        List<Long> ids = parseIds(action.getPreviewIds());
        return ids.stream().map(id -> player.getHand().stream().filter(card -> card.getId().equals(id))
                .findFirst().orElse(null)).filter(Objects::nonNull).toList();
    }

    private static String resultText(int amount, List<GameCardInstance> drawn) {
        String names = drawn.stream().map(GameCardInstance::getName).collect(Collectors.joining(", "));
        return "Drew " + amount + " card(s). Cards drawn: ||" + names + "||.";
    }

    private static String ids(List<GameCardInstance> cards) {
        return cards.stream().map(card -> Long.toString(card.getId())).collect(Collectors.joining(","));
    }

    private static List<Long> parseIds(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(value.split(",")).map(Long::valueOf).toList();
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "This draw lease is not available.");
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "The draw action is not available.");
    }
}
