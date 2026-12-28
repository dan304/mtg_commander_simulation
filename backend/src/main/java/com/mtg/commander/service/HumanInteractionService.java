package com.mtg.commander.service;

import com.mtg.commander.model.AccessRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.OrchestratorDtos.CreateDecisionRequest;
import com.mtg.commander.dto.OrchestratorDtos.CreateDecisionResponse;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.GameActionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.time.Instant;

@Service
public class HumanInteractionService {
    public record Request(String slotKey, Long gameVersion, Integer seat, String action, Integer amount,
                          Integer commanderSourceSeat, List<Long> libraryIds, List<Long> handIds,
                          List<Long> keepOnTop, List<Long> toGraveyard,
                          List<Long> newHandIds, List<Long> newLibraryIds,
                          LibrarySearchService.Spec searchOptions) {
        public Request(String slotKey, Long gameVersion, Integer seat, String action, Integer amount,
                Integer commanderSourceSeat, List<Long> libraryIds, List<Long> handIds,
                List<Long> keepOnTop, List<Long> toGraveyard, List<Long> newHandIds, List<Long> newLibraryIds) {
            this(slotKey, gameVersion, seat, action, amount, commanderSourceSeat, libraryIds, handIds,
                    keepOnTop, toGraveyard, newHandIds, newLibraryIds, null);
        }
    }
    public record PlayerState(int seat, int life, int poison, Map<Integer, Integer> commanderDamage,
                              List<Long> libraryIds, List<Long> handIds, List<Long> graveyardIds) {}
    public record Result(String status, long decisionId, Long gameVersion, PlayerState playerState) {}
    public enum Actor { ADMIN, AUTHENTICATED_PLAYER, SHARED_DEVICE }

    private static final Set<String> ACTIONS = Set.of("DRAW", "SET_LIFE", "SET_POISON",
            "SET_COMMANDER_DAMAGE", "SCRY", "SURVEIL", "SEARCH_IN_DECK", "SHUFFLE", "EDIT_HAND");
    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final GameActionRepository scries;
    private final DecisionQueueRepository decisions;
    private final OrchestratorService orchestrator;
    private final HumanScryService humanScry;
    private final DrawActionService draws;
    private final ObjectMapper mapper;
    private final EntityManager entityManager;
    private final CommanderReturnService commanders;
    private final SearchActionService searches;

    public HumanInteractionService(ActiveGameService activeGames, PlayerSeatService seats,
            GameActionRepository scries, DecisionQueueRepository decisions, OrchestratorService orchestrator,
            HumanScryService humanScry, DrawActionService draws, ObjectMapper mapper, EntityManager entityManager,
            CommanderReturnService commanders, SearchActionService searches) {
        this.activeGames = activeGames;
        this.seats = seats;
        this.scries = scries;
        this.decisions = decisions;
        this.orchestrator = orchestrator;
        this.humanScry = humanScry;
        this.draws = draws;
        this.mapper = mapper;
        this.entityManager = entityManager;
        this.commanders = commanders;
        this.searches = searches;
    }

    @Transactional
    public Result submit(Request request, Actor actor, boolean skipApproval) {
        if (actor == null || (skipApproval && actor != Actor.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Skipping approval requires administrator control.");
        }
        GameSession game = lock(request);
        seats.validateInteractionSeat(request.seat(), actor == Actor.ADMIN);
        PlayerGameState player = validate(game, request);
        if ("SEARCH_IN_DECK".equals(request.action())) {
            if (actor == Actor.ADMIN) {
                SearchActionService.View action = searches.start(new SearchActionService.Start(request.slotKey(),
                        request.gameVersion(), request.seat(), request.amount(), request.searchOptions(),
                        request.libraryIds()));
                return new Result("ACTION_STARTED", action.id(), game.getVersion(), null);
            }
            AccessRequest proposed = searches.request(new SearchActionService.Request(
                    request.slotKey(), request.seat(), request.seat(), request.amount(), "Human search request",
                    "Search the library using the requested options.", request.searchOptions()));
            return new Result("PENDING", proposed.getId(), null, null);
        }
        CreateDecisionResponse created = orchestrator.createDecision(new CreateDecisionRequest(request.seat(),
                DecisionQueueItem.TYPE_PLAYER_ACTION, describe(request)), request.slotKey());
        DecisionQueueItem decision = decisions.findByIdAndGameSessionId(created.decisionId(), game.getId()).orElseThrow();
        try {
            decision.setActionPayload(mapper.writeValueAsString(Map.of("action", "HUMAN_INTERACTION", "request", request)));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not store interaction.", exception);
        }

        if (actor == Actor.AUTHENTICATED_PLAYER
                || (actor == Actor.ADMIN && !skipApproval && !"SEARCH_IN_DECK".equals(request.action()))) {
            return new Result("PENDING", created.decisionId(), null, null);
        }
        execute(game, player, request);
        orchestrator.resolveDirectAction(created.decisionId());
        entityManager.flush();
        String status = "SEARCH_IN_DECK".equals(request.action()) ? "ACTION_STARTED" : "COMPLETED";
        return new Result(status, created.decisionId(), game.getVersion(), state(player));
    }

    private static String describe(Request request) {
        String text = "Human player " + request.seat() + ": " + request.action()
                + (request.amount() == null ? "" : " " + request.amount());
        if (request.commanderSourceSeat() != null) {
            text += "; commander source seat " + request.commanderSourceSeat();
        }
        if (Set.of("DRAW", "SCRY", "SURVEIL").contains(request.action())) {
            text += "; inspected card IDs "
                    + request.libraryIds().subList(0, Math.min(request.amount(), request.libraryIds().size()));
        }
        if ("SURVEIL".equals(request.action())) {
            text += "; keep " + request.keepOnTop() + "; graveyard " + request.toGraveyard();
        }
        if ("SEARCH_IN_DECK".equals(request.action()) && request.searchOptions() != null) {
            text += "; search options " + request.searchOptions();
        }
        if ("EDIT_HAND".equals(request.action())) {
            text += "; resulting hand " + request.newHandIds() + "; resulting library " + request.newLibraryIds();
        }
        if (text.length() > 4000) {
            throw bad("The interaction is too large for administrator review.");
        }
        return text;
    }

    @Transactional
    public void approve(Request request) {
        GameSession game = lock(request);
        seats.validateInteractionSeat(request.seat(), false);
        PlayerGameState player = validate(game, request);
        execute(game, player, request);
    }

    private GameSession lock(Request request) {
        if (request == null || request.slotKey() == null || request.gameVersion() == null
                || request.seat() == null || request.action() == null || !ACTIONS.contains(request.action())) {
            throw bad("A valid game, seat, version and supported action are required.");
        }
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || !Objects.equals(game.getSlotKey(), request.slotKey())
                || game.getVersion() != request.gameVersion()) {
            throw conflict("The active game or version changed.");
        }
        return game;
    }

    private PlayerGameState validate(GameSession game, Request request) {
        if (request.seat() < 1 || request.seat() > game.getPlayerCount()) {
            throw bad("The player is not active in this game.");
        }
        PlayerGameState player = game.getPlayers().stream()
                .filter(p -> p.getPlayerId() == request.seat()).findFirst()
                .orElseThrow(() -> bad("The player is not in this game."));
        if (!player.isHumanPlayer() || seats.listSeats().stream()
                .noneMatch(seat -> seat.seat() == request.seat() && seat.human())) {
            throw bad("The seat must be human.");
        }
        String action = request.action();
        if (Set.of("DRAW", "SCRY", "SURVEIL", "SEARCH_IN_DECK", "SHUFFLE", "EDIT_HAND").contains(action)) {
            if (scries.hasPendingLibraryAction(game.getId(), request.seat())) {
                throw conflict("The library has a pending action.");
            }
            if (request.libraryIds() == null || !ids(player.getDeck()).equals(request.libraryIds())) {
                throw conflict("The library snapshot changed.");
            }
        }
        if (Set.of("DRAW", "EDIT_HAND").contains(action)
                && (request.handIds() == null || !ids(player.getHand()).equals(request.handIds()))) {
            throw conflict("The hand snapshot changed.");
        }
        if (Set.of("DRAW", "SCRY", "SURVEIL", "SEARCH_IN_DECK").contains(action)) {
            if (request.amount() == null || request.amount() < 1 || request.amount() > 999
                    || (!"SEARCH_IN_DECK".equals(action) && player.getDeck().isEmpty())
                    || ("DRAW".equals(action) && request.amount() > player.getDeck().size())) {
                throw bad("Invalid quantity or empty library.");
            }
        }
        if ("SEARCH_IN_DECK".equals(action)) {
            searches.validateOptions(request.searchOptions());
        }
        if (Set.of("SET_LIFE", "SET_POISON", "SET_COMMANDER_DAMAGE").contains(action)
                && (request.amount() == null || request.amount() < ("SET_LIFE".equals(action) ? -999999 : 0)
                    || request.amount() > 999999)) {
            throw bad("Invalid value.");
        }
        if ("SET_COMMANDER_DAMAGE".equals(action) && (request.commanderSourceSeat() == null
                || request.commanderSourceSeat().equals(request.seat())
                || request.commanderSourceSeat() < 1 || request.commanderSourceSeat() > game.getPlayerCount()
                || game.getPlayers().stream().noneMatch(p -> p.getPlayerId() == request.commanderSourceSeat()))) {
            throw bad("A different valid commander source seat is required.");
        }
        if ("SET_LIFE".equals(action) && game.getPeaceTimeTurns() > 0
                && game.getTurnNumber() <= game.getPeaceTimeTurns() && request.amount() < player.getLifePoints()) {
            throw conflict("Life loss is blocked by peace time.");
        }
        if ("SURVEIL".equals(action) && (request.keepOnTop() != null || request.toGraveyard() != null)) {
            List<Long> preview = request.libraryIds().subList(0, Math.min(request.amount(), request.libraryIds().size()));
            requirePartition(preview, request.keepOnTop(), request.toGraveyard());
        }
        if ("EDIT_HAND".equals(action)) {
            List<Long> original = new ArrayList<>(request.libraryIds());
            original.addAll(request.handIds());
            requirePartition(original, request.newHandIds(), request.newLibraryIds());
        }
        return player;
    }

    private static void requirePartition(List<Long> original, List<Long> first, List<Long> second) {
        if (first == null || second == null) {
            throw bad("Both destination lists are required.");
        }
        List<Long> combined = new ArrayList<>(first);
        combined.addAll(second);
        if (combined.contains(null) || combined.size() != original.size()
                || new HashSet<>(combined).size() != combined.size()
                || !new HashSet<>(combined).equals(new HashSet<>(original))) {
            throw bad("Each source card must occur exactly once.");
        }
    }

    private void execute(GameSession game, PlayerGameState player, Request request) {
        Map<Long, String> commanderZones = commanders.locations(game);
        switch (request.action()) {
            case "SET_LIFE" -> player.setLifePoints(request.amount());
            case "SET_POISON" -> player.setPoisonCounters(request.amount());
            case "SET_COMMANDER_DAMAGE" -> player.getCommanderDamageByPlayerId()
                    .put(request.commanderSourceSeat(), request.amount());
            case "SCRY" -> {
                humanScry.start(new HumanScryService.Start(request.slotKey(), request.gameVersion(),
                        request.seat(), request.amount(), request.libraryIds()));
                return;
            }
            case "DRAW" -> {
                draws.start(new DrawActionService.Start(request.slotKey(), request.gameVersion(), request.seat(),
                        request.amount(), false));
                return;
            }
            case "SEARCH_IN_DECK" -> throw conflict(
                    "Search requests must be submitted through the shared search action workflow.");
            case "SHUFFLE" -> {
                List<GameCardInstance> shuffled = new ArrayList<>(player.getDeck());
                Collections.shuffle(shuffled);
                player.getDeck().clear();
                entityManager.flush();
                player.getDeck().addAll(shuffled);
            }
            case "SURVEIL" -> {
                HumanScryService.View started = humanScry.startSurveil(new HumanScryService.Start(request.slotKey(),
                        request.gameVersion(), request.seat(), request.amount(), request.libraryIds()));
                if (request.keepOnTop() != null || request.toGraveyard() != null) {
                    humanScry.complete(request.slotKey(), request.seat(), started.id(),
                            new HumanScryService.Layout(started.version(), List.of(), request.keepOnTop(),
                                    List.of(), request.toGraveyard()), GameAction.Type.SURVEIL);
                    commanders.observeSavedMoves(game, commanderZones, request.action());
                }
                return;
            }
            case "EDIT_HAND" -> {
                Map<Long, GameCardInstance> cards = byId(player.getDeck());
                cards.putAll(byId(player.getHand()));
                player.getDeck().clear();
                player.getHand().clear();
                entityManager.flush();
                request.newLibraryIds().forEach(id -> player.getDeck().add(cards.get(id)));
                request.newHandIds().forEach(id -> player.getHand().add(cards.get(id)));
            }
            default -> throw bad("Unsupported action.");
        }
        Instant now = Instant.now();
        game.setUpdatedAt(now.equals(game.getUpdatedAt()) ? now.plusNanos(1) : now);
        entityManager.flush();
        commanders.observeSavedMoves(game, commanderZones, request.action());
    }

    private static Map<Long, GameCardInstance> byId(List<GameCardInstance> cards) {
        Map<Long, GameCardInstance> result = new HashMap<>();
        cards.forEach(card -> result.put(card.getId(), card));
        return result;
    }

    private static List<Long> ids(List<GameCardInstance> cards) {
        return cards.stream().map(GameCardInstance::getId).toList();
    }

    private static PlayerState state(PlayerGameState player) {
        return new PlayerState(player.getPlayerId(), player.getLifePoints(), player.getPoisonCounters(),
                Map.copyOf(player.getCommanderDamageByPlayerId()), ids(player.getDeck()), ids(player.getHand()),
                ids(player.getGraveyard()));
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
