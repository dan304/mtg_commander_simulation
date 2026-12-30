package com.mtg.commander.service;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.ManaPayment;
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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Attacker and blocker declarations. Damage is only estimated for the administrator, never applied.
 */
@Service
public class CombatService extends GameActionService {
    public record CardInfo(long id, String name, int power, int toughness, String imagePath, List<String> keywords,
                           boolean manualReview, String restriction) {
        CardInfo withId(long newId) {
            return new CardInfo(newId, name, power, toughness, imagePath, keywords, manualReview, restriction);
        }
    }
    public record Assignment(long attackerId, List<Long> blockerIds) {}
    public record TargetSelection(Integer seat, List<Long> cardIds) {}
    public record Declaration(String slotKey, Integer seat, Long actionId, List<TargetSelection> targets) {}
    public record Blocks(String slotKey, Integer seat, List<Assignment> assignments) {}
    public record Review(String slotKey, Long version, Boolean approve, String reason) {}
    public record Prompt(String slotKey, Integer seat) {}
    public record Options(List<CardInfo> creatures, List<Integer> opponents) {}
    public record View(long id, String type, int seat, Integer attackerSeat, String state, long version,
                       int attackerCount) {}
    public record AttackerEstimate(long attackerId, int blockers, int powerBlocked, int blockerToughness,
                                   int damageToAttacker) {}
    public record Estimate(int totalAttackPower, int damageToDefender, int attackerLifeGain, int defenderLifeGain,
                           List<AttackerEstimate> attackers, List<String> damage, boolean incomplete) {}
    public record Blocking(View action, List<CardInfo> attackers, List<CardInfo> battlefield,
                           List<Assignment> assignments, Estimate estimate) {}
    public record AdminView(View action, String detail) {}

    private static final int MAX_MESSAGE = 4000;
    private static final List<String> ESTIMATE_BREAKERS =
            List.of("first strike", "double strike", "deathtouch", "infect", "wither");

    private final PublicGameEventService publicEvents;

    public CombatService(ActiveGameService activeGames, GameActionRepository actions, GameMessageService messages,
            EntityManager entityManager, Clock clock, PublicGameEventService publicEvents) {
        super(activeGames, actions, messages, entityManager, clock);
        this.publicEvents = publicEvents;
    }

    @Transactional(readOnly = true)
    public List<View> pending(String slotKey, int seat) {
        GameSession game = activeGame(slotKey);
        requirePlayer(game, seat, "The player is not active.");
        return outstanding(game).filter(action -> action.getPlayerSeat() == seat).map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public Options options(String slotKey, int seat) {
        GameSession game = activeGame(slotKey);
        PlayerGameState player = requirePlayer(game, seat, "The player is not active.");
        List<CardInfo> creatures = player.getBattlefield().stream().filter(ManaPayment::isCreature)
                .map(card -> info(card, CombatRules.attackRestriction(card))).toList();
        return new Options(creatures, game.getPlayers().stream().map(PlayerGameState::getPlayerId)
                .filter(id -> id != seat).sorted().toList());
    }

    /** The administrator asks a player to declare attackers. */
    @Transactional
    public View prompt(Prompt input) {
        if (input == null || input.seat() == null) {
            throw bad("Select a player to declare attackers.");
        }
        GameSession game = lockActiveGame(input.slotKey());
        PlayerGameState player = requirePlayer(game, input.seat(), "The player is not active.");
        if (attackAction(game, input.seat()) != null) {
            throw conflict("This player already has a pending attack declaration.");
        }
        GameMessage prompt = sendActionMessage(game, player.getPlayerId(), "Declare your attackers.");
        return view(createAction(game, player, GameAction.Type.DECLARE_ATTACKERS, GameAction.State.LEASED, 0,
                action -> {
                    action.setGameMessageId(prompt.getId());
                    action.setCombatData(new CombatData(player.getPlayerId(), null, null, null).write());
                }));
    }

    /** A player's declared attackers per attacked player; no targets declines combat. */
    @Transactional
    public View declare(Declaration input) {
        if (input == null || input.seat() == null || input.targets() == null) {
            throw bad("A player and the attack targets are required.");
        }
        GameSession game = lockActiveGame(input.slotKey());
        PlayerGameState player = requirePlayer(game, input.seat(), "The player is not active.");
        GameAction existing = attackAction(game, input.seat());
        if (existing != null && existing.getState() != GameAction.State.LEASED) {
            throw conflict("Your attack declaration already awaits the administrator.");
        }
        if (input.actionId() != null && (existing == null || !existing.getId().equals(input.actionId()))) {
            throw conflict("This attack request is no longer open.");
        }
        if (existing == null && (game.getCurrentPlayer() == null
                || game.getCurrentPlayer().getPlayerId() != player.getPlayerId())) {
            throw conflict("Only the active player can declare attackers.");
        }
        Map<Long, Integer> targets = new LinkedHashMap<>();
        List<GameCardInstance> attackers = new ArrayList<>();
        for (TargetSelection target : input.targets()) {
            if (target == null || target.seat() == null || target.seat() == player.getPlayerId()
                    || game.getPlayerById(target.seat()) == null || target.cardIds() == null) {
                throw bad("Attack targets must be other players in this game.");
            }
            for (Long id : target.cardIds()) {
                GameCardInstance card = requireAttacker(player, id);
                if (targets.put(id, target.seat()) != null) {
                    throw bad("A creature can only attack one player.");
                }
                attackers.add(card);
            }
        }
        if (!input.targets().isEmpty() && attackers.isEmpty()) {
            throw bad("Assign at least one creature, or select no player to decline combat.");
        }
        CombatData data = new CombatData(player.getPlayerId(),
                attackers.stream().map(card -> info(card, null)).toList(), targets, null);
        String text = attackers.isEmpty() ? "Player " + player.getPlayerId() + " declines to attack this combat."
                : "Player " + player.getPlayerId() + " declares attackers: " + describeAttack(data) + ".";
        GameMessage response = messages.send(game.getSlotKey(), GameMessage.Participant.player(player.getPlayerId()),
                GameMessage.Participant.ADMIN, limit(text), existing == null ? null : existing.getGameMessageId());
        GameAction.State state = attackers.isEmpty() ? GameAction.State.RESPONDED : GameAction.State.PROPOSED;
        if (existing == null) {
            return view(createAction(game, player, GameAction.Type.DECLARE_ATTACKERS, state, attackers.size(),
                    action -> {
                        action.setCombatData(data.write());
                        action.setResponseMessageId(response.getId());
                    }));
        }
        existing.setState(state);
        existing.setAmount(attackers.size());
        existing.setCombatData(data.write());
        existing.setResponseMessageId(response.getId());
        return view(actions.saveAndFlush(existing));
    }

    @Transactional(readOnly = true)
    public Blocking blocking(String slotKey, int seat, long actionId) {
        GameSession game = activeGame(slotKey);
        GameAction action = find(game, actionId);
        requireBlockOwner(action, seat);
        return blockingView(game, action);
    }

    /** Stores a partial assignment so it survives refreshes, session switches and saves. */
    @Transactional
    public Blocking draft(long actionId, Blocks input) {
        return storeBlocks(actionId, input, false);
    }

    @Transactional
    public Blocking confirm(long actionId, Blocks input) {
        return storeBlocks(actionId, input, true);
    }

    @Transactional(readOnly = true)
    public List<AdminView> reviews(String slotKey) {
        GameSession game = activeGame(slotKey);
        return outstanding(game).map(action -> new AdminView(view(action), detail(game, action))).toList();
    }

    @Transactional
    public void review(long actionId, Review review) {
        if (review == null || review.version() == null || review.approve() == null) {
            throw bad("An action version and a review outcome are required.");
        }
        GameSession game = lockActiveGame(review.slotKey());
        GameAction action = find(game, actionId);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        if (action.getVersion() != review.version() || isFinished(action)) {
            throw conflict("The combat declaration has changed. Refresh the queue.");
        }
        String reason = review.reason() == null || review.reason().isBlank() ? "" : " " + review.reason().trim();
        boolean attack = action.getType() == GameAction.Type.DECLARE_ATTACKERS;
        if (!review.approve()) {
            action.setState(GameAction.State.DISMISSED);
            action.setResolutionReason(reason.trim());
            messages.information(game, action.getPlayerSeat(), limit("The administrator dismissed your "
                    + (attack ? "attack" : "block") + " declaration." + reason));
            return;
        }
        if (action.getState() == GameAction.State.LEASED) {
            throw conflict("The player has not responded yet.");
        }
        if (attack && action.getState() == GameAction.State.PROPOSED) {
            startCombat(game, action);
        } else if (!attack) {
            CombatData data = CombatData.read(action.getCombatData());
            messages.information(game, data.attackerSeat(), limit("Player " + action.getPlayerSeat()
                    + " blocks: " + describeBlocks(game, action, data) + "."));
        }
        action.setState(GameAction.State.COMPLETED);
    }

    private void startCombat(GameSession game, GameAction action) {
        CombatData data = CombatData.read(action.getCombatData());
        PlayerGameState player = requirePlayer(game, action.getPlayerSeat(), "The attacking player is not active.");
        List<GameCardInstance> attackers = data.attackers().stream()
                .map(card -> requireAttacker(player, card.id())).toList();
        Map<Integer, List<CardInfo>> byDefender = new LinkedHashMap<>();
        attackers.forEach(card -> byDefender
                .computeIfAbsent(data.targets().get(card.getId()), seat -> new ArrayList<>())
                .add(info(card, null)));
        attackers.stream().filter(card -> !CombatRules.has(card, "vigilance")).forEach(card -> card.setTapped(true));
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        byDefender.forEach((seat, cards) -> {
            PlayerGameState defender = requirePlayer(game, seat, "An attacked player is not active.");
            GameMessage prompt = sendActionMessage(game, seat, limit("Player " + player.getPlayerId()
                    + " attacks you with " + cards.stream().map(CombatService::describe)
                    .collect(Collectors.joining(", ")) + ". Choose your blockers."));
            Map<Long, Integer> targets = new LinkedHashMap<>();
            cards.forEach(card -> targets.put(card.id(), seat));
            createAction(game, defender, GameAction.Type.DECLARE_BLOCKERS, GameAction.State.LEASED, cards.size(),
                    block -> {
                        block.setGameMessageId(prompt.getId());
                        block.setCombatData(
                                new CombatData(player.getPlayerId(), cards, targets, null).write());
                    });
            publicEvents.recordAutomatic(game, "Player " + player.getPlayerId() + " declared " + cards.size()
                    + " attacker(s) against player " + seat + "; combat requires manual resolution.");
        });
        messages.information(game, player.getPlayerId(), "Your attack was approved.");
    }

    private Blocking storeBlocks(long actionId, Blocks input, boolean confirm) {
        if (input == null || input.seat() == null || input.assignments() == null) {
            throw bad("A player and blocker assignments are required.");
        }
        GameSession game = lockActiveGame(input.slotKey());
        GameAction action = find(game, actionId);
        entityManager.lock(action, LockModeType.PESSIMISTIC_WRITE);
        requireBlockOwner(action, input.seat());
        if (action.getState() != GameAction.State.LEASED) {
            throw conflict("The blockers have already been confirmed.");
        }
        CombatData data = current(game, CombatData.read(action.getCombatData()));
        PlayerGameState defender = requirePlayer(game, input.seat(), "The player is not active.");
        List<Assignment> assignments = validateBlocks(defender, data, input.assignments(), confirm);
        CombatData updated = new CombatData(data.attackerSeat(), data.attackers(), data.targets(), assignments);
        action.setCombatData(updated.write());
        if (confirm) {
            Estimate estimate = estimate(updated, assignments, battlefield(defender), input.seat());
            GameMessage response = messages.send(game.getSlotKey(), GameMessage.Participant.player(input.seat()),
                    GameMessage.Participant.ADMIN, limit("Player " + input.seat() + " blocks: "
                            + describeBlocks(game, action, updated) + ". Estimate: " + describe(estimate, input.seat(),
                            data.attackerSeat())), action.getGameMessageId());
            action.setResponseMessageId(response.getId());
            action.setState(GameAction.State.RESPONDED);
        }
        actions.saveAndFlush(action);
        return blockingView(game, action);
    }

    private static List<Assignment> validateBlocks(PlayerGameState defender, CombatData data,
            List<Assignment> submitted, boolean confirm) {
        Map<Long, CardInfo> attackers = data.attackers().stream()
                .collect(Collectors.toMap(CardInfo::id, card -> card));
        Set<Long> used = new HashSet<>();
        Map<Long, List<Long>> blocks = new LinkedHashMap<>();
        for (Assignment assignment : submitted) {
            if (assignment == null || assignment.blockerIds() == null
                    || !attackers.containsKey(assignment.attackerId())) {
                throw bad("Blockers must be assigned to a creature attacking you.");
            }
            CardInfo attacker = attackers.get(assignment.attackerId());
            for (Long id : assignment.blockerIds()) {
                GameCardInstance blocker = defender.getBattlefield().stream()
                        .filter(card -> card.getId().equals(id)).findFirst()
                        .orElseThrow(() -> conflict("A blocker is no longer on your battlefield."));
                String restriction = CombatRules.blockRestriction(blocker);
                if (restriction != null) {
                    throw conflict(blocker.getName() + " cannot block: " + restriction + ".");
                }
                if (!used.add(id)) {
                    throw bad(blocker.getName() + " cannot block more than one attacker.");
                }
                if (attacker.keywords().contains("flying") && !CombatRules.has(blocker, "flying")
                        && !CombatRules.has(blocker, "reach")) {
                    throw bad(blocker.getName() + " cannot block the flying " + attacker.name() + ".");
                }
                blocks.computeIfAbsent(attacker.id(), key -> new ArrayList<>()).add(id);
            }
        }
        if (confirm) {
            blocks.forEach((attackerId, blockers) -> {
                if (blockers.size() == 1 && attackers.get(attackerId).keywords().contains("menace")) {
                    throw bad(attackers.get(attackerId).name() + " has menace and needs at least two blockers.");
                }
            });
        }
        return blocks.entrySet().stream().map(entry -> new Assignment(entry.getKey(), entry.getValue())).toList();
    }

    private static Estimate estimate(CombatData data, List<Assignment> assignments, List<CardInfo> battlefield,
            int defenderSeat) {
        Map<Long, CardInfo> blockers = battlefield.stream().collect(Collectors.toMap(CardInfo::id, card -> card));
        Map<Long, List<Long>> blocks = assignments.stream()
                .collect(Collectors.toMap(Assignment::attackerId, Assignment::blockerIds));
        List<AttackerEstimate> attackerEstimates = new ArrayList<>();
        List<String> damage = new ArrayList<>();
        int total = 0;
        int toDefender = 0;
        int attackerGain = 0;
        int defenderGain = 0;
        boolean incomplete = false;
        for (CardInfo attacker : data.attackers()) {
            int power = Math.max(0, attacker.power());
            total += power;
            List<CardInfo> assigned = blocks.getOrDefault(attacker.id(), List.of()).stream()
                    .map(blockers::get).filter(Objects::nonNull).toList();
            incomplete |= unsupported(attacker) || assigned.stream().anyMatch(CombatService::unsupported)
                    || assigned.size() > 1;
            if (attacker.keywords().contains("lifelink")) {
                attackerGain += power;
            }
            if (assigned.isEmpty()) {
                toDefender += power;
                damage.add(attacker.name() + " deals " + power + " damage to Player " + defenderSeat);
                attackerEstimates.add(new AttackerEstimate(attacker.id(), 0, 0, 0, 0));
                continue;
            }
            int toAttacker = 0;
            int toughness = 0;
            damage.add(attacker.name() + " deals " + power + " damage to "
                    + (assigned.size() == 1 ? assigned.getFirst().name() : "its blockers ("
                    + assigned.stream().map(CardInfo::name).collect(Collectors.joining(", ")) + ")"));
            for (CardInfo blocker : assigned) {
                int blockerPower = Math.max(0, blocker.power());
                toAttacker += blockerPower;
                toughness += blocker.toughness();
                if (blocker.keywords().contains("lifelink")) {
                    defenderGain += blockerPower;
                }
                damage.add(blocker.name() + " deals " + blockerPower + " damage to " + attacker.name());
            }
            attackerEstimates.add(new AttackerEstimate(attacker.id(), assigned.size(), power, toughness, toAttacker));
        }
        return new Estimate(total, toDefender, attackerGain, defenderGain, attackerEstimates, damage, incomplete);
    }

    private static boolean unsupported(CardInfo card) {
        return card.manualReview() || card.keywords().stream().anyMatch(ESTIMATE_BREAKERS::contains);
    }

    /** Attackers with their current stats; creatures that left the battlefield no longer attack. */
    private static CombatData current(GameSession game, CombatData data) {
        PlayerGameState attacker = game.getPlayerById(data.attackerSeat());
        Map<Long, GameCardInstance> cards = attacker == null ? Map.of() : attacker.getBattlefield().stream()
                .collect(Collectors.toMap(GameCardInstance::getId, card -> card));
        return new CombatData(data.attackerSeat(),
                data.attackers().stream().filter(card -> cards.containsKey(card.id()))
                        .map(card -> info(cards.get(card.id()), null)).toList(),
                data.targets(),
                data.assignments().stream().filter(entry -> cards.containsKey(entry.attackerId())).toList());
    }

    private Blocking blockingView(GameSession game, GameAction action) {
        CombatData data = current(game, CombatData.read(action.getCombatData()));
        PlayerGameState defender = requirePlayer(game, action.getPlayerSeat(), "The player is not active.");
        List<CardInfo> battlefield = battlefield(defender);
        // Cards that left the battlefield or became ineligible are dropped from the stored draft.
        Set<Long> eligible = battlefield.stream().filter(card -> card.restriction() == null)
                .map(CardInfo::id).collect(Collectors.toSet());
        List<Assignment> assignments = data.assignments().stream()
                .map(assignment -> new Assignment(assignment.attackerId(),
                        assignment.blockerIds().stream().filter(eligible::contains).toList()))
                .filter(assignment -> !assignment.blockerIds().isEmpty()).toList();
        return new Blocking(view(action), data.attackers(), battlefield, assignments,
                estimate(data, assignments, battlefield, action.getPlayerSeat()));
    }

    private static List<CardInfo> battlefield(PlayerGameState player) {
        return player.getBattlefield().stream().map(card -> info(card, CombatRules.blockRestriction(card))).toList();
    }

    private String detail(GameSession game, GameAction action) {
        CombatData data = CombatData.read(action.getCombatData());
        if (action.getType() == GameAction.Type.DECLARE_ATTACKERS) {
            return switch (action.getState()) {
                case LEASED -> "Waiting for Player " + action.getPlayerSeat() + " to declare attackers.";
                case RESPONDED -> "Player " + action.getPlayerSeat() + " declines to attack this combat.";
                default -> "Player " + action.getPlayerSeat() + " attacks: " + describeAttack(data) + ".";
            };
        }
        if (action.getState() == GameAction.State.LEASED) {
            return "Waiting for Player " + action.getPlayerSeat() + " to choose blockers against "
                    + data.attackers().stream().map(CombatService::describe).collect(Collectors.joining(", ")) + ".";
        }
        PlayerGameState defender = requirePlayer(game, action.getPlayerSeat(), "The player is not active.");
        CombatData now = current(game, data);
        return "Player " + action.getPlayerSeat() + " blocks: " + describeBlocks(game, action, now)
                + ". Estimate: " + describe(estimate(now, now.assignments(), battlefield(defender),
                action.getPlayerSeat()), action.getPlayerSeat(), data.attackerSeat());
    }

    private String describeBlocks(GameSession game, GameAction action, CombatData data) {
        PlayerGameState defender = requirePlayer(game, action.getPlayerSeat(), "The player is not active.");
        Map<Long, String> names = defender.getBattlefield().stream()
                .collect(Collectors.toMap(GameCardInstance::getId, GameCardInstance::getName));
        Map<Long, List<Long>> blocks = data.assignments().stream()
                .collect(Collectors.toMap(Assignment::attackerId, Assignment::blockerIds));
        return data.attackers().stream().map(attacker -> {
            List<Long> ids = blocks.getOrDefault(attacker.id(), List.of());
            return attacker.name() + " is " + (ids.isEmpty() ? "unblocked" : "blocked by " + ids.stream()
                    .map(id -> names.getOrDefault(id, "card #" + id)).collect(Collectors.joining(" and ")));
        }).collect(Collectors.joining("; "));
    }

    private static String describe(Estimate estimate, int defenderSeat, Integer attackerSeat) {
        StringBuilder text = new StringBuilder("Player ").append(defenderSeat).append(" takes ")
                .append(estimate.damageToDefender()).append(" damage");
        if (estimate.attackerLifeGain() > 0) {
            text.append(", Player ").append(attackerSeat).append(" gains ").append(estimate.attackerLifeGain());
        }
        if (estimate.defenderLifeGain() > 0) {
            text.append(", Player ").append(defenderSeat).append(" gains ").append(estimate.defenderLifeGain());
        }
        text.append(" (").append(String.join("; ", estimate.damage())).append(")");
        if (estimate.incomplete()) {
            text.append(" - incomplete, resolve manually");
        }
        return text.toString();
    }

    private static String describeAttack(CombatData data) {
        return data.attackers().stream().map(card -> describe(card) + " -> Player " + data.targets().get(card.id()))
                .collect(Collectors.joining(", "));
    }

    private static String describe(CardInfo card) {
        return card.name() + " " + card.power() + "/" + card.toughness()
                + (card.keywords().isEmpty() ? "" : " (" + String.join(", ", card.keywords()) + ")");
    }

    private static GameCardInstance requireAttacker(PlayerGameState player, Long id) {
        GameCardInstance card = player.getBattlefield().stream().filter(entry -> entry.getId().equals(id))
                .findFirst().orElseThrow(() -> conflict("An attacker is no longer on the battlefield."));
        String restriction = CombatRules.attackRestriction(card);
        if (restriction != null) {
            throw conflict(card.getName() + " cannot attack: " + restriction + ".");
        }
        return card;
    }

    private static CardInfo info(GameCardInstance card, String restriction) {
        return new CardInfo(card.getId(), card.getName(), CombatRules.power(card), CombatRules.toughness(card),
                card.shownImagePath(), CombatRules.keywords(card), CombatRules.needsManualReview(card), restriction);
    }

    private Stream<GameAction> outstanding(GameSession game) {
        return actions.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter(action -> (action.getType() == GameAction.Type.DECLARE_ATTACKERS
                        || action.getType() == GameAction.Type.DECLARE_BLOCKERS) && !isFinished(action));
    }

    private GameAction attackAction(GameSession game, int seat) {
        return outstanding(game).filter(action -> action.getType() == GameAction.Type.DECLARE_ATTACKERS
                && action.getPlayerSeat() == seat).findFirst().orElse(null);
    }

    private GameAction find(GameSession game, long actionId) {
        return actions.findById(actionId)
                .filter(action -> action.getGameSessionId().equals(game.getId())
                        && (action.getType() == GameAction.Type.DECLARE_ATTACKERS
                        || action.getType() == GameAction.Type.DECLARE_BLOCKERS))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Combat declaration not found."));
    }

    private static void requireBlockOwner(GameAction action, int seat) {
        if (action.getType() != GameAction.Type.DECLARE_BLOCKERS || action.getPlayerSeat() != seat
                || isFinished(action)) {
            throw conflict("This blocker declaration is no longer open.");
        }
    }

    private static boolean isFinished(GameAction action) {
        return action.getState() == GameAction.State.COMPLETED || action.getState() == GameAction.State.DISMISSED;
    }

    private View view(GameAction action) {
        CombatData data = CombatData.read(action.getCombatData());
        return new View(action.getId(), action.getType().name(), action.getPlayerSeat(), data.attackerSeat(),
                action.getState().name(), action.getVersion(), action.getAmount());
    }

    private static String limit(String text) {
        return text.length() <= MAX_MESSAGE ? text : text.substring(0, MAX_MESSAGE - 3) + "...";
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
