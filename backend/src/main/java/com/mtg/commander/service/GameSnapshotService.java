package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.model.GameCardCounter;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameSessionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GameSnapshotService {
    private final GameSessionRepository sessions;
    private final PlayerService players;
    private final GameStateService gameStates;
    private final EntityManager entityManager;
    private final FreshGameInitializer freshGameInitializer;
    private final GameActionCopyService actionCopies;

    public GameSnapshotService(GameSessionRepository sessions, PlayerService players,
            GameStateService gameStates, EntityManager entityManager, FreshGameInitializer freshGameInitializer,
            GameActionCopyService actionCopies) {
        this.sessions = sessions;
        this.players = players;
        this.gameStates = gameStates;
        this.entityManager = entityManager;
        this.freshGameInitializer = freshGameInitializer;
        this.actionCopies = actionCopies;
    }

    @Transactional
    public GameStateDto createSnapshot(String requestedSource, String requestedTarget) {
        String sourceSlot = GameStateService.validateSlot(requestedSource);
        String targetSlot = GameStateService.validateSlot(requestedTarget);
        if (sessions.findBySlotKey(targetSlot).isPresent()
                || PlayerService.DEFAULT_SLOT.equals(targetSlot)
                || PlayerService.LAST_SAVED_SLOT.equals(targetSlot)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Save slot already exists: " + targetSlot);
        }

        GameSession source = players.ensureSlot(sourceSlot);
        if (source.isDefaultTemplate()) {
            players.prepareDefaultTemplate(source);
        }
        entityManager.lock(source, LockModeType.PESSIMISTIC_WRITE);
        actionCopies.validatePendingDecisionCopies(source);
        GameSession target = new GameSession();
        target.setSlotKey(targetSlot);
        target.setTurnNumber(source.getTurnNumber());
        target.setCurrentPhase(source.getCurrentPhase());
        target.setMulliganClosed(source.isMulliganClosed() || source.getTurnNumber() >= 2);
        target.setGameMode(source.getGameMode());
        target.setPlayerCount(source.getPlayerCount());
        target.setStartingLife(source.getStartingLife());
        target.setManaRule(source.getManaRule());
        target.setPeaceTimeTurns(source.getPeaceTimeTurns());

        Map<Long, PlayerGameState> states = new HashMap<>();
        for (PlayerGameState oldState : source.getPlayers()) {
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(target);
            state.setPlayer(oldState.getPlayer());
            state.setPlayerId(oldState.getPlayerId());
            state.setDisplayName(oldState.getDisplayName());
            state.setHumanPlayer(oldState.isHumanPlayer());
            state.setLifePoints(oldState.getLifePoints());
            state.setPoisonCounters(oldState.getPoisonCounters());
            state.setFloatingMana(oldState.getFloatingMana());
            state.setFloatingManaExpires(oldState.isFloatingManaExpires());
            state.setMulliganCount(oldState.getMulliganCount());
            state.setMulliganKept(oldState.isMulliganKept());
            state.setPreparedDeck(oldState.getPreparedDeck());
            state.getCommanderDamageByPlayerId().putAll(oldState.getCommanderDamageByPlayerId());
            target.getPlayers().add(state);
            states.put(oldState.getId(), state);
        }

        Map<Long, GameCardInstance> copies = new HashMap<>();
        Map<Long, GameCardInstance> originals = new HashMap<>();
        for (PlayerGameState oldState : source.getPlayers()) {
            PlayerGameState state = states.get(oldState.getId());
            copyZone(oldState.getDeck(), state.getDeck(), states, copies, originals);
            copyZone(oldState.getHand(), state.getHand(), states, copies, originals);
            copyZone(oldState.getGraveyard(), state.getGraveyard(), states, copies, originals);
            copyZone(oldState.getBattlefield(), state.getBattlefield(), states, copies, originals);
            copyZone(oldState.getExiled(), state.getExiled(), states, copies, originals);
            copyZone(oldState.getLands(), state.getLands(), states, copies, originals);
            copyZone(oldState.getCommandZone(), state.getCommandZone(), states, copies, originals);
            if (source.isDefaultTemplate()) {
                freshGameInitializer.initializeAFreshGameStart(state.getDeck(), state.getHand());
            }
        }

        try {
            sessions.saveAndFlush(target);
        } catch (DataIntegrityViolationException error) {
            for (Throwable cause = error; cause != null; cause = cause.getCause()) {
                if (cause instanceof ConstraintViolationException violation
                        && ("uq_game_session_slot".equals(violation.getConstraintName())
                        || "game_sessions_slot_key_key".equals(violation.getConstraintName()))) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Save slot already exists: " + targetSlot, error);
                }
            }
            throw error;
        }
        for (PlayerGameState oldState : source.getPlayers()) {
            if (oldState.getCommander() != null) {
                GameCardInstance commander = copies.get(oldState.getCommander().getId());
                if (commander == null) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Commander is not in a saved zone.");
                }
                states.get(oldState.getId()).setCommander(commander);
            }
        }
        if (source.getCurrentPlayer() != null) {
            target.setCurrentPlayer(states.get(source.getCurrentPlayer().getId()));
        }
        for (Map.Entry<Long, GameCardInstance> entry : originals.entrySet()) {
            GameCardInstance copy = copies.get(entry.getKey());
            for (GameCardInstance attachment : entry.getValue().getAttachedCards()) {
                GameCardInstance attachedCopy = copies.get(attachment.getId());
                if (attachedCopy == null) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Attached card is not in a saved zone.");
                }
                copy.getAttachedCards().add(attachedCopy);
            }
        }
        Map<Long, Long> cardIds = new HashMap<>();
        copies.forEach((Long id, GameCardInstance card) -> cardIds.put(id, card.getId()));
        actionCopies.copy(source, target, cardIds);
        entityManager.flush();
        return gameStates.load(targetSlot);
    }

    private static void copyZone(List<GameCardInstance> source, List<GameCardInstance> target,
            Map<Long, PlayerGameState> states, Map<Long, GameCardInstance> copies,
            Map<Long, GameCardInstance> originals) {
        for (GameCardInstance card : source) {
            target.add(copies.computeIfAbsent(card.getId(), id -> {
                PlayerGameState owner = states.get(card.getOwner().getId());
                if (owner == null) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Card owner is not in the game.");
                }
                originals.put(id, card);
                return copyCard(card, owner);
            }));
        }
    }

    private static GameCardInstance copyCard(GameCardInstance source, PlayerGameState owner) {
        GameCardInstance copy = new GameCardInstance();
        copy.setOwner(owner);
        copy.setCatalogCard(source.getCatalogCard());
        copy.setName(source.getName());
        copy.setText(source.getText());
        copy.setManaCostString(source.getManaCostString());
        copy.setTypeLine(source.getTypeLine());
        copy.setPower(source.getPower());
        copy.setToughness(source.getToughness());
        copy.setColours(source.getColours());
        copy.setTapped(source.isTapped());
        copy.setSummoningSick(source.isSummoningSick());
        copy.setToken(source.isToken());
        copy.setLegendary(source.isLegendary());
        copy.setTemporaryToken(source.isTemporaryToken());
        copy.setCommander(source.isCommander());
        copy.setInExile(source.isInExile());
        copy.setInGraveyard(source.isInGraveyard());
        copy.setCanBePlayedFromExile(source.isCanBePlayedFromExile());
        copy.setCanBePlayedFromGraveyard(source.isCanBePlayedFromGraveyard());
        copy.setInExilePlayable(source.isInExilePlayable());
        copy.setFaceDown(source.isFaceDown());
        copy.setForetold(source.isForetold());
        copy.setCommanderManaTax(source.getCommanderManaTax());
        copy.setPlaneswalkerLoyalty(source.getPlaneswalkerLoyalty());
        copy.setPowerIncreaseFromText(source.getPowerIncreaseFromText());
        copy.setToughnessIncreaseFromText(source.getToughnessIncreaseFromText());
        if (source.getCatalogCard() != null && source.getCatalogCard().isDoubleFaced()) {
            copy.applyFace(!Boolean.FALSE.equals(source.getFrontFace()));
        }
        for (GameCardCounter counter : source.getCounters()) {
            copy.getCounters().add(new GameCardCounter(copy, counter.getType(), counter.getName(), counter.getAmount()));
        }
        return copy;
    }
}
