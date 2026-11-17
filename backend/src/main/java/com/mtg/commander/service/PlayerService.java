package com.mtg.commander.service;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.repository.GameSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlayerService {
    public static final String DEFAULT_SLOT = "default";
    public static final String LAST_SAVED_SLOT = "last_saved";

    private final GameSessionRepository gameSessionRepository;

    public PlayerService(GameSessionRepository gameSessionRepository) {
        this.gameSessionRepository = gameSessionRepository;
    }

    @Transactional
    public void ensureSaveSlots() {
        ensureSlot(DEFAULT_SLOT);
        ensureSlot(LAST_SAVED_SLOT);
    }

    @Transactional
    public GameSession ensureSlot(String slotKey) {
        return gameSessionRepository.findBySlotKey(slotKey)
                .orElseGet(() -> gameSessionRepository.save(createDemoGame(slotKey)));
    }

    private GameSession createDemoGame(String slotKey) {
        GameSession session = new GameSession();
        session.setSlotKey(slotKey);
        session.setTurnNumber(1);
        session.setCurrentPhase("UPKEEP");

        for (int seat = 1; seat <= 4; seat++) {
            Player player = new Player();
            player.setGameSession(session);
            player.setPlayerId(seat);
            player.setName("Player " + seat);
            player.setLifePoints(40);
            player.setHumanPlayer(true);
            session.getPlayers().add(player);

            addCard(player.getHand(), player, "Lightning Bolt", "Deal 3 damage to any target.",
                    "{R}", "Instant", null, null);
            addCard(player.getHand(), player, "Counterspell", "Counter target spell.",
                    "{U}{U}", "Instant", null, null);
            addCard(player.getLands(), player, "Forest", "Tap: Add G.", "",
                    "Basic Land — Forest", null, null);
            addCard(player.getLands(), player, "Mountain", "Tap: Add R.", "",
                    "Basic Land — Mountain", null, null);
            addCard(player.getBattlefield(), player, "Serra Angel", "Flying, vigilance.",
                    "{3}{W}{W}", "Creature — Angel", "4", "4");
            addCard(player.getGraveyard(), player, "Doom Blade",
                    "Destroy target nonblack creature.", "{1}{B}", "Instant", null, null);
            addCard(player.getExiled(), player, "Pacifism",
                    "Enchanted creature cannot attack or block.", "{1}{W}",
                    "Enchantment — Aura", null, null);

            List<String[]> deck = List.of(
                    new String[]{"Forest", "Tap: Add G.", "", "Basic Land — Forest", "", ""},
                    new String[]{"Mountain", "Tap: Add R.", "", "Basic Land — Mountain", "", ""},
                    new String[]{"Lightning Bolt", "Deal 3 damage to any target.", "{R}", "Instant", "", ""},
                    new String[]{"Counterspell", "Counter target spell.", "{U}{U}", "Instant", "", ""},
                    new String[]{"Doom Blade", "Destroy target nonblack creature.", "{1}{B}", "Instant", "", ""},
                    new String[]{"Sol Ring", "Tap: Add two colorless mana.", "{1}", "Artifact", "", ""},
                    new String[]{"Command Tower", "Add one mana of any color in your commander’s color identity.",
                            "", "Land", "", ""},
                    new String[]{"Arcane Signet",
                            "Tap: Add one mana of any color in your commander’s color identity.",
                            "{2}", "Artifact", "", ""},
                    new String[]{"Pacifism", "Enchanted creature cannot attack or block.",
                            "{1}{W}", "Enchantment — Aura", "", ""},
                    new String[]{"Shivan Dragon",
                            "Flying. {R}: Shivan Dragon gets +1/+0 until end of turn.",
                            "{4}{R}{R}", "Creature — Dragon", "5", "5"}
            );
            for (String[] card : deck) {
                addCard(player.getDeck(), player, card[0], card[1], card[2], card[3],
                        emptyToNull(card[4]), emptyToNull(card[5]));
            }

            GameCardInstance commander = createCard(player, player.getName() + "'s Commander",
                    "Demo commander card for interaction testing.", "{2}{G}",
                    "Legendary Creature", "3", "3");
            commander.setCommander(true);
            player.setCommander(commander);
            player.getCommandZone().add(commander);
        }

        session.setCurrentPlayer(session.getPlayers().get(0));
        return session;
    }

    private static void addCard(
            List<GameCardInstance> zone,
            Player owner,
            String name,
            String text,
            String manaCost,
            String typeLine,
            String power,
            String toughness) {
        zone.add(createCard(owner, name, text, manaCost, typeLine, power, toughness));
    }

    private static GameCardInstance createCard(
            Player owner,
            String name,
            String text,
            String manaCost,
            String typeLine,
            String power,
            String toughness) {
        GameCardInstance card = new GameCardInstance();
        card.setOwner(owner);
        card.setName(name);
        card.setText(text);
        card.setManaCost(manaCost);
        card.setTypeLine(typeLine);
        card.setPower(power);
        card.setToughness(toughness);
        return card;
    }

    private static String emptyToNull(String value) {
        return value.isEmpty() ? null : value;
    }
}
