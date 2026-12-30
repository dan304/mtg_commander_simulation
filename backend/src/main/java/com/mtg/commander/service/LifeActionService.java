package com.mtg.commander.service;

import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameSessionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class LifeActionService extends GameActionService {
    public enum Direction { GAIN, LOSS }

    public record Start(String slotKey, Long gameVersion, Integer seat, Integer amount,
                        Direction direction, Boolean mayChange) {}
    public record Request(String slotKey, Long gameVersion, Integer seat, Integer amount,
                          Direction direction, String source, String reason) {}
    public record Choice(String slotKey, Integer seat, Long actionVersion, Boolean accept) {}
    public record Review(String slotKey, Long version, Boolean approve, String reason) {}
    public record View(long id, int seat, int amount, Direction direction, long version, String state,
                       boolean mayChange, Integer lifeTotal, String result, Long messageId, Long leaseId) {}
    public record AdminView(View action, String source, String reason, Instant expiresAt) {}
    public record AiDeliveryRequested(String slotKey, long gameId, long messageId) {}
    public record ClosePromptRequested(long gameId, long messageId) {}

    private final AccessRecordService accessRecords;
    private final AccessLeaseRepository leases;
    private final ApplicationEventPublisher events;
    private final GameSessionRepository games;
    private final PlayerSeatService seats;

    public LifeActionService(ActiveGameService activeGames, GameActionRepository actions,
            GameMessageService messages, EntityManager entityManager, Clock clock,
            AccessRecordService accessRecords, AccessLeaseRepository leases, ApplicationEventPublisher events,
            GameSessionRepository games, PlayerSeatService seats) {
        super(activeGames, actions, messages, entityManager, clock);
        this.accessRecords = accessRecords;
        this.leases = leases;
        this.events = events;
        this.games = games;
        this.seats = seats;
    }

    @EventListener
    public void leaseEnded(AccessRecordService.LifeLeaseEnded event) {
        AccessLease lease = event.lease();
        GameAction action = actions.findByGameSessionIdAndLeaseIdAndLeaseUse(
                lease.getGameSessionId(), lease.getId(), lease.getUsesConsumed()).orElse(null);
        if (action == null) {
            return;
        }
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (!isLife(action) || action.getState() != GameAction.State.LEASED || action.isLifeMayBeDeclined()) {
            return;
        }
        GameSession game = games.findById(lease.getGameSessionId()).orElseThrow(LifeActionService::notFound);
        PlayerGameState player = requirePlayer(game, action.getPlayerSeat(), "The player is not active.");
        if (action.getResponseMessageId() != null) {
            events.publishEvent(new ClosePromptRequested(game.getId(), action.getResponseMessageId()));
        }
        action.setState(GameAction.State.DISMISSED);
        action.setResolutionReason("The life lease was " + lease.getStatus().name().toLowerCase(java.util.Locale.ROOT)
                + "; no life was changed.");
        GameMessage info = messages.information(game, player.getPlayerId(), action.getResolutionReason());
        action.setResponseMessageId(info.getId());
        if (game.isActiveGame()) {
            deliver(game, player, info);
        }
    }

    @Transactional
    public View start(Start request) {
        if (request == null || request.seat() == null || request.gameVersion() == null
                || request.direction() == null || request.mayChange() == null) {
            throw bad("A game version, player, direction and choice setting are required.");
        }
        requireAmount(request.amount(), 999);
        GameSession game = lockActiveGame(request.slotKey());
        requireVersion(game, request.gameVersion());
        PlayerGameState player = requirePlayer(game, request.seat(), "The player is not active.");
        if (request.mayChange()) {
            GameMessage prompt = sendActionMessage(game, player.getPlayerId(),
                    "You may " + verb(request.direction()) + " " + request.amount()
                            + " life. Accept or decline.");
            GameAction action = createAction(game, player, type(request.direction()), GameAction.State.LEASED,
                    request.amount(), created -> {
                        created.setLifeMayBeDeclined(true);
                        created.setGameMessageId(prompt.getId());
                    });
            deliver(game, player, prompt);
            return view(action, null);
        }
        apply(game, player, request.direction(), request.amount());
        GameMessage info = messages.information(game, player.getPlayerId(), resultText(player, request.direction(),
                request.amount()));
        GameAction action = createAction(game, player, type(request.direction()), GameAction.State.COMPLETED,
                request.amount(), created -> {
                    created.setGameMessageId(info.getId());
                    created.setResolutionReason(info.getText());
                });
        deliver(game, player, info);
        return view(action, player.getLifePoints());
    }

    @Transactional
    public void request(Request request) {
        if (request == null || request.seat() == null || request.gameVersion() == null
                || request.direction() == null) {
            throw bad("A game version, player and direction are required.");
        }
        requireAmount(request.amount(), AccessRecordService.MAX_AMOUNT);
        GameSession game = lockActiveGame(request.slotKey());
        requireVersion(game, request.gameVersion());
        PlayerGameState player = requirePlayer(game, request.seat(), "The player is not active.");
        accessRecords.createLifeRequest(new AccessRecordService.NewRequest(request.seat(), request.seat(),
                scope(request.direction()), request.source(), request.reason(), request.amount(), null), isHuman(player));
    }

    @EventListener
    public void requested(AccessRecordService.LifeRequested event) {
        AccessRequest request = event.request();
        GameSession game = activeGameForUpdate("There is no active game.");
        if (!Objects.equals(game.getId(), request.getGameSessionId())) {
            throw conflict("The active game changed.");
        }
        PlayerGameState player = requirePlayer(game, request.getTargetSeat(), "The player is not active.");
        Direction direction = direction(request.getScope());
        GameMessage message = messages.send(game.getSlotKey(), GameMessage.Participant.player(player.getPlayerId()),
                GameMessage.Participant.ADMIN, "Request to " + verb(direction) + " "
                        + request.getRequestedAmount() + " life. Source: " + request.getSourceCardName()
                        + ". Reason: " + request.getReason(), null);
        createAction(game, player, type(direction), GameAction.State.PROPOSED, request.getRequestedAmount(), action -> {
            action.setLifeRequestId(request.getId());
            action.setGameMessageId(message.getId());
        });
    }

    @EventListener
    public void decided(AccessRecordService.LifeDecided event) {
        AccessRequest request = event.request();
        GameSession game = activeGameForUpdate("There is no active game.");
        entityManager.lock(game, LockModeType.PESSIMISTIC_WRITE);
        GameAction action = actions.findFirstByGameSessionIdAndLifeRequestIdOrderByIdAsc(game.getId(), request.getId())
                .orElseThrow(() -> conflict("The shared life request is missing."));
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (action.getState() != GameAction.State.PROPOSED) {
            throw conflict("The life request has already been decided.");
        }
        PlayerGameState player = requirePlayer(game, request.getTargetSeat(), "The player is not active.");
        if (request.getStatus() != AccessRequestStatus.APPROVED) {
            GameMessage response = sendActionMessage(game.getSlotKey(), player.getPlayerId(),
                    "Life request " + request.getStatus().name().toLowerCase(java.util.Locale.ROOT) + ". "
                            + Objects.toString(request.getDecisionReason(), ""), action.getGameMessageId());
            response.setResponseRequired(false);
            action.setResponseMessageId(response.getId());
            action.setState(GameAction.State.DISMISSED);
            action.setResolutionReason(response.getText());
            deliver(game, player, response);
            return;
        }
        if (event.leases().size() != 1) {
            throw bad("A life request requires one lease.");
        }
        AccessLease lease = event.leases().get(0);
        action.setLeaseId(lease.getId());
        action.setLeaseUse(lease.getUsesConsumed());
        action.setState(GameAction.State.LEASED);
        if (isHuman(player)) {
            applyLease(game, player, action, lease);
        } else {
            GameMessage prompt = sendActionMessage(game.getSlotKey(), player.getPlayerId(),
                    "Life request approved. Use LIFE_LEASE with leaseId " + lease.getId()
                            + " to " + verb(direction(action)) + " " + action.getAmount() + " life.",
                    action.getGameMessageId());
            action.setResponseMessageId(prompt.getId());
            deliver(game, player, prompt);
        }
    }

    @Transactional(readOnly = true)
    public List<AdminView> reviews(String slotKey) {
        GameSession game = activeGame(slotKey);
        return actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(action -> isLife(action) && action.getState() == GameAction.State.PROPOSED)
                .map(action -> {
                    AccessRequest request = accessRecords.getRequestForRequester(action.getLifeRequestId(),
                            action.getPlayerSeat());
                    return new AdminView(view(action, null), request.getSourceCardName(), request.getReason(),
                            request.getExpiresAt());
                }).toList();
    }

    @Transactional
    public void review(long actionId, Review review) {
        if (review == null || review.version() == null || review.approve() == null) {
            throw bad("An action version and approval choice are required.");
        }
        GameSession game = activeGame(review.slotKey());
        GameAction action = actions.findById(actionId).filter(found -> Objects.equals(found.getGameSessionId(), game.getId())
                && isLife(found) && found.getState() == GameAction.State.PROPOSED)
                .orElseThrow(LifeActionService::notFound);
        AccessRequest request = accessRecords.getPendingRequestForAdmin(action.getLifeRequestId());
        lockActiveGame(review.slotKey());
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (action.getState() != GameAction.State.PROPOSED || action.getVersion() != review.version()) {
            throw conflict("The life request has changed.");
        }
        if (Boolean.FALSE.equals(review.approve())) {
            accessRecords.deny(action.getLifeRequestId(), "human", review.reason());
            return;
        }
        accessRecords.approve(request.getId(), "human", List.of(new AccessRecordService.GrantDefinition(
                request.getScope(), request.getTargetSeat(), request.getRequestedAmount(), null, null,
                Duration.ofMinutes(10), 1)), review.reason());
    }

    @Transactional(readOnly = true)
    public List<View> pending(String slotKey, int seat) {
        GameSession game = activeGame(slotKey);
        PlayerGameState player = requirePlayer(game, seat, "The player is not active.");
        List<View> result = new ArrayList<>();
        for (GameAction action : actions.findByGameSessionIdOrderByIdAsc(game.getId())) {
            if (isLife(action) && action.getPlayerSeat() == seat
                    && ((action.getState() == GameAction.State.LEASED && action.isLifeMayBeDeclined())
                    || (isHuman(player) && action.getState() == GameAction.State.COMPLETED
                        && !action.isLifeResultAcknowledged()))) {
                result.add(view(action, action.getState() == GameAction.State.COMPLETED ? player.getLifePoints() : null));
            }
        }
        return List.copyOf(result);
    }

    @Transactional
    public View choose(long actionId, Choice choice) {
        if (choice == null || choice.seat() == null || choice.actionVersion() == null || choice.accept() == null) {
            throw bad("A player, action version and choice are required.");
        }
        GameSession game = lockActiveGame(choice.slotKey());
        PlayerGameState player = requirePlayer(game, choice.seat(), "The player is not active.");
        GameAction action = actions.findById(actionId)
                .filter(found -> Objects.equals(found.getGameSessionId(), game.getId())
                        && found.getPlayerSeat() == player.getPlayerId() && isLife(found))
                .orElseThrow(LifeActionService::notFound);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (action.getState() != GameAction.State.LEASED || !action.isLifeMayBeDeclined()
                || action.getVersion() != choice.actionVersion()) {
            throw conflict("This life choice is no longer available.");
        }
        if (choice.accept()) {
            apply(game, player, direction(action), action.getAmount());
            action.setState(GameAction.State.COMPLETED);
            action.setResolutionReason(resultText(player, direction(action), action.getAmount()));
        } else {
            action.setState(GameAction.State.DISMISSED);
            action.setResolutionReason("The player declined the life change.");
        }
        GameMessage reply = replyToActionMessage(game.getSlotKey(), player.getPlayerId(),
                action.getResolutionReason(), action.getGameMessageId());
        action.setResponseMessageId(reply.getId());
        entityManager.flush();
        return view(action, player.getLifePoints());
    }

    @Transactional
    public View useLease(int seat, long leaseId) {
        GameSession game = lockActiveGame(activeGames.getActiveGame().getSlotKey());
        AccessLease lease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == seat && found.getTargetSeat() == seat
                        && Objects.equals(found.getGameSessionId(), game.getId())
                        && (found.getScope() == AccessScope.GAIN_LIFE || found.getScope() == AccessScope.LOSE_LIFE))
                .orElseThrow(LifeActionService::notFound);
        PlayerGameState player = requirePlayer(game, seat, "The player is not active.");
        GameAction action = actions.findByGameSessionIdAndLeaseIdAndLeaseUse(game.getId(), leaseId,
                lease.getUsesConsumed()).orElseThrow(LifeActionService::notFound);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        applyLease(game, player, action, lease);
        return view(action, player.getLifePoints());
    }

    @Transactional
    public void acknowledge(String slotKey, int seat, long actionId) {
        GameSession game = lockActiveGame(slotKey);
        PlayerGameState player = requirePlayer(game, seat, "The player is not active.");
        if (!isHuman(player)) {
            throw notFound();
        }
        GameAction action = actions.findById(actionId).filter(found -> isLife(found)
                && Objects.equals(found.getGameSessionId(), game.getId()) && found.getPlayerSeat() == seat)
                .orElseThrow(LifeActionService::notFound);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (action.getState() != GameAction.State.COMPLETED || action.isLifeResultAcknowledged()) {
            throw conflict("The life result is no longer available.");
        }
        action.setLifeResultAcknowledged(true);
    }

    private void applyLease(GameSession game, PlayerGameState player, GameAction action, AccessLease lease) {
        if (action.getState() != GameAction.State.LEASED || action.isLifeMayBeDeclined()
                || !Objects.equals(action.getLeaseId(), lease.getId())
                || action.getAmount() != lease.getMaxAmount() || scope(direction(action)) != lease.getScope()) {
            throw conflict("The life lease does not match the action.");
        }
        validateChange(game, player, direction(action), action.getAmount());
        accessRecords.consume(lease.getId(), player.getPlayerId(), isHuman(player));
        apply(game, player, direction(action), action.getAmount());
        action.setState(GameAction.State.COMPLETED);
        action.setResolutionReason(resultText(player, direction(action), action.getAmount()));
        if (isHuman(player)) {
            GameMessage response = sendActionMessage(game.getSlotKey(), player.getPlayerId(),
                    action.getResolutionReason(), action.getGameMessageId());
            response.setResponseRequired(false);
            action.setResponseMessageId(response.getId());
        } else if (action.getResponseMessageId() != null) {
            GameMessage reply = replyToActionMessage(game.getSlotKey(), player.getPlayerId(),
                    action.getResolutionReason(), action.getResponseMessageId());
            action.setResponseMessageId(reply.getId());
        }
        entityManager.flush();
    }

    private void apply(GameSession game, PlayerGameState player, Direction direction, int amount) {
        validateChange(game, player, direction, amount);
        player.setLifePoints(direction == Direction.GAIN
                ? Math.addExact(player.getLifePoints(), amount) : Math.subtractExact(player.getLifePoints(), amount));
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
    }

    private static void validateChange(GameSession game, PlayerGameState player, Direction direction, int amount) {
        if (direction == Direction.LOSS && game.getPeaceTimeTurns() > 0
                && game.getTurnNumber() <= game.getPeaceTimeTurns()) {
            throw conflict("Life loss is blocked by peace time.");
        }
        long total = (long) player.getLifePoints() + (direction == Direction.GAIN ? amount : -amount);
        if (total < Integer.MIN_VALUE || total > Integer.MAX_VALUE) {
            throw bad("The resulting life total is out of range.");
        }
    }

    private void deliver(GameSession game, PlayerGameState player, GameMessage message) {
        if (!isHuman(player)) {
            events.publishEvent(new AiDeliveryRequested(game.getSlotKey(), game.getId(), message.getId()));
        }
    }

    private boolean isHuman(PlayerGameState player) {
        return seats.listSeats().stream().filter(seat -> seat.seat() == player.getPlayerId())
                .findFirst().orElseThrow(() -> bad("The player seat is unavailable.")).human();
    }

    private static View view(GameAction action, Integer lifeTotal) {
        return new View(action.getId(), action.getPlayerSeat(), action.getAmount(), direction(action),
                action.getVersion(), action.getState().name(), action.isLifeMayBeDeclined(), lifeTotal,
                action.getResolutionReason(), action.getGameMessageId(), action.getLeaseId());
    }

    private static boolean isLife(GameAction action) {
        return action.getType() == GameAction.Type.GAIN_LIFE || action.getType() == GameAction.Type.PAY_LIFE;
    }

    private static Direction direction(GameAction action) {
        return action.getType() == GameAction.Type.GAIN_LIFE ? Direction.GAIN : Direction.LOSS;
    }

    private static Direction direction(AccessScope scope) {
        return scope == AccessScope.GAIN_LIFE ? Direction.GAIN : Direction.LOSS;
    }

    private static GameAction.Type type(Direction direction) {
        return direction == Direction.GAIN ? GameAction.Type.GAIN_LIFE : GameAction.Type.PAY_LIFE;
    }

    private static AccessScope scope(Direction direction) {
        return direction == Direction.GAIN ? AccessScope.GAIN_LIFE : AccessScope.LOSE_LIFE;
    }

    private static String verb(Direction direction) {
        return direction == Direction.GAIN ? "gain" : "lose";
    }

    private static String resultText(PlayerGameState player, Direction direction, int amount) {
        return "Player " + player.getPlayerId() + (direction == Direction.GAIN ? " gained " : " lost ")
                + amount + " life. Life total: " + player.getLifePoints() + ".";
    }

    private static void requireAmount(Integer amount, int maximum) {
        if (amount == null || amount < 1 || amount > maximum) {
            throw bad("The life amount must be between 1 and " + maximum + ".");
        }
    }

    private static void requireVersion(GameSession game, long version) {
        if (game.getVersion() != version) {
            throw conflict("The game has changed. Reload before changing life.");
        }
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "The life action is not available.");
    }
}
