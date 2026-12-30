package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.GameSessionDto;
import com.mtg.commander.dto.GameRulesDto;
import com.mtg.commander.dto.GameStateDto.CardInstanceDto;
import com.mtg.commander.dto.GameStateDto.CardTypeDto;
import com.mtg.commander.dto.GameStateDto.CounterDto;
import com.mtg.commander.dto.GameStateDto.PlayerStateDto;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.CardType;
import com.mtg.commander.model.Colour;
import com.mtg.commander.model.GameCardCounter;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.GameCardInstanceRepository;
import com.mtg.commander.repository.GameSessionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GameStateService {
    private final GameSessionRepository gameSessionRepository;
    private final GameCardInstanceRepository gameCardInstanceRepository;
    private final CardRepository cardRepository;
    private final PlayerService playerService;
    private final EntityManager entityManager;
    private final FreshGameInitializer freshGameInitializer;
    private final ActiveGameService activeGameService;
    private final AiVisibilityService aiVisibilityService;
    private final AiMemoryService aiMemoryService;
    private final GameActionCopyService actionCopies;
    private final DiscardDecisionService discards;
    private final CommanderReturnService commanders;

    public GameStateService(
            GameSessionRepository gameSessionRepository,
            GameCardInstanceRepository gameCardInstanceRepository,
            CardRepository cardRepository,
            PlayerService playerService,
            EntityManager entityManager,
            FreshGameInitializer freshGameInitializer,
            ActiveGameService activeGameService,
            AiVisibilityService aiVisibilityService,
            AiMemoryService aiMemoryService,
            GameActionCopyService actionCopies, DiscardDecisionService discards, CommanderReturnService commanders) {
        this.gameSessionRepository = gameSessionRepository;
        this.gameCardInstanceRepository = gameCardInstanceRepository;
        this.cardRepository = cardRepository;
        this.playerService = playerService;
        this.entityManager = entityManager;
        this.freshGameInitializer = freshGameInitializer;
        this.activeGameService = activeGameService;
        this.aiVisibilityService = aiVisibilityService;
        this.aiMemoryService = aiMemoryService;
        this.actionCopies = actionCopies;
        this.discards = discards;
        this.commanders = commanders;
    }

    @Transactional
    public GameStateDto load(String requestedSlot) {
        String slot = validateSlot(requestedSlot);
        GameSession session = playerService.ensureSlot(slot);
        if (session.isDefaultTemplate()) {
            activeGameService.clearActiveGame();
            playerService.prepareDefaultTemplate(session);
            GameStateDto template = toDto(session);
            List<PlayerStateDto> players = new ArrayList<>();
            for (PlayerStateDto player : template.players()) {
                List<CardInstanceDto> deck = new ArrayList<>(player.deck());
                List<CardInstanceDto> hand = new ArrayList<>(player.hand());
                if (!deck.isEmpty() || !hand.isEmpty()) {
                    freshGameInitializer.initializeAFreshGameStart(deck, hand);
                }
                players.add(new PlayerStateDto(player.playerId(), player.name(), player.lifePoints(),
                        player.poisonCounters(), player.humanPlayer(), player.commanderDamageByPlayerId(),
                        player.commander(), deck, hand, player.graveyard(), player.battlefield(),
                        player.exiled(), player.lands(), player.commandZone()));
            }
            return new GameStateDto(template.slotKey(), template.turnNumber(), template.currentPhase(),
                    template.currentPlayerId(), template.version(), players);
        }
        activeGameService.activate(session);
        discards.ensureCleanup(session);
        commanders.deliverPending(session);
        CardFaceRules.syncAll(session);
        return toDto(session);
    }

    @Transactional
    public GameStateDto loadForSave(String requestedSlot) {
        String slot = validateSlot(requestedSlot);
        GameSession session = gameSessionRepository.findBySlotKey(slot)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game session not found."));
        if (session.isDefaultTemplate()) {
            if (gameSessionRepository.findByActiveGameTrue().isPresent()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "The active game changed since it was loaded. Reload it before saving.");
            }
            return load(slot);
        }
        if (!session.isActiveGame()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The active game changed since it was loaded. Reload it before saving.");
        }
        return toDto(session);
    }

    @Transactional(readOnly = true)
    public List<GameSessionDto> listSlots() {
        return gameSessionRepository.findAllByOrderByIdAsc().stream()
                .map(session -> new GameSessionDto(session.getId(), session.getSlotKey(),
                        session.getSessionTitle(), session.isDefaultTemplate(), session.isActiveGame())).toList();
    }

    @Transactional
    public void deleteSlot(String requestedSlot) {
        String slot = validateSlot(requestedSlot);
        
        // Prevent deletion of default template and last_saved slots
        if (PlayerService.DEFAULT_SLOT.equals(slot) || PlayerService.LAST_SAVED_SLOT.equals(slot)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                    "The default template and latest save cannot be deleted.");
        }
        
        GameSession session = gameSessionRepository.findBySlotKey(slot)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Save slot not found: " + slot));
        
        // Prevent deletion of default template (additional check)
        if (session.isDefaultTemplate()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                    "The default starting template cannot be deleted.");
        }
        
        // If this is the active game, clear the active game status
        if (session.isActiveGame()) {
            activeGameService.clearActiveGame();
        }
        
        // Delete all card instances associated with this session
        Set<Long> instanceIds = collectInstances(session.getPlayers()).keySet();
        if (!instanceIds.isEmpty()) {
            gameCardInstanceRepository.deleteAllById(instanceIds);
        }
        
        // Delete the session
        gameSessionRepository.delete(session);
    }

    @Transactional
    public GameStateDto save(String requestedSlot, GameStateDto state) {
        return saveState(requestedSlot, state, true, new IdentityHashMap<>());
    }

    @Transactional(readOnly = true)
    public GameStateDto activeState(String interactionKey) {
        GameSession game = activeGameService.getActiveGame();
        activeGameService.validateInteractionKey(game, interactionKey);
        return toDto(game);
    }

    private GameStateDto saveState(String requestedSlot, GameStateDto state, boolean enforceCleanup,
            IdentityHashMap<CardInstanceDto, GameCardInstance> dtoInstances) {
        String slot = validateSlot(requestedSlot);
        if (state == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game state is required.");
        }

        GameSession session = playerService.ensureSlot(slot);
        if (session.isDefaultTemplate()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The default starting template cannot be overwritten.");
        }
        entityManager.refresh(session, LockModeType.PESSIMISTIC_WRITE);
        if (enforceCleanup) {
            activeGameService.validateInteractionKey(session, state.interactionKey());
            discards.requireCleanupResolved(session, state.currentPhase(), state.turnNumber(), state.currentPlayerId());
        }
        if (state.version() != session.getVersion()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This save slot changed since it was loaded. Reload it before saving.");
        }
        if (session.isActiveGame() && session.getTurnNumber() < 2 && state.turnNumber() >= 2
                && session.getPlayers().stream().anyMatch(player ->
                    (player.getMulliganCount() > 2 && !player.isMulliganKept())
                            || "PENDING".equals(player.getMulliganStatus())
                            || "APPROVED".equals(player.getMulliganStatus())
                            || "BOTTOM_PENDING".equals(player.getMulliganStatus()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A player must finish selecting mulligan bottom cards before turn 2.");
        }
        GameStateDto previousState = toDto(session);
        Map<Long, String> commanderZones = commanders.locations(session);
        entityManager.lock(session, LockModeType.PESSIMISTIC_FORCE_INCREMENT);

        GameRulesDto rules;
        try {
            rules = GameRulesDto.normalized(state.rules());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
        applyRules(session, rules);

        List<PlayerStateDto> playerStates = state.players();
        if (playerStates == null || playerStates.size() != rules.playerCount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A " + rules.gameMode() + " game must contain exactly "
                            + rules.playerCount() + " active players.");
        }
        Map<Integer, PlayerStateDto> statesBySeat = new HashMap<>();
        for (PlayerStateDto playerState : playerStates) {
            if (playerState.playerId() < 1 || playerState.playerId() > rules.playerCount()
                    || statesBySeat.put(playerState.playerId(), playerState) != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Player seats must be unique values from 1 through 4.");
            }
        }

        Map<Integer, PlayerGameState> playersBySeat = new HashMap<>();
        for (PlayerGameState player : session.getPlayers()) {
            playersBySeat.put(player.getPlayerId(), player);
        }
        if (playersBySeat.size() != 4) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The save slot does not contain the expected four players.");
        }
        actionCopies.validatePendingScryLibraries(session, statesBySeat, rules);
        validatePeaceTime(rules, state, playerStates, playersBySeat);

        Map<Long, GameCardInstance> existingInstances = collectInstances(session.getPlayers());
        Set<Long> originalIds = new HashSet<>(existingInstances.keySet());
        Set<Long> usedExistingIds = new HashSet<>();

        int previousTurn = session.getTurnNumber();
        session.setTurnNumber(Math.max(1, state.turnNumber()));
        if (session.getTurnNumber() > previousTurn && session.getId() != null) {
            aiMemoryService.markOutdated(session.getId(), session.getTurnNumber());
        }
        if (state.turnNumber() >= 2) {
            session.setMulliganClosed(true);
        }
        session.setCurrentPhase(state.currentPhase() == null || state.currentPhase().isBlank()
                ? "UPKEEP"
                : state.currentPhase());
        session.setCurrentPlayer(null);
        Set<GameCardInstance> wasOnBattlefield = CardFaceRules.onBattlefield(session);

        for (int seat = 1; seat <= 4; seat++) {
            PlayerGameState player = playersBySeat.get(seat);
            PlayerStateDto playerState = statesBySeat.get(seat);
            if (playerState == null) {
                player.setCommander(null);
                player.getCommanderDamageByPlayerId().clear();
                player.getDeck().clear();
                player.getHand().clear();
                player.getGraveyard().clear();
                player.getBattlefield().clear();
                player.getExiled().clear();
                player.getLands().clear();
                player.getCommandZone().clear();
                continue;
            }
            if (playerState.name() == null || playerState.name().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Player names must not be blank.");
            }
            player.setDisplayName(playerState.name().trim());
            player.setLifePoints(playerState.lifePoints());
            player.setPoisonCounters(playerState.poisonCounters());
            player.setHumanPlayer(playerState.humanPlayer());
            player.getCommanderDamageByPlayerId().clear();
            if (playerState.commanderDamageByPlayerId() != null) {
                player.getCommanderDamageByPlayerId().putAll(playerState.commanderDamageByPlayerId());
            }
            player.setCommander(null);
            player.getDeck().clear();
            player.getHand().clear();
            player.getGraveyard().clear();
            player.getBattlefield().clear();
            player.getExiled().clear();
            player.getLands().clear();
            player.getCommandZone().clear();
        }
        for (GameCardInstance instance : existingInstances.values()) {
            instance.getAttachedCards().clear();
        }
        entityManager.flush();

        for (int seat = 1; seat <= 4; seat++) {
            PlayerGameState player = playersBySeat.get(seat);
            PlayerStateDto playerState = statesBySeat.get(seat);
            if (playerState == null) {
                continue;
            }
            List<CardInstanceDto> deckForGame = rules.manaRule().equals("HEARTSTONE")
                    ? (playerState.deck() == null ? List.of()
                            : playerState.deck().stream().filter(card -> !isLandCard(card)).toList())
                    : playerState.deck();
            addZone(player.getDeck(), player, deckForGame, existingInstances,
                    usedExistingIds, dtoInstances);
            List<CardInstanceDto> handForGame = rules.manaRule().equals("HEARTSTONE")
                    ? (playerState.hand() == null ? List.of()
                            : playerState.hand().stream().filter(card -> !isLandCard(card)).toList())
                    : playerState.hand();
            addZone(player.getHand(), player, handForGame, existingInstances,
                    usedExistingIds, dtoInstances);
            addZone(player.getGraveyard(), player, playerState.graveyard(), existingInstances,
                    usedExistingIds, dtoInstances);
            addZone(player.getBattlefield(), player, playerState.battlefield(), existingInstances,
                    usedExistingIds, dtoInstances);
            addZone(player.getExiled(), player, playerState.exiled(), existingInstances,
                    usedExistingIds, dtoInstances);
            addZone(player.getLands(), player, playerState.lands(), existingInstances,
                    usedExistingIds, dtoInstances);
            addZone(player.getCommandZone(), player, playerState.commandZone(), existingInstances,
                    usedExistingIds, dtoInstances);

            CardInstanceDto commanderDto = playerState.commander();
            if (commanderDto != null) {
                GameCardInstance commander = resolveInstance(commanderDto, player,
                        existingInstances, usedExistingIds, dtoInstances, false);
                commander.setCommander(true);
                player.setCommander(commander);
            }
            if (state.currentPlayerId() != null && seat == state.currentPlayerId()) {
                session.setCurrentPlayer(player);
            }
        }

        restoreCommanderZones(session);
        if (session.getCurrentPlayer() == null) {
            session.setCurrentPlayer(playersBySeat.get(1));
        }

        // Keep new card identities intact for remapping; the session is already managed.
        entityManager.flush();

        Map<Long, GameCardInstance> currentInstances = collectInstances(session.getPlayers());
        for (Map.Entry<CardInstanceDto, GameCardInstance> entry : dtoInstances.entrySet()) {
            CardInstanceDto cardDto = entry.getKey();
            GameCardInstance card = entry.getValue();
            if (card.getId() != null) {
                currentInstances.put(card.getId(), card);
            }
            card.getAttachedCards().clear();
            if (cardDto.attached() == null) {
                continue;
            }
            for (CardInstanceDto attachedDto : cardDto.attached()) {
                GameCardInstance attached = resolveAttachment(attachedDto, playerFor(attachedDto, dtoInstances),
                        currentInstances, dtoInstances);
                if (attached == card) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "A card cannot be attached to itself.");
                }
                card.getAttachedCards().add(attached);
            }
        }

        Set<GameCardInstance> battlefieldInstances = new HashSet<>();
        for (PlayerGameState player : session.getPlayers()) {
            battlefieldInstances.addAll(player.getBattlefield());
        }
        Map<GameCardInstance, Integer> attachmentOwners = new HashMap<>();
        for (GameCardInstance card : battlefieldInstances) {
            card.getAttachedCards().removeIf(attached -> !battlefieldInstances.contains(attached));
            for (GameCardInstance attached : card.getAttachedCards()) {
                attachmentOwners.merge(attached, 1, Integer::sum);
            }
        }
        if (attachmentOwners.values().stream().anyMatch(count -> count > 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "An Equipment or Aura cannot be attached to more than one creature.");
        }

        for (PlayerGameState player : session.getPlayers()) {
            List<GameCardInstance> leavingBattlefield = new ArrayList<>(player.getGraveyard());
            leavingBattlefield.addAll(player.getExiled());
            for (GameCardInstance creature : leavingBattlefield) {
                for (GameCardInstance attached : new HashSet<>(creature.getAttachedCards())) {
                    if (attached.getTypeLine() != null
                            && attached.getTypeLine().toLowerCase(Locale.ROOT).contains("aura")
                            && !player.getGraveyard().contains(attached)) {
                        player.getBattlefield().remove(attached);
                        player.getExiled().remove(attached);
                        player.getLands().remove(attached);
                        attached.setInExile(false);
                        attached.setInGraveyard(true);
                        player.getGraveyard().add(attached);
                    }
                }
                creature.getAttachedCards().clear();
            }
        }

        CardFaceRules.resetCardsThatLeft(session, wasOnBattlefield);
        entityManager.flush();
        Set<Long> retainedIds = collectInstances(session.getPlayers()).keySet();
        Set<Long> removedIds = new HashSet<>(originalIds);
        removedIds.removeAll(retainedIds);
        if (!removedIds.isEmpty()) {
            gameCardInstanceRepository.deleteAllById(removedIds);
        }
        entityManager.flush();
        finishSave(session, commanderZones, enforceCleanup);
        FloatingManaService.expireAfterTurn(session, previousTurn);
        GameStateDto savedState = toDto(session);
        actionCopies.rebaseHumanInteractions(session, previousState, savedState);
        return savedState;
    }

    private void finishSave(GameSession session, Map<Long, String> commanderZones, boolean enforceCleanup) {
        aiVisibilityService.expireSourcesLeavingPlay(session);
        if (enforceCleanup) {
            commanders.observeSavedMoves(session, commanderZones, "Saved zone movement");
            discards.ensureCleanup(session);
        }
        entityManager.flush();
    }

    private static void restoreCommanderZones(GameSession session) {
        for (PlayerGameState player : session.getPlayers()) {
            GameCardInstance commander = player.getCommander();
            if (commander != null && session.getPlayers().stream()
                    .flatMap((PlayerGameState owner) -> List.of(owner.getDeck(), owner.getHand(), owner.getBattlefield(),
                            owner.getGraveyard(), owner.getExiled(), owner.getLands(), owner.getCommandZone()).stream())
                    .noneMatch((List<GameCardInstance> zone) -> containsInstance(zone, commander))) {
                player.getCommandZone().add(commander);
            }
        }
    }

    /**
     * Evaluates each card independently. The caller must determine whether a land drop is still legal.
     * When requested, each spell may use one different untapped land from the hand.
     */
    @Transactional(readOnly = true)
    public List<GameCardInstance> getPlayableCardsOnHand(long sessionId, int playerId,
                                                         boolean withLandDropPossibleCheck, boolean wantsToPayLife) {
        GameSession game = gameSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game session not found"));
        PlayerGameState player = game.getPlayerById(playerId);
        if (player == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found in game session");
        }
        return PlayableCardEstimateService.getPlayableCardsOnHand(
                player, withLandDropPossibleCheck, wantsToPayLife);
    }

    private void validatePeaceTime(GameRulesDto rules, GameStateDto state, List<PlayerStateDto> playerStates,
            Map<Integer, PlayerGameState> playersBySeat) {
        if (rules.peaceTimeTurns() > 0 && state.turnNumber() <= rules.peaceTimeTurns()) {
            for (PlayerStateDto submitted : playerStates) {
                PlayerGameState existing = playersBySeat.get(submitted.playerId());
                if (existing != null && submitted.lifePoints() < existing.getLifePoints()) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Life loss is blocked by peace time.");
                }
                if (existing != null) {
                    Set<Long> submittedBattlefieldIds = submitted.battlefield() == null
                            ? Set.of()
                            : submitted.battlefield().stream()
                                    .map(CardInstanceDto::gameInstanceId)
                                    .filter(Objects::nonNull)
                                    .collect(Collectors.toSet());
                    for (GameCardInstance battlefieldCard : existing.getBattlefield()) {
                        if (battlefieldCard.getId() != null
                                && !submittedBattlefieldIds.contains(battlefieldCard.getId())) {
                            throw new ResponseStatusException(HttpStatus.CONFLICT,
                                    "Removal and destructive effects are blocked by peace time.");
                        }
                    }
                }
            }
        }
    }

    /**
     * Overwrites the "Latest" session with the given state, regardless of which slot the state was loaded from.
     * Cards that do not belong to the Latest session yet are stored as new instances; instances of the
     * Latest session that are still present are updated in place and the rest are removed.
     */
    @Transactional
    public GameStateDto saveLatest(GameStateDto state) {
        GameSession latest = playerService.ensureSlot(PlayerService.LAST_SAVED_SLOT);
        GameSession source = mulliganSource(state);
        if (source == null || !Objects.equals(source.getId(), latest.getId())) {
            actionCopies.validatePendingDecisionCopies(source);
            actionCopies.validatePendingDecisionCopies(latest);
        }
        actionCopies.validateSource(source, state);
        actionCopies.clearTarget(source, latest);
        latest.setSessionTitle(PlayerService.LATEST_TITLE);
        Map<Long, Long> cardIds = overwriteSlot(latest, state);
        copyMulliganProgress(source, latest);
        actionCopies.copy(source, latest, cardIds);
        commanders.observeCopiedMoves(source, latest, cardIds);
        discards.ensureCleanup(latest);
        if (source == null || !source.getId().equals(latest.getId())) {
            activeGameService.interactionsReplaced(latest);
        }
        return toDto(latest);
    }

    /** Stores the given state as a new save slot with the given title. */
    @Transactional
    public GameStateDto createSave(String title, GameStateDto state) {
        if (title == null || title.isBlank() || title.trim().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The save name must contain 1 to 255 characters.");
        }
        GameSession source = mulliganSource(state);
        actionCopies.validatePendingDecisionCopies(source);
        actionCopies.validateSource(source, state);
        GameSession target = playerService.createSaveSlot(title.trim());
        GameRulesDto rules;
        try {
            rules = GameRulesDto.normalized(state.rules());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
        // A game in progress keeps its life totals; a fresh game starts at the starting life.
        List<PlayerStateDto> configuredPlayers = state.players() == null ? null : state.players().stream()
                .map(player -> new PlayerStateDto(player.playerId(), player.name(),
                        source == null ? rules.startingLife() : player.lifePoints(),
                        player.poisonCounters(), player.humanPlayer(), player.commanderDamageByPlayerId(),
                        player.commander(), player.deck(), player.hand(), player.graveyard(), player.battlefield(),
                        player.exiled(), player.lands(), player.commandZone()))
                .toList();
        GameStateDto configured = new GameStateDto(state.slotKey(), state.turnNumber(), state.currentPhase(),
                state.currentPlayerId(), state.version(), configuredPlayers, rules);
        Map<Long, Long> cardIds = overwriteSlot(target, configured);
        copyMulliganProgress(source, target);
        actionCopies.copy(source, target, cardIds);
        activeGameService.activate(target);
        commanders.observeCopiedMoves(source, target, cardIds);
        discards.ensureCleanup(target);
        return toDto(target);
    }

    private GameSession mulliganSource(GameStateDto state) {
        if (state == null || state.slotKey() == null) {
            return null;
        }
        GameSession source = gameSessionRepository.findBySlotKey(state.slotKey()).orElse(null);
        if (source == null || source.isDefaultTemplate()) {
            return null;
        }
        if (!source.isActiveGame()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The active game changed since it was loaded. Reload it before saving.");
        }
        entityManager.refresh(source, LockModeType.PESSIMISTIC_WRITE);
        activeGameService.validateInteractionKey(source, state.interactionKey());
        discards.requireCleanupResolved(source, state.currentPhase(), state.turnNumber(), state.currentPlayerId());
        if (source.getVersion() != state.version()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The active game changed since it was loaded. Reload it before saving.");
        }
        return source;
    }

    private void copyMulliganProgress(GameSession source, GameSession target) {
        if (source == target) {
            return;
        }
        target.setMulliganClosed(target.getTurnNumber() >= 2
                || (source != null && (source.isMulliganClosed() || source.getTurnNumber() >= 2)));
        for (PlayerGameState player : target.getPlayers()) {
            PlayerGameState previous = source == null ? null : source.getPlayers().stream()
                    .filter(candidate -> candidate.getPlayerId() == player.getPlayerId()).findFirst().orElse(null);
            player.setMulliganCount(previous == null ? 0 : previous.getMulliganCount());
            player.setMulliganKept(previous != null && previous.isMulliganKept());
            player.setMulliganStatus("NONE");
            player.setFloatingMana(previous == null ? Map.of() : previous.getFloatingMana());
            player.setFloatingManaExpires(previous == null || previous.isFloatingManaExpires());
        }
        if (source != null) {
            FloatingManaService.expireAfterTurn(target, source.getTurnNumber());
        }
    }

    Map<Long, Long> overwriteSlot(GameSession target, GameStateDto state) {
        if (state == null || state.players() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game state is required.");
        }
        gameSessionRepository.saveAndFlush(target);

        Set<Long> targetIds = collectInstances(target.getPlayers()).keySet();
        Map<Long, CardInstanceDto> converted = new HashMap<>();
        List<PlayerStateDto> players = new ArrayList<>();
        for (PlayerStateDto player : state.players()) {
            players.add(new PlayerStateDto(player.playerId(), player.name(), player.lifePoints(),
                    player.poisonCounters(), player.humanPlayer(), player.commanderDamageByPlayerId(),
                    GameStateCardCopy.adopt(player.commander(), targetIds, converted),
                    GameStateCardCopy.adopt(player.deck(), targetIds, converted),
                    GameStateCardCopy.adopt(player.hand(), targetIds, converted),
                    GameStateCardCopy.adopt(player.graveyard(), targetIds, converted),
                    GameStateCardCopy.adopt(player.battlefield(), targetIds, converted),
                    GameStateCardCopy.adopt(player.exiled(), targetIds, converted),
                    GameStateCardCopy.adopt(player.lands(), targetIds, converted),
                    GameStateCardCopy.adopt(player.commandZone(), targetIds, converted)));
        }
        IdentityHashMap<CardInstanceDto, GameCardInstance> instances = new IdentityHashMap<>();
        saveState(target.getSlotKey(), new GameStateDto(target.getSlotKey(),
                state.turnNumber(), state.currentPhase(), state.currentPlayerId(), target.getVersion(), players,
                state.rules()), false, instances);
        return GameStateCardCopy.copiedIds(converted, instances);
    }

    private void addZone(
            List<GameCardInstance> zone,
            PlayerGameState player,
            List<CardInstanceDto> cards,
            Map<Long, GameCardInstance> existingInstances,
            Set<Long> usedExistingIds,
            IdentityHashMap<CardInstanceDto, GameCardInstance> dtoInstances) {
        if (cards == null) {
            return;
        }
        for (CardInstanceDto cardDto : cards) {
            GameCardInstance instance = resolveInstance(cardDto, player, existingInstances, usedExistingIds,
                    dtoInstances, true);
            if (zone != player.getExiled() && instance.isForetold()) {
                instance.setForetold(false);
                instance.setFaceDown(false);
            }
            zone.add(instance);
        }
    }

    private GameCardInstance resolveInstance(
            CardInstanceDto cardDto,
            PlayerGameState owner,
            Map<Long, GameCardInstance> existingInstances,
            Set<Long> usedExistingIds,
            IdentityHashMap<CardInstanceDto, GameCardInstance> dtoInstances,
            boolean rejectDuplicate) {
        GameCardInstance instance;
        if (cardDto.gameInstanceId() != null) {
            instance = existingInstances.get(cardDto.gameInstanceId());
            if (instance == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "The submitted game card does not belong to this save slot.");
            }
            if (rejectDuplicate && !usedExistingIds.add(instance.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "A game card cannot occupy more than one zone.");
            }
        } else {
            GameCardInstance known = dtoInstances.get(cardDto);
            if (known != null) {
                if (rejectDuplicate) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "A game card cannot occupy more than one zone.");
                }
                return known;
            }
            instance = new GameCardInstance();
            instance.setOwner(owner);
        }
        GameStateCardCopy.InstanceState instanceState = GameStateCardCopy.capture(instance);
        instance.setOwner(owner);
        applyCardState(cardDto, instance);
        GameStateCardCopy.restore(instance, instanceState);
        dtoInstances.put(cardDto, instance);
        return instance;
    }

    private void applyCardState(CardInstanceDto dto, GameCardInstance instance) {
        Card catalogCard = instance.getCatalogCard();
        if (dto.id() != null) {
            catalogCard = cardRepository.findById(dto.id()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Catalog card " + dto.id() + " does not exist."));
        } else if (dto.scryfallId() != null && !dto.scryfallId().isBlank()) {
            catalogCard = cardRepository.findBySfyllId(dto.scryfallId()).orElse(catalogCard);
        } else if (dto.sfyllId() != null && !dto.sfyllId().isBlank()) {
            catalogCard = cardRepository.findBySfyllId(dto.sfyllId()).orElse(catalogCard);
        }
        instance.setCatalogCard(catalogCard);

        String name = nonBlank(dto.name(), catalogCard == null ? null : catalogCard.getName());
        if (name == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game cards must have a name.");
        }
        instance.setName(name);
        instance.setText(dto.text() == null && catalogCard != null ? catalogCard.getText() : dto.text());
        instance.setManaCostString(nonBlank(dto.manaAsString(), dto.manaCost()));
        if (instance.getManaCostString() == null && catalogCard != null) {
            instance.setManaCostString(catalogCard.getManaAsString());
        }
        instance.setTypeLine(nonBlank(dto.typeLine(), typeLineFrom(dto.type(),
                catalogCard == null ? null : catalogCard.getTypeLine())));
        instance.setPower(nonBlank(dto.power(), catalogCard == null ? null : catalogCard.getPower()));
        instance.setToughness(nonBlank(dto.toughness(), catalogCard == null ? null : catalogCard.getToughness()));
        if (dto.colour() != null && !dto.colour().isEmpty()) {
            instance.setColours(dto.colour());
        } else if (catalogCard != null && catalogCard.getColour() != null) {
            instance.setColours(catalogCard.getColour().stream().map(Colour::name).toList());
        } else {
            instance.setColours(null);
        }
        instance.setTapped(dto.tapped());
        instance.setSummoningSick(dto.summoningSick());
        instance.setToken(dto.isToken());
        instance.setLegendary(dto.legendary());
        instance.setTemporaryToken(dto.temporaryToken());
        if (instance.getId() == null) {
            if (dto.commanderManaTax() < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Commander tax cannot be negative.");
            }
            instance.setCommander(dto.isCommander());
            instance.setCommanderManaTax(dto.commanderManaTax());
        }
        instance.setPlaneswalkerLoyalty(dto.planeswalkerLoyalty());
        instance.setPowerIncreaseFromText(dto.powerIncreaseFromText());
        instance.setToughnessIncreaseFromText(dto.toughnessIncreaseFromText());
        instance.setInExile(dto.inExile());
        instance.setInGraveyard(dto.inGraveyard());
        instance.setCanBePlayedFromExile(dto.canBePlayedFromExile());
        instance.setCanBePlayedFromGraveyard(dto.canBePlayedFromGraveyard());
        instance.setInExilePlayable(dto.inExilePlayable());
        instance.setFaceDown(dto.faceDown());
        instance.setForetold(dto.foretold());
        Map<CounterKey, GameCardCounter> existingCounters = new HashMap<>();
        for (GameCardCounter counter : instance.getCounters()) {
            existingCounters.put(new CounterKey(counter.getType(), counter.getName()), counter);
        }
        Set<CounterKey> retainedCounters = new HashSet<>();
        if (dto.counters() != null) {
            for (CounterDto counter : dto.counters()) {
                if (counter.amount() < 0) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Counter amounts cannot be negative.");
                }
                if (counter.amount() > 0) {
                    String type = nonBlank(counter.type(), "OTHER");
                    String counterName = nonBlank(counter.name(), type);
                    CounterKey key = new CounterKey(type, counterName);
                    if (!retainedCounters.add(key)) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "A card cannot have duplicate counter types and names.");
                    }
                    GameCardCounter existing = existingCounters.get(key);
                    if (existing == null) {
                        instance.getCounters().add(new GameCardCounter(instance, type, counterName, counter.amount()));
                    } else {
                        existing.setAmount(counter.amount());
                    }
                }
            }
        }
        instance.getCounters().removeIf(counter ->
                !retainedCounters.contains(new CounterKey(counter.getType(), counter.getName())));
        // The catalog decides what each side says, so a flip only needs the client to send frontFace.
        instance.syncFace(dto.frontFace());
    }

    private record CounterKey(String type, String name) {
    }

    private GameCardInstance resolveAttachment(
            CardInstanceDto dto,
            PlayerGameState owner,
            Map<Long, GameCardInstance> currentInstances,
            IdentityHashMap<CardInstanceDto, GameCardInstance> dtoInstances) {
        GameCardInstance instance = dto.gameInstanceId() == null
                ? dtoInstances.get(dto)
                : currentInstances.get(dto.gameInstanceId());
        if (instance == null && dto.gameInstanceId() == null) {
            List<GameCardInstance> matches = currentInstances.values().stream()
                    .filter(candidate -> candidate.getOwner().getId().equals(owner.getId()))
                    .filter(candidate -> candidate.getName().equals(dto.name()))
                    .toList();
            if (matches.size() == 1) {
                instance = matches.get(0);
            }
        }
        if (instance == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Attached cards must refer to a card instance in a saved zone.");
        }
        return instance;
    }

    private PlayerGameState playerFor(
            CardInstanceDto dto,
            IdentityHashMap<CardInstanceDto, GameCardInstance> dtoInstances) {
        GameCardInstance instance = dtoInstances.get(dto);
        if (instance != null) {
            return instance.getOwner();
        }
        if (dto.gameInstanceId() != null) {
            return gameCardInstanceRepository.findById(dto.gameInstanceId())
                    .map(GameCardInstance::getOwner)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Attached card instance does not exist."));
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Attached card instance could not be resolved.");
    }

    private static boolean containsInstance(List<GameCardInstance> instances, GameCardInstance target) {
        return instances.stream().anyMatch(instance ->
                target.getId() != null && target.getId().equals(instance.getId())
                        || instance == target);
    }

    static Map<Long, GameCardInstance> collectInstances(Collection<PlayerGameState> players) {
        return GameStateCardCopy.collectInstances(players);
    }

    private static GameStateDto toDto(GameSession session) {
        List<PlayerStateDto> players = new ArrayList<>();
        int playerCount = session.getPlayerCount();
        if (playerCount < 1) {
            playerCount = 4;
        }
        for (PlayerGameState player : session.getPlayers()) {
            if (player.getPlayerId() > playerCount) {
                continue;
            }
            players.add(new PlayerStateDto(
                    player.getPlayerId(),
                    player.getDisplayName(),
                    player.getLifePoints(),
                    player.getPoisonCounters(),
                    player.isHumanPlayer(),
                    new HashMap<>(player.getCommanderDamageByPlayerId()),
                    player.getCommander() == null ? null : toCardDto(player.getCommander(), false),
                    toCardList(player.getDeck()),
                    toCardList(player.getHand()),
                    toCardList(player.getGraveyard()),
                    toCardList(player.getBattlefield()),
                    toCardList(player.getExiled()),
                    toCardList(player.getLands()),
                    toCardList(player.getCommandZone()), player.getFloatingMana(), player.isFloatingManaExpires()));
        }
        Integer currentPlayerId = session.getCurrentPlayer() == null
                ? null
                : session.getCurrentPlayer().getPlayerId();
        return new GameStateDto(session.getSlotKey(), session.getTurnNumber(),
                session.getCurrentPhase(), currentPlayerId, session.getVersion(), players,
                rulesFor(session), ActiveSessionEvents.key(session));
    }

    private static List<CardInstanceDto> toCardList(List<GameCardInstance> cards) {
        return cards.stream().map(card -> toCardDto(card, true)).toList();
    }

    static boolean isLandCard(CardInstanceDto card) {
        if (card == null) {
            return false;
        }
        if (card.typeLine() != null && card.typeLine().toLowerCase(Locale.ROOT).contains("land")) {
            return true;
        }
        return card.type() != null && card.type().stream()
                .anyMatch(type -> "Land".equalsIgnoreCase(type.name()));
    }

    private static void applyRules(GameSession session, GameRulesDto rules) {
        session.setGameMode(rules.gameMode());
        session.setPlayerCount(rules.playerCount());
        session.setStartingLife(rules.startingLife());
        session.setManaRule(rules.manaRule());
        session.setPeaceTimeTurns(rules.peaceTimeTurns());
    }

    private static GameRulesDto rulesFor(GameSession session) {
        String mode = session.getGameMode();
        if (mode == null || mode.isBlank()) {
            mode = "COMMANDER";
        }
        int playerCount = session.getPlayerCount();
        if (playerCount < 2) {
            playerCount = mode.equals("BRAWL") ? 2 : 4;
        }
        int startingLife = session.getStartingLife();
        if (startingLife < 1) {
            startingLife = mode.equals("BRAWL") ? 25 : 40;
        }
        String manaRule = session.getManaRule();
        if (manaRule == null || manaRule.isBlank()) {
            manaRule = "MTG";
        }
        return new GameRulesDto(mode, playerCount, startingLife, manaRule,
                Math.max(0, session.getPeaceTimeTurns()));
    }

    private static CardInstanceDto toCardDto(GameCardInstance instance, boolean includeAttachments) {
        Card card = instance.getCatalogCard();
        boolean doubleFaced = card != null && card.isDoubleFaced();
        // Instances saved before the back face was imported have no side yet and show the front.
        boolean front = !Boolean.FALSE.equals(instance.getFrontFace());
        Card.Face face = doubleFaced ? card.face(front) : null;
        String typeLine = doubleFaced ? face.typeLine() : instance.getTypeLine();
        List<CardTypeDto> types = new ArrayList<>();
        // A double-faced catalog card lists the types of both sides, so read the shown side's type line.
        if (card != null && card.getType() != null && !doubleFaced) {
            for (CardType type : card.getType()) {
                types.add(new CardTypeDto(type.getName(), type.getCategory()));
            }
        } else if (typeLine != null) {
            for (String typeName : typeLine.split("[\\s—–-]+")) {
                if (!typeName.isBlank()) {
                    types.add(new CardTypeDto(typeName, null));
                }
            }
        }
        List<String> colours = instance.getColours().isEmpty() && card != null
                ? card.getColour().stream().map(Enum::name).toList()
                : List.copyOf(instance.getColours());
        List<CounterDto> counters = instance.getCounters().stream()
                .map(counter -> new CounterDto(counter.getType(), counter.getAmount(), counter.getName()))
                .toList();
        List<CardInstanceDto> attached = includeAttachments
                ? instance.getAttachedCards().stream().map(cardInstance -> toCardDto(cardInstance, false)).toList()
                : List.of();
        return new CardInstanceDto(
                instance.getId(),
                card == null ? null : card.getId(),
                card == null ? null : card.getSfyllId(),
                card == null ? null : card.getScryfallId(),
                doubleFaced ? face.name() : instance.getName(),
                doubleFaced ? face.text() : instance.getText(),
                doubleFaced ? face.manaCost() : instance.getManaCostString(),
                doubleFaced ? face.manaCost() : instance.getManaCostString(),
                typeLine,
                types,
                colours,
                doubleFaced ? face.power() : instance.getPower(),
                doubleFaced ? face.toughness() : instance.getToughness(),
                instance.isTapped(),
                instance.isSummoningSick(),
                instance.isToken(),
                instance.isLegendary(),
                instance.isTemporaryToken(),
                instance.isCommander(),
                instance.getCommanderManaTax(),
                instance.getPlaneswalkerLoyalty(),
                instance.getPowerIncreaseFromText(),
                instance.getToughnessIncreaseFromText(),
                instance.isInExile(),
                instance.isInGraveyard(),
                instance.isCanBePlayedFromExile(),
                instance.isCanBePlayedFromGraveyard(),
                instance.isInExilePlayable(),
                instance.isFaceDown(),
                instance.isForetold(),
                counters,
                attached,
                card == null ? null : CardArtPaths.safeFilename(doubleFaced ? face.imagePath() : card.getImagePath()),
                doubleFaced ? front : null,
                doubleFaced ? CardFaceViews.of(card) : null);
    }

    private static String typeLineFrom(List<CardTypeDto> types, String fallback) {
        if (types == null || types.isEmpty()) {
            return fallback;
        }
        return String.join(" ", types.stream().map(CardTypeDto::name).toList());
    }

    private static String nonBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    static String validateSlot(String slot) {
        if (slot == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A save slot is required.");
        }
        String normalized = slot.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("[a-z0-9][a-z0-9_-]{0,29}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Save slot must contain 1 to 30 letters, digits, underscores or hyphens.");
        }
        return normalized;
    }
}
