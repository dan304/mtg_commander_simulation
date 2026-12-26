package com.mtg.commander.service;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameMessageRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class CommanderReturnService {
    public enum Zone { LIBRARY, HAND, BATTLEFIELD, GRAVEYARD, EXILE, LANDS, COMMAND_ZONE }
    public enum Removal { REMOVE, DESTROY, SACRIFICE, EXILE }
    public record Move(String slotKey, long gameVersion, String interactionKey, long commanderId, Removal cause,
                       Integer actingSeat) {
        public Move(String slotKey, long gameVersion, String interactionKey, long commanderId, Removal cause) {
            this(slotKey, gameVersion, interactionKey, commanderId, cause, null);
        }
    }
    public record Choice(long version, Boolean returnToCommandZone, String interactionKey) {}
    public record Requested(String slotKey, long messageId) {}
    public record View(long id, String slotKey, int seat, long commanderId, String name, String sourceZone,
                       String destinationZone, String cause, int commanderTax, long version,
                       GameAction.State state, Boolean returnToCommandZone, long messageId) {}
    private record Location(GameCardInstance card, Zone zone, List<GameCardInstance> cards, int controller) {}
    private static final List<GameAction.State> PENDING = List.of(GameAction.State.PROPOSED);
    private final ActiveGameService activeGames;
    private final GameActionRepository actions;
    private final GameMessageService messages;
    private final GameMessageRepository messageRecords;
    private final EntityManager entityManager;
    private final ApplicationEventPublisher events;
    private final Clock clock;
    private final PlayerSeatService seats;
    private final ActiveSessionEvents sessionEvents;

    public CommanderReturnService(ActiveGameService activeGames, GameActionRepository actions,
            GameMessageService messages, GameMessageRepository messageRecords, EntityManager entityManager,
            ApplicationEventPublisher events, Clock clock, PlayerSeatService seats, ActiveSessionEvents sessionEvents) {
        this.activeGames = activeGames;
        this.actions = actions;
        this.messages = messages;
        this.messageRecords = messageRecords;
        this.entityManager = entityManager;
        this.events = events;
        this.clock = clock;
        this.seats = seats;
        this.sessionEvents = sessionEvents;
    }

    public Map<Long, String> locations(GameSession game) {
        Map<Long, String> found = new HashMap<>();
        for (PlayerGameState player : game.getPlayers()) {
            for (Map.Entry<Zone, List<GameCardInstance>> zone : zones(player).entrySet()) {
                for (GameCardInstance card : zone.getValue()) {
                    if (card.isCommander() && card.getId() != null) {
                        if (found.put(card.getId(), zone.getKey().name()) != null) {
                            throw conflict("The commander occupies multiple zones.");
                        }
                    }
                }
            }
        }
        return found;
    }

    public void observeSavedMoves(GameSession game, Map<Long, String> previous, String cause) {
        for (GameAction action : actions.findByGameSessionIdOrderByIdAsc(game.getId())) {
            if (action.getType() == GameAction.Type.COMMANDER_RETURN && PENDING.contains(action.getState())) {
                Location current = locate(game, action.getCommanderId());
                if (current == null || !current.zone().name().equals(action.getDestinationZone())
                        || current.card().getOwner().getPlayerId() != action.getPlayerSeat()) {
                    action.setState(GameAction.State.DISMISSED);
                    action.setResolutionReason("The commander moved again; this choice is no longer applicable.");
                    messageRecords.findForUpdate(action.getGameMessageId(), game.getId()).orElseThrow()
                            .setStatus(GameMessage.Status.ANSWERED);
                }
            }
        }
        Map<Long, String> current = locations(game);
        for (Map.Entry<Long, String> entry : previous.entrySet()) {
            String destination = current.get(entry.getKey());
            if (destination != null && !destination.equals(entry.getValue())
                    && (destination.equals(Zone.GRAVEYARD.name()) || destination.equals(Zone.EXILE.name()))) {
                create(game, locate(game, entry.getKey()).card(), entry.getValue(), destination, cause);
            }
        }
    }

    public void observeCopiedMoves(GameSession source, GameSession target, Map<Long, Long> cardIds) {
        if (source == null || source.isDefaultTemplate() || Objects.equals(source.getId(), target.getId())) {
            return;
        }
        deliverPending(target);
        Map<Long, String> previous = new HashMap<>();
        locations(source).forEach((Long id, String zone) -> {
            Long copied = cardIds.get(id);
            if (copied != null) {
                previous.put(copied, zone);
            }
        });
        observeSavedMoves(target, previous, "Saved zone movement");
    }

    @Transactional
    public View remove(Move request) {
        if (request == null || request.cause() == null || request.commanderId() < 1) {
            throw bad("A commander and an administrator-authorized removal cause are required.");
        }
        GameSession game = lockGame(request.slotKey(), request.interactionKey());
        if (game.getVersion() != request.gameVersion()) {
            throw conflict("The game changed. Reload before moving the commander.");
        }
        if (game.getPeaceTimeTurns() > 0 && game.getTurnNumber() <= game.getPeaceTimeTurns()) {
            throw conflict("Removal and destructive effects are blocked by peace time.");
        }
        Location location = locate(game, request.commanderId());
        if (location == null || !location.card().isCommander() || location.zone() != Zone.BATTLEFIELD) {
            throw conflict("The commander is no longer on a battlefield.");
        }
        if (request.actingSeat() != null && request.actingSeat() != location.controller()) {
            throw conflict("Only the permanent's current controller can perform this removal or sacrifice.");
        }
        Map<Long, String> previous = locations(game);
        GameCardInstance card = location.card();
        CommanderRemovalRules.move(game, card, request.cause(), location.controller());
        game.setUpdatedAt(clock.instant());
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        observeSavedMoves(game, previous, "Authorized " + request.cause() + " zone movement");
        sessionEvents.changed();
        actions.flush();
        return pending(game.getSlotKey(), card.getOwner().getPlayerId()).stream()
                .filter((View action) -> action.commanderId() == card.getId()).findFirst().orElseThrow();
    }

    @Transactional(readOnly = true)
    public List<View> pending(String slotKey, int seat) {
        GameSession game = activeGames.getActiveGame();
        if (!Objects.equals(game.getSlotKey(), slotKey) || game.getPlayerById(seat) == null) {
            throw conflict("The active game or player changed.");
        }
        return actions.findByGameSessionIdAndPlayerSeatAndTypeAndStateInOrderByIdAsc(
                game.getId(), seat, GameAction.Type.COMMANDER_RETURN, PENDING).stream()
                .map((GameAction action) -> view(game, action)).toList();
    }

    @Transactional
    public View choose(String slotKey, int seat, long id, Choice choice) {
        if (choice == null || choice.returnToCommandZone() == null) {
            throw bad("An explicit Yes or No answer is required.");
        }
        GameSession game = lockGame(slotKey, choice.interactionKey());
        GameAction action = actions.findByIdAndGameSessionIdAndPlayerSeatAndTypeAndStateIn(
                id, game.getId(), seat, GameAction.Type.COMMANDER_RETURN, PENDING)
                .orElseThrow(() -> conflict("This commander choice is no longer pending."));
        Location location = locate(game, action.getCommanderId());
        if (action.getVersion() != choice.version() || location == null || !location.card().isCommander()
                || location.card().getOwner().getPlayerId() != seat
                || !location.zone().name().equals(action.getDestinationZone())
                || location.card().getCommanderManaTax() != action.getAmount()) {
            throw conflict("The commander, owner, cost, or decision changed.");
        }
        GameCardInstance card = location.card();
        if (choice.returnToCommandZone()) {
            if (card.getCommanderManaTax() > Integer.MAX_VALUE - 2) {
                throw conflict("The commander tax cannot be increased safely.");
            }
            location.cards().remove(card);
            card.getOwner().getCommandZone().add(card);
            setDestination(card, Zone.COMMAND_ZONE);
            card.setCommanderManaTax(card.getCommanderManaTax() + 2);
            game.setUpdatedAt(clock.instant());
            entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        }
        GameMessage reply = messages.replyToAdminPrompt(slotKey, seat,
                choice.returnToCommandZone() ? "Yes, return my commander to the Command Zone."
                        : "No, leave my commander in " + action.getDestinationZone() + ".", action.getGameMessageId());
        action.setResponseMessageId(reply.getId());
        action.setReturnToCommandZone(choice.returnToCommandZone());
        action.setState(GameAction.State.COMPLETED);
        messages.send(slotKey, GameMessage.Participant.ADMIN, GameMessage.Participant.player(seat),
                choice.returnToCommandZone() ? "Commander returned. Commander tax is now " + card.getCommanderManaTax() + "."
                        : "Commander remains in " + action.getDestinationZone() + "; tax is unchanged.", reply.getId());
        entityManager.flush();
        sessionEvents.changed();
        return view(game, action);
    }

    public void deliverPending(GameSession game) {
        if (!game.isActiveGame()) {
            return;
        }
        for (PlayerGameState player : game.getPlayers()) {
            if (ai(player.getPlayerId())) {
                for (View action : pending(game.getSlotKey(), player.getPlayerId())) {
                    GameMessage message = messageRecords.findById(action.messageId()).orElseThrow();
                    if (message.getAiResponseStatus() == null) {
                        events.publishEvent(new Requested(game.getSlotKey(), message.getId()));
                    }
                }
            }
        }
    }

    private void create(GameSession game, GameCardInstance card, String source, String destination, String cause) {
        setDestination(card, Zone.valueOf(destination));
        int seat = card.getOwner().getPlayerId();
        if (actions.findByGameSessionIdAndPlayerSeatAndTypeAndStateInOrderByIdAsc(
                game.getId(), seat, GameAction.Type.COMMANDER_RETURN, PENDING).stream()
                .anyMatch((GameAction action) -> Objects.equals(action.getCommanderId(), card.getId()))) {
            return;
        }
        GameMessage prompt = messages.actionPrompt(game, seat, "Your commander " + card.getName()
                + " moved from " + source + " to " + destination + ". " + cause
                + ". Move it to the Command Zone? Answer Yes or No. Yes increases commander tax by 2; current tax is "
                + card.getCommanderManaTax() + ".");
        GameAction action = new GameAction();
        action.setGameSessionId(game.getId());
        action.setPlayerSeat(seat);
        action.setType(GameAction.Type.COMMANDER_RETURN);
        action.setState(GameAction.State.PROPOSED);
        action.setCommanderId(card.getId());
        action.setSourceZone(source);
        action.setDestinationZone(destination);
        action.setResolutionReason(cause);
        action.setAmount(card.getCommanderManaTax());
        action.setGameMessageId(prompt.getId());
        action.setCreatedAt(clock.instant());
        actions.saveAndFlush(action);
        if (game.isActiveGame() && ai(seat)) {
            events.publishEvent(new Requested(game.getSlotKey(), prompt.getId()));
        }
    }

    private boolean ai(int seat) {
        return seats.listSeats().stream().anyMatch((PlayerSeatDto player) -> player.seat() == seat && !player.human());
    }

    private GameSession lockGame(String slotKey, String interactionKey) {
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || !Objects.equals(game.getSlotKey(), slotKey)) {
            throw conflict("The active game changed.");
        }
        activeGames.validateInteractionKey(game, interactionKey);
        return game;
    }

    private static View view(GameSession game, GameAction action) {
        Location location = locate(game, action.getCommanderId());
        return new View(action.getId(), game.getSlotKey(), action.getPlayerSeat(), action.getCommanderId(),
                location == null ? null : location.card().getName(), action.getSourceZone(), action.getDestinationZone(),
                action.getResolutionReason(), location == null ? action.getAmount() : location.card().getCommanderManaTax(),
                action.getVersion(), action.getState(), action.getReturnToCommandZone(), action.getGameMessageId());
    }

    private static Location locate(GameSession game, Long id) {
        for (PlayerGameState player : game.getPlayers()) {
            for (Map.Entry<Zone, List<GameCardInstance>> zone : zones(player).entrySet()) {
                for (GameCardInstance card : zone.getValue()) {
                    if (Objects.equals(card.getId(), id)) {
                        return new Location(card, zone.getKey(), zone.getValue(), player.getPlayerId());
                    }
                }
            }
        }
        return null;
    }

    private static Map<Zone, List<GameCardInstance>> zones(PlayerGameState player) {
        return Map.of(Zone.LIBRARY, player.getDeck(), Zone.HAND, player.getHand(), Zone.BATTLEFIELD, player.getBattlefield(),
                Zone.GRAVEYARD, player.getGraveyard(), Zone.EXILE, player.getExiled(), Zone.LANDS, player.getLands(),
                Zone.COMMAND_ZONE, player.getCommandZone());
    }

    private static void setDestination(GameCardInstance card, Zone zone) {
        card.setInGraveyard(zone == Zone.GRAVEYARD);
        card.setInExile(zone == Zone.EXILE);
        card.setForetold(false);
        card.setFaceDown(false);
        card.setTapped(false);
        card.setSummoningSick(false);
    }

    private static ResponseStatusException conflict(String reason) {
        return new ResponseStatusException(HttpStatus.CONFLICT, reason);
    }

    private static ResponseStatusException bad(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }
}
