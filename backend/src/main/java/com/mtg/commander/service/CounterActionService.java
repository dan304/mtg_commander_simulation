package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardCounter;
import com.mtg.commander.model.GameCardInstance;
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
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class CounterActionService extends GameActionService {
    public record Start(String slotKey, Long gameVersion, List<Long> cardIds, String counterType,
                        String counterName, Integer amount, Boolean mayAdd, Boolean removal, Integer recipientSeat) {
        public Start(String slotKey, Long gameVersion, List<Long> cardIds, String counterType,
                     String counterName, Integer amount, Boolean mayAdd) {
            this(slotKey, gameVersion, cardIds, counterType, counterName, amount, mayAdd, false, null);
        }
    }
    public record Request(String slotKey, Long gameVersion, Integer seat, List<Long> cardIds, String counterType,
                          String counterName, Integer amount, String source, String reason, Boolean removal) {
        public Request(String slotKey, Long gameVersion, Integer seat, List<Long> cardIds, String counterType,
                       String counterName, Integer amount, String source, String reason) {
            this(slotKey, gameVersion, seat, cardIds, counterType, counterName, amount, source, reason, false);
        }
    }
    public record Choice(String slotKey, Integer seat, Long actionVersion, Boolean accept) {}
    public record Review(String slotKey, Long version, Boolean approve, String reason, Boolean retry) {
        public Review(String slotKey, Long version, Boolean approve, String reason) {
            this(slotKey, version, approve, reason, false);
        }
    }
    /** A corrected submission of a request the administrator returned with "Try again". */
    public record Revision(String slotKey, Long gameVersion, Integer seat, Long actionVersion, List<Long> cardIds,
                           String counterType, String counterName, Integer amount, String reason) {}
    /** How many tokens of one stack of identical tokens were selected. */
    public record Stack(String name, int selected, int total) {}
    public record View(long id, int seat, List<Long> cardIds, String counterType, String counterName,
                       int amount, long version, String state, boolean mayAdd, String result,
                       Long messageId, Long leaseId, boolean removal, Integer requesterSeat, List<Stack> stacks) {}
    public record AdminView(View action, int requesterSeat, String source, String reason, Instant expiresAt) {}
    public record AiDeliveryRequested(String slotKey, long gameId, long messageId) {}
    public record ClosePromptRequested(long gameId, long messageId) {}

    private static final List<String> TYPES = List.of("+1/+1", "-1/-1", "Charge", "Loyalty", "Poison",
            "Energy", "Stun", "Saga", "Quest", "Persist", "Progress", "Other");
    private final AccessRecordService accessRecords;
    private final AccessLeaseRepository leases;
    private final GameSessionRepository games;
    private final PlayerSeatService seats;
    private final ApplicationEventPublisher events;
    private final ObjectMapper mapper;

    public CounterActionService(ActiveGameService activeGames, GameActionRepository actions,
            GameMessageService messages, EntityManager entityManager, Clock clock, AccessRecordService accessRecords,
            AccessLeaseRepository leases, GameSessionRepository games, PlayerSeatService seats,
            ApplicationEventPublisher events, ObjectMapper mapper) {
        super(activeGames, actions, messages, entityManager, clock);
        this.accessRecords = accessRecords;
        this.leases = leases;
        this.games = games;
        this.seats = seats;
        this.events = events;
        this.mapper = mapper;
    }

    @Transactional
    public View start(Start input) {
        if (input == null || input.gameVersion() == null || input.mayAdd() == null) {
            throw bad("A game version and choice setting are required.");
        }
        validateInput(input.cardIds(), input.counterType(), input.counterName(), input.amount());
        GameSession game = lockActiveGame(input.slotKey());
        requireVersion(game, input.gameVersion());
        boolean removal = Boolean.TRUE.equals(input.removal());
        Target target = target(game, input.cardIds());
        if ((removal || target.mixed()) && input.recipientSeat() == null) {
            throw bad("Select a player to receive the counter action.");
        }
        boolean independent = removal || input.recipientSeat() != null;
        PlayerGameState recipient = independent
                ? requirePlayer(game, input.recipientSeat(), "Select a player to receive the counter action.")
                : target.controller();
        List<Stack> stacks = stacks(game, target.cards());
        if (input.mayAdd()) {
            GameMessage prompt = sendActionMessage(game, recipient.getPlayerId(),
                    description(target.cards(), input.counterName(), input.amount(), true, removal) + stackText(stacks));
            GameAction action = create(game, recipient, GameAction.State.LEASED, input.cardIds(),
                    input.counterType(), input.counterName(), input.amount(), true, prompt.getId(), null, null,
                    new CounterRouting(removal, independent, stacks));
            deliver(game, recipient.getPlayerId(), prompt);
            return view(action);
        }
        String result = apply(game, target.cards(), input.counterType(), input.counterName(), input.amount(), removal)
                + stackText(stacks);
        GameMessage info = messages.information(game, recipient.getPlayerId(), result);
        GameAction action = create(game, recipient, GameAction.State.COMPLETED, input.cardIds(),
                input.counterType(), input.counterName(), input.amount(), false, info.getId(), null, null,
                new CounterRouting(removal, independent, stacks));
        action.setResolutionReason(result);
        deliver(game, recipient.getPlayerId(), info);
        return view(action);
    }

    @Transactional
    public View request(Request input) {
        if (input == null || input.seat() == null || input.gameVersion() == null) {
            throw bad("A game version and requesting player are required.");
        }
        validateInput(input.cardIds(), input.counterType(), input.counterName(), input.amount());
        GameSession game = lockActiveGame(input.slotKey());
        requireVersion(game, input.gameVersion());
        PlayerGameState requester = requirePlayer(game, input.seat(), "The requesting player is not active.");
        boolean removal = Boolean.TRUE.equals(input.removal());
        Target target = target(game, input.cardIds());
        boolean independent = removal || target.mixed();
        PlayerGameState recipient = independent ? requester : target.controller();
        AccessRequest request = accessRecords.createCounterRequest(new AccessRecordService.NewRequest(input.seat(),
                recipient.getPlayerId(), removal ? AccessScope.REMOVE_COUNTERS : AccessScope.ADD_COUNTERS,
                input.source(), input.reason(),
                input.amount(), null), isHuman(input.seat()));
        List<Stack> stacks = stacks(game, target.cards());
        GameMessage message = messages.send(game.getSlotKey(), GameMessage.Participant.player(input.seat()),
                GameMessage.Participant.ADMIN, "Request: " + description(target.cards(), input.counterName(),
                        input.amount(), true, removal) + stackText(stacks) + " Source: " + request.getSourceCardName()
                        + ". Reason: " + request.getReason(), null);
        GameAction action = create(game, recipient, GameAction.State.PROPOSED, input.cardIds(),
                input.counterType(), input.counterName(), input.amount(), false, message.getId(),
                request.getId(), input.seat(), new CounterRouting(removal, independent, stacks));
        return view(action);
    }

    @Transactional
    public View revise(long actionId, Revision input) {
        if (input == null || input.seat() == null || input.gameVersion() == null) {
            throw bad("A game version and requesting player are required.");
        }
        validateInput(input.cardIds(), input.counterType(), input.counterName(), input.amount());
        GameSession game = lockActiveGame(input.slotKey());
        requireVersion(game, input.gameVersion());
        GameAction action = find(game, actionId);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        boolean human = isHuman(input.seat());
        // AI replies name only the action; a human dialog must also match the version it was shown.
        boolean stale = input.actionVersion() == null ? human : action.getVersion() != input.actionVersion();
        if (action.getState() != GameAction.State.TRY_AGAIN
                || !Objects.equals(action.getCounterRequesterSeat(), input.seat()) || stale) {
            throw conflict("The counter request is not waiting for a revision.");
        }
        PlayerGameState requester = requirePlayer(game, input.seat(), "The requesting player is not active.");
        boolean removal = action.isCounterRemoval();
        Target target = target(game, input.cardIds());
        boolean independent = removal || target.mixed();
        PlayerGameState recipient = independent ? requester : target.controller();
        if (!removal) {
            validateTotals(target.cards(), input.counterType(), input.counterName(), input.amount());
        }
        AccessRequest request = accessRecords.reviseCounterRequest(action.getCounterRequestId(),
                recipient.getPlayerId(), input.amount(), input.reason(), human);
        List<Stack> stacks = stacks(game, target.cards());
        GameMessage message = replyToActionMessage(game.getSlotKey(), input.seat(), "Revised request: "
                + description(target.cards(), input.counterName(), input.amount(), true, removal) + stackText(stacks)
                + " Reason: " + request.getReason(), action.getResponseMessageId());
        action.setPlayerSeat(recipient.getPlayerId());
        action.setAmount(input.amount());
        action.setCounterTargetIds(encodeIds(input.cardIds()));
        action.setCounterType(input.counterType().trim());
        action.setCounterName(input.counterName().trim());
        action.setCounterStacks(writeStacks(stacks));
        action.setCounterRecipientIndependent(independent);
        action.setGameMessageId(message.getId());
        action.setResponseMessageId(null);
        action.setResolutionReason(null);
        action.setState(GameAction.State.PROPOSED);
        entityManager.flush();
        return view(action);
    }

    @EventListener
    public void decided(AccessRecordService.CounterDecided event) {
        AccessRequest request = event.request();
        GameSession game = activeGameForUpdate("There is no active game.");
        entityManager.lock(game, LockModeType.PESSIMISTIC_WRITE);
        GameAction action = actions.findFirstByGameSessionIdAndCounterRequestIdOrderByIdAsc(game.getId(), request.getId())
                .orElseThrow(() -> conflict("The shared counter request is missing."));
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        boolean awaitingRevision = action.getState() == GameAction.State.TRY_AGAIN;
        if (action.getState() != GameAction.State.PROPOSED
                && !(awaitingRevision && request.getStatus() != AccessRequestStatus.APPROVED)) {
            throw conflict("The counter request has already been decided.");
        }
        int requester = request.getRequesterSeat();
        if (request.getStatus() != AccessRequestStatus.APPROVED) {
            if (awaitingRevision && action.getResponseMessageId() != null) {
                events.publishEvent(new ClosePromptRequested(game.getId(), action.getResponseMessageId()));
            }
            GameMessage response = sendActionMessage(game.getSlotKey(), requester, "Counter request "
                    + request.getStatus().name().toLowerCase(Locale.ROOT) + ". "
                    + Objects.toString(request.getDecisionReason(), ""), action.getGameMessageId());
            response.setResponseRequired(false);
            action.setResponseMessageId(response.getId());
            action.setResolutionReason(response.getText());
            action.setState(GameAction.State.DISMISSED);
            deliver(game, requester, response);
            return;
        }
        if (event.leases().size() != 1) {
            throw bad("A counter request requires one lease.");
        }
        AccessLease lease = event.leases().getFirst();
        action.setLeaseId(lease.getId());
        action.setLeaseUse(lease.getUsesConsumed());
        action.setState(GameAction.State.LEASED);
        if (isHuman(requester)) {
            applyLease(game, action, lease, requester);
        } else {
            GameMessage prompt = sendActionMessage(game.getSlotKey(), requester,
                    "Counter request approved. Use COUNTER_LEASE with leaseId " + lease.getId() + ".",
                    action.getGameMessageId());
            action.setResponseMessageId(prompt.getId());
            deliver(game, requester, prompt);
        }
    }

    @EventListener
    public void leaseEnded(AccessRecordService.CounterLeaseEnded event) {
        AccessLease lease = event.lease();
        GameAction action = actions.findByGameSessionIdAndLeaseIdAndLeaseUse(
                lease.getGameSessionId(), lease.getId(), lease.getUsesConsumed()).orElse(null);
        if (action == null || action.getType() != GameAction.Type.COUNTERS) {
            return;
        }
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (action.getState() != GameAction.State.LEASED || action.isCounterMayBeDeclined()) {
            return;
        }
        GameSession game = games.findById(lease.getGameSessionId()).orElseThrow(CounterActionService::notFound);
        if (action.getResponseMessageId() != null) {
            events.publishEvent(new ClosePromptRequested(game.getId(), action.getResponseMessageId()));
        }
        action.setState(GameAction.State.DISMISSED);
        action.setResolutionReason("The counter lease was " + lease.getStatus().name().toLowerCase(Locale.ROOT)
                + "; no counters were " + (action.isCounterRemoval() ? "removed." : "added."));
        GameMessage info = messages.information(game, lease.getRequesterSeat(), action.getResolutionReason());
        action.setResponseMessageId(info.getId());
        if (game.isActiveGame()) {
            deliver(game, lease.getRequesterSeat(), info);
        }
    }

    @Transactional(readOnly = true)
    public List<AdminView> reviews(String slotKey) {
        GameSession game = activeGame(slotKey);
        return actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(action -> action.getType() == GameAction.Type.COUNTERS
                        && (action.getState() == GameAction.State.PROPOSED
                        || action.getState() == GameAction.State.TRY_AGAIN))
                .map(action -> {
                    AccessRequest request = accessRecords.getRequestForRequester(action.getCounterRequestId(),
                            action.getCounterRequesterSeat());
                    return new AdminView(view(action), request.getRequesterSeat(), request.getSourceCardName(),
                            request.getReason(), request.getExpiresAt());
                }).toList();
    }

    @Transactional
    public void review(long actionId, Review review) {
        boolean retry = review != null && Boolean.TRUE.equals(review.retry());
        if (review == null || review.version() == null || review.approve() == null
                || (retry && review.approve())) {
            throw bad("An action version and one review outcome are required.");
        }
        if (retry && (review.reason() == null || review.reason().isBlank() || review.reason().trim().length() > 500)) {
            throw bad("A reason of at most 500 characters is required to ask for another try.");
        }
        GameSession game = lockActiveGame(review.slotKey());
        GameAction action = find(game, actionId);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        boolean dismiss = !review.approve() && !retry;
        if (action.getCounterRequestId() == null || action.getVersion() != review.version()
                || (action.getState() != GameAction.State.PROPOSED
                && !(dismiss && action.getState() == GameAction.State.TRY_AGAIN))) {
            throw conflict("The counter request has changed.");
        }
        AccessRequest request = accessRecords.getPendingRequestForAdmin(action.getCounterRequestId());
        if (retry) {
            askForRevision(game, action, request, review.reason().trim());
            return;
        }
        if (dismiss) {
            accessRecords.deny(request.getId(), "human", review.reason());
            return;
        }
        Target target = actionTarget(game, action);
        if (!action.isCounterRemoval()) {
            validateTotals(target.cards(), action.getCounterType(), action.getCounterName(), action.getAmount());
        }
        accessRecords.approve(request.getId(), "human", List.of(new AccessRecordService.GrantDefinition(
                counterScope(action), request.getTargetSeat(), request.getRequestedAmount(), null, null,
                Duration.ofMinutes(10), 1)), review.reason());
    }

    private void askForRevision(GameSession game, GameAction action, AccessRequest request, String reason) {
        int requester = request.getRequesterSeat();
        accessRecords.holdForRevision(request.getId());
        String text = "Counter request needs another try: " + reason;
        if (!isHuman(requester)) {
            text += "\nPrevious request: " + (action.isCounterRemoval() ? "remove up to " : "add ")
                    + action.getAmount() + " " + action.getCounterName() + " counter(s) on each of cards "
                    + action.getCounterTargetIds() + ". Send COUNTER_REVISE with actionId " + action.getId()
                    + " and the corrected cardIds, counterType, amount and reasoning.";
        }
        GameMessage prompt = sendActionMessage(game.getSlotKey(), requester, text, action.getGameMessageId());
        prompt.setResponseRequired(true);
        action.setResponseMessageId(prompt.getId());
        action.setResolutionReason(reason);
        action.setState(GameAction.State.TRY_AGAIN);
        entityManager.flush();
        deliver(game, requester, prompt);
    }

    @Transactional(readOnly = true)
    public List<View> pending(String slotKey, int seat) {
        GameSession game = activeGame(slotKey);
        requirePlayer(game, seat, "The player is not active.");
        return actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(action -> action.getType() == GameAction.Type.COUNTERS && awaits(action, seat))
                .map(this::view).toList();
    }

    private boolean awaits(GameAction action, int seat) {
        if (action.getState() == GameAction.State.TRY_AGAIN) {
            return Objects.equals(action.getCounterRequesterSeat(), seat) && isHuman(seat);
        }
        return action.getPlayerSeat() == seat
                && ((action.getState() == GameAction.State.LEASED && action.isCounterMayBeDeclined())
                || (isHuman(seat) && action.getState() == GameAction.State.COMPLETED
                && !action.isCounterResultAcknowledged()));
    }

    @Transactional
    public View choose(long actionId, Choice choice) {
        if (choice == null || choice.seat() == null || choice.actionVersion() == null || choice.accept() == null) {
            throw bad("A player, action version and choice are required.");
        }
        GameSession game = lockActiveGame(choice.slotKey());
        GameAction action = find(game, actionId);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (action.getPlayerSeat() != choice.seat() || action.getState() != GameAction.State.LEASED
                || !action.isCounterMayBeDeclined() || action.getVersion() != choice.actionVersion()) {
            throw conflict("The counter choice is no longer available.");
        }
        if (choice.accept()) {
            Target target = actionTarget(game, action);
            action.setResolutionReason(execute(game, action, target));
            action.setState(GameAction.State.COMPLETED);
        } else {
            action.setState(GameAction.State.DISMISSED);
            action.setResolutionReason("The player declined the counter "
                    + (action.isCounterRemoval() ? "removal." : "addition."));
        }
        GameMessage reply = replyToActionMessage(game.getSlotKey(), choice.seat(), action.getResolutionReason(),
                action.getGameMessageId());
        action.setResponseMessageId(reply.getId());
        entityManager.flush();
        return view(action);
    }

    @Transactional
    public View useLease(int seat, long leaseId) {
        GameSession game = lockActiveGame(activeGames.getActiveGame().getSlotKey());
        AccessLease lease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == seat && Objects.equals(found.getGameSessionId(), game.getId())
                        && (found.getScope() == AccessScope.ADD_COUNTERS
                        || found.getScope() == AccessScope.REMOVE_COUNTERS))
                .orElseThrow(CounterActionService::notFound);
        GameAction action = actions.findByGameSessionIdAndLeaseIdAndLeaseUse(game.getId(), leaseId,
                lease.getUsesConsumed()).orElseThrow(CounterActionService::notFound);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        applyLease(game, action, lease, seat);
        return view(action);
    }

    @Transactional
    public void acknowledge(String slotKey, int seat, long actionId) {
        GameSession game = lockActiveGame(slotKey);
        GameAction action = find(game, actionId);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (!isHuman(seat) || action.getPlayerSeat() != seat || action.getState() != GameAction.State.COMPLETED
                || action.isCounterResultAcknowledged()) {
            throw conflict("The counter result is no longer available.");
        }
        action.setCounterResultAcknowledged(true);
    }

    private void applyLease(GameSession game, GameAction action, AccessLease lease, int requester) {
        if (action.getType() != GameAction.Type.COUNTERS || action.getState() != GameAction.State.LEASED
                || action.isCounterMayBeDeclined() || !Objects.equals(action.getLeaseId(), lease.getId())
                || !Objects.equals(action.getCounterRequesterSeat(), requester) || lease.getMaxAmount() != action.getAmount()
                || lease.getTargetSeat() != action.getPlayerSeat() || lease.getScope() != counterScope(action)) {
            throw conflict("The counter lease does not match the action.");
        }
        Target target = actionTarget(game, action);
        if (!action.isCounterRemoval()) {
            validateTotals(target.cards(), action.getCounterType(), action.getCounterName(), action.getAmount());
        }
        accessRecords.consume(lease.getId(), requester, isHuman(requester));
        String result = execute(game, action, target);
        action.setState(GameAction.State.COMPLETED);
        action.setResolutionReason(result);
        if (isHuman(requester)) {
            GameMessage response = sendActionMessage(game.getSlotKey(), requester,
                    action.getResolutionReason(), action.getGameMessageId());
            response.setResponseRequired(false);
            action.setResponseMessageId(response.getId());
        } else {
            GameMessage reply = replyToActionMessage(game.getSlotKey(), requester,
                    action.getResolutionReason(), action.getResponseMessageId());
            action.setResponseMessageId(reply.getId());
        }
        if (requester != action.getPlayerSeat()) {
            GameMessage info = messages.information(game, action.getPlayerSeat(), action.getResolutionReason());
            deliver(game, action.getPlayerSeat(), info);
        }
        entityManager.flush();
    }

    /** Applies the counters and records the token stack quantities as they were just before. */
    private String execute(GameSession game, GameAction action, Target target) {
        List<Stack> stacks = stacks(game, target.cards());
        action.setCounterStacks(writeStacks(stacks));
        return apply(game, target.cards(), action.getCounterType(), action.getCounterName(), action.getAmount(),
                action.isCounterRemoval()) + stackText(stacks);
    }

    private static List<Stack> stacks(GameSession game, List<GameCardInstance> targets) {
        List<GameCardInstance> allCards = game.getPlayers().stream().flatMap(player ->
                java.util.stream.Stream.concat(player.getBattlefield().stream(), player.getLands().stream())).toList();
        List<GameCardInstance> remaining = new ArrayList<>(targets.stream()
                .filter(card -> card.isToken() && !card.isFaceDown()).toList());
        List<Stack> stacks = new ArrayList<>();
        while (!remaining.isEmpty()) {
            GameCardInstance source = remaining.getFirst();
            List<GameCardInstance> zone = game.getPlayers().stream()
                    .flatMap(player -> java.util.stream.Stream.of(player.getBattlefield(), player.getLands()))
                    .filter(cards -> cards.contains(source)).findFirst().orElseThrow();
            List<GameCardInstance> stack = zone.stream().filter(card -> card == source || card.isToken()
                    && AiGameInformationService.sameTokenStack(source, card, allCards)).toList();
            int selected = (int) stack.stream().filter(remaining::contains).count();
            remaining.removeAll(stack);
            if (stack.size() > 1) {
                stacks.add(new Stack(source.getName(), selected, stack.size()));
            }
        }
        return stacks;
    }

    private static String stackText(List<Stack> stacks) {
        return stacks.isEmpty() ? "" : " Token stacks: " + stacks.stream()
                .map(stack -> stack.selected() + " of " + stack.total() + " " + stack.name() + " tokens")
                .collect(java.util.stream.Collectors.joining("; ")) + ".";
    }

    private String writeStacks(List<Stack> stacks) {
        try {
            return stacks.isEmpty() ? null : mapper.writeValueAsString(stacks);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Token stack quantities could not be saved.", exception);
        }
    }

    private List<Stack> readStacks(String json) {
        try {
            return json == null ? List.of()
                    : mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, Stack.class));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Saved token stack quantities are unreadable.", exception);
        }
    }

    private GameAction create(GameSession game, PlayerGameState player, GameAction.State state, List<Long> ids,
            String type, String name, int amount, boolean mayAdd, long messageId, Long requestId, Integer requester,
            CounterRouting routing) {
        return createAction(game, player, GameAction.Type.COUNTERS, state, amount, action -> {
            action.setCounterTargetIds(encodeIds(ids));
            action.setCounterType(type.trim());
            action.setCounterName(name.trim());
            action.setCounterMayBeDeclined(mayAdd);
            action.setGameMessageId(messageId);
            action.setCounterRequestId(requestId);
            action.setCounterRequesterSeat(requester);
            action.setCounterRemoval(routing.removal());
            action.setCounterRecipientIndependent(routing.independent());
            action.setCounterStacks(writeStacks(routing.stacks()));
        });
    }

    private Target actionTarget(GameSession game, GameAction action) {
        Target target = target(game, decodeIds(action.getCounterTargetIds()));
        if (!action.isCounterRemoval() && !action.isCounterRecipientIndependent()
                && (target.mixed() || target.controller().getPlayerId() != action.getPlayerSeat())) {
            throw conflict("The target card's controller has changed.");
        }
        return target;
    }

    private Target target(GameSession game, List<Long> ids) {
        List<GameCardInstance> cards = new ArrayList<>();
        PlayerGameState controller = null;
        boolean mixed = false;
        for (Long id : ids) {
            PlayerGameState found = game.getPlayers().stream().filter(player ->
                    player.getBattlefield().stream().anyMatch(card -> Objects.equals(card.getId(), id))
                    || player.getLands().stream().anyMatch(card -> Objects.equals(card.getId(), id)))
                    .findFirst().orElseThrow(() -> conflict("A target is no longer on the battlefield."));
            if (controller == null) {
                controller = found;
            } else if (controller.getPlayerId() != found.getPlayerId()) {
                mixed = true;
            }
            cards.add(java.util.stream.Stream.concat(found.getBattlefield().stream(), found.getLands().stream())
                    .filter(card -> Objects.equals(card.getId(), id)).findFirst().orElseThrow());
        }
        return new Target(controller, List.copyOf(cards), mixed);
    }

    private String apply(GameSession game, List<GameCardInstance> cards, String type, String name, int amount,
                         boolean removal) {
        if (!removal) {
            validateTotals(cards, type, name, amount);
        }
        List<String> removed = new ArrayList<>();
        for (GameCardInstance card : cards) {
            if (removal) {
                removed.add("#" + card.getId() + ": " + removeMatching(card, type, name, amount));
            } else {
                GameCardCounter counter = card.getCounters().stream()
                        .filter(item -> matches(item, type, name))
                        .findFirst().orElse(null);
                if (counter == null) {
                    card.getCounters().add(new GameCardCounter(card, type.trim(), name.trim(), amount));
                } else {
                    counter.setAmount(counter.getAmount() + amount);
                }
            }
        }
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return removal ? "Removed " + name.trim() + " counter(s) from " + String.join(", ", removed) + "."
                : description(cards, name, amount, false, false);
    }

    private static int removeMatching(GameCardInstance card, String type, String name, int amount) {
        int remaining = amount;
        Iterator<GameCardCounter> iterator = card.getCounters().iterator();
        while (iterator.hasNext() && remaining > 0) {
            GameCardCounter counter = iterator.next();
            if (!matches(counter, type, name)) {
                continue;
            }
            int count = Math.min(remaining, Math.max(counter.getAmount(), 0));
            remaining -= count;
            if (count == counter.getAmount()) {
                iterator.remove();
            } else {
                counter.setAmount(counter.getAmount() - count);
            }
        }
        return amount - remaining;
    }

    private static void validateTotals(List<GameCardInstance> cards, String type, String name, int amount) {
        for (GameCardInstance card : cards) {
            for (GameCardCounter counter : card.getCounters()) {
                if (matches(counter, type, name)
                        && (long) counter.getAmount() + amount > Integer.MAX_VALUE) {
                    throw bad("The counter total is out of range.");
                }
            }
        }
    }

    private static boolean matches(GameCardCounter counter, String type, String name) {
        String normalizedType = type.trim();
        String normalizedName = name.trim();
        if (!counter.getName().equalsIgnoreCase(normalizedName)) {
            return false;
        }
        if (counter.getType().equalsIgnoreCase(normalizedType)) {
            return true;
        }
        // Legacy additions stored even built-in counter names with type OTHER.
        return (counter.getType().equalsIgnoreCase("Other") && normalizedType.equalsIgnoreCase(normalizedName)
                || normalizedType.equalsIgnoreCase("Other") && counter.getType().equalsIgnoreCase(normalizedName))
                && TYPES.stream().anyMatch(known -> !known.equals("Other") && known.equalsIgnoreCase(normalizedName));
    }

    private static void validateInput(List<Long> ids, String type, String name, Integer amount) {
        if (ids == null || ids.isEmpty() || ids.size() > 99 || ids.stream().anyMatch(id -> id == null || id < 1)
                || ids.stream().distinct().count() != ids.size()) {
            throw bad("Select between 1 and 99 distinct target cards.");
        }
        if (type == null || !TYPES.contains(type.trim()) || name == null || name.isBlank()
                || name.trim().length() > 100 || (!"Other".equals(type.trim()) && !type.trim().equals(name.trim()))
                || amount == null || amount < 1 || amount > 99) {
            throw bad("A valid counter type, name and amount from 1 to 99 are required.");
        }
    }

    public static String typeForName(String name) {
        return TYPES.stream().filter(type -> type.equalsIgnoreCase(name.trim()))
                .findFirst().orElse("Other");
    }

    private GameAction find(GameSession game, long id) {
        return actions.findById(id).filter(action -> action.getType() == GameAction.Type.COUNTERS
                && Objects.equals(action.getGameSessionId(), game.getId())).orElseThrow(CounterActionService::notFound);
    }

    private boolean isHuman(int seat) {
        return seats.listSeats().stream().filter(entry -> entry.seat() == seat).findFirst()
                .orElseThrow(() -> bad("The player seat is unavailable.")).human();
    }

    private void deliver(GameSession game, int seat, GameMessage message) {
        if (!isHuman(seat)) {
            events.publishEvent(new AiDeliveryRequested(game.getSlotKey(), game.getId(), message.getId()));
        }
    }

    private View view(GameAction action) {
        return new View(action.getId(), action.getPlayerSeat(), decodeIds(action.getCounterTargetIds()),
                action.getCounterType(), action.getCounterName(), action.getAmount(), action.getVersion(),
                action.getState().name(), action.isCounterMayBeDeclined(), action.getResolutionReason(),
                action.getGameMessageId(), action.getLeaseId(), action.isCounterRemoval(),
                action.getCounterRequesterSeat(), readStacks(action.getCounterStacks()));
    }

    /** Points the ids in an AI seat's pending prompt at the records of a copied game. */
    static String retargetPrompt(String text, long actionId, long copiedActionId, Long leaseId, Long copiedLeaseId,
                                 String cardIds, String copiedCardIds) {
        String result = text.replace("actionId " + actionId + " ", "actionId " + copiedActionId + " ")
                .replace("on each of cards " + cardIds + ".", "on each of cards " + copiedCardIds + ".");
        return leaseId == null ? result
                : result.replace("leaseId " + leaseId + ".", "leaseId " + copiedLeaseId + ".")
                        .replace("leaseId " + leaseId + " ", "leaseId " + copiedLeaseId + " ");
    }

    private static String description(List<GameCardInstance> cards, String name, int amount, boolean optional,
                                      boolean removal) {
        return (removal ? "You may remove up to " : optional ? "You may add " : "Added ")
                + amount + " " + name.trim() + " counter(s) " + (removal ? "from " : "to ")
                + (cards.size() > 1 ? "each of " : "")
                + cards.stream().map(card -> "#" + card.getId())
                .collect(java.util.stream.Collectors.joining(", ")) + ".";
    }

    private static AccessScope counterScope(GameAction action) {
        return action.isCounterRemoval() ? AccessScope.REMOVE_COUNTERS : AccessScope.ADD_COUNTERS;
    }

    private static void requireVersion(GameSession game, long version) {
        if (game.getVersion() != version) {
            throw conflict("The game has changed. Reload before changing counters.");
        }
    }

    private record Target(PlayerGameState controller, List<GameCardInstance> cards, boolean mixed) {}
    private record CounterRouting(boolean removal, boolean independent, List<Stack> stacks) {}

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "The counter action is not available.");
    }
}
