package com.mtg.commander.service;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.Colour;
import com.mtg.commander.model.DeckCard;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.dto.DeckAssignmentRequest;
import com.mtg.commander.dto.PlayerDeckAssignmentDto;
import com.mtg.commander.repository.GameCardInstanceRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.PreparedDeckRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class PlayerService {
    public static final String DEFAULT_SLOT = "default";
    public static final String LAST_SAVED_SLOT = "last_saved";
    public static final String LATEST_TITLE = "Latest";
    private static final List<String> DEFAULT_DECK_NAMES = List.of(
            "Serah & Venat, Hydelins Company",
            "Y'shtola, Night's Blessed Less Scions Updated",
            "Meatsqueak – The Squirrel Pantry",
            "Tramplesaurus Rex b2 modificadiño");
    private static final String SQUIRREL_COMMANDER = "Tippy-Toe, Terrific Partner";

    private final GameSessionRepository gameSessionRepository;
    private final PreparedDeckRepository preparedDeckRepository;
    private final GameCardInstanceRepository gameCardInstanceRepository;
    private final EntityManager entityManager;

    public PlayerService(GameSessionRepository gameSessionRepository, PreparedDeckRepository preparedDeckRepository,
            GameCardInstanceRepository gameCardInstanceRepository, EntityManager entityManager) {
        this.gameSessionRepository = gameSessionRepository;
        this.preparedDeckRepository = preparedDeckRepository;
        this.gameCardInstanceRepository = gameCardInstanceRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public void ensureSaveSlots() {
        ensureSlot(DEFAULT_SLOT);
        ensureSlot(LAST_SAVED_SLOT);
        if (gameSessionRepository.findByDefaultTemplateTrue().isEmpty()) {
            String slot = "template-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
            GameSession template = createDemoGame(slot, true);
            template.setDefaultTemplate(true);
            gameSessionRepository.save(template);
        }
    }

    @Transactional
    public GameSession ensureSlot(String slotKey) {
        return gameSessionRepository.findBySlotKey(slotKey)
                .orElseGet(() -> {
                    if (!DEFAULT_SLOT.equals(slotKey) && !LAST_SAVED_SLOT.equals(slotKey)) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Save slot not found: " + slotKey);
                    }
                    GameSession created = createDemoGame(slotKey, false);
                    if (LAST_SAVED_SLOT.equals(slotKey)) {
                        created.setSessionTitle(LATEST_TITLE);
                    }
                    return gameSessionRepository.save(created);
                });
    }

    @Transactional
    public GameSession createSaveSlot(String title) {
        String slot = "save-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        GameSession created = createDemoGame(slot, false);
        created.setSessionTitle(title);
        return gameSessionRepository.save(created);
    }

    @Transactional
    public void prepareDefaultTemplate(GameSession session) {
        entityManager.lock(session, LockModeType.PESSIMISTIC_WRITE);
        List<PlayerGameState> players = session.getPlayers();
        List<PreparedDeck> decks = resolveTemplateDecks(players);
        if (players.size() != 4) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The default template must have four players.");
        }
        boolean alreadyPrepared = true;
        for (int i = 0; i < 4; i++) {
            if (players.get(i).getPlayerId() != i + 1) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The default template has invalid seats.");
            }
            PreparedDeck current = players.get(i).getPreparedDeck();
            Long currentId = current == null ? null : current.getId();
            Long targetId = decks.get(i) == null ? null : decks.get(i).getId();
            if (!Objects.equals(currentId, targetId) || !instancesMatchDeck(players.get(i), decks.get(i))) {
                alreadyPrepared = false;
            }
        }
        if (alreadyPrepared) {
            return;
        }

        List<List<DeckCard>> cardsByDeck = new ArrayList<>();
        for (int i = 0; i < decks.size(); i++) {
            if (decks.get(i) == null) {
                cardsByDeck.add(List.of());
                continue;
            }
            List<DeckCard> cards = decks.get(i).getCardInDeck().stream()
                    .sorted(Comparator.comparing(DeckCard::getId)).toList();
            boolean flagged = cards.stream().anyMatch(DeckCard::isCommander);
            int commanders = 0;
            int librarySize = 0;
            for (DeckCard card : cards) {
                if (card.getAmount() < 1) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Invalid card quantity in default deck: " + decks.get(i).getName());
                }
                boolean commander = isTemplateCommander(card, flagged);
                if (commander) {
                    commanders++;
                }
                librarySize += card.getAmount() - (commander ? 1 : 0);
            }
            if (commanders != 1 || librarySize < 7) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Default deck needs one commander and at least seven other cards: " + decks.get(i).getName());
            }
            // TODO: Complete the source deck lists to 99 non-commander cards.
            cardsByDeck.add(cards);
        }

        Map<Long, GameCardInstance> oldCards = GameStateService.collectInstances(players);
        for (GameCardInstance card : oldCards.values()) {
            card.getAttachedCards().clear();
        }
        for (PlayerGameState player : players) {
            player.setCommander(null);
            player.getDeck().clear();
            player.getHand().clear();
            player.getGraveyard().clear();
            player.getBattlefield().clear();
            player.getExiled().clear();
            player.getLands().clear();
            player.getCommandZone().clear();
            player.getCommanderDamageByPlayerId().clear();
            player.setLifePoints(40);
            player.setPoisonCounters(0);
        }
        entityManager.flush();
        gameCardInstanceRepository.deleteAllById(oldCards.keySet());
        entityManager.flush();
        entityManager.lock(session, LockModeType.PESSIMISTIC_FORCE_INCREMENT);

        for (int i = 0; i < players.size(); i++) {
            PlayerGameState player = players.get(i);
            player.setPreparedDeck(decks.get(i));
            boolean flagged = cardsByDeck.get(i).stream().anyMatch(DeckCard::isCommander);
            for (DeckCard card : cardsByDeck.get(i)) {
                boolean commander = isTemplateCommander(card, flagged);
                for (int copy = 0; copy < card.getAmount(); copy++) {
                    GameCardInstance instance = catalogInstance(player, card.getCard());
                    boolean isCommander = commander && copy == 0;
                    instance.setCommander(isCommander);
                    gameCardInstanceRepository.save(instance);
                    if (isCommander) {
                        player.setCommander(instance);
                        player.getCommandZone().add(instance);
                    } else {
                        player.getDeck().add(instance);
                    }
                }
            }
        }
        session.setTurnNumber(1);
        session.setCurrentPhase("UPKEEP");
        session.setCurrentPlayer(players.get(0));
        entityManager.flush();
    }

    // The template must follow edits of the assigned deck's cards, not only changes of the deck id.
    private static boolean instancesMatchDeck(PlayerGameState player, PreparedDeck deck) {
        Map<Long, Integer> actual = new HashMap<>();
        for (GameCardInstance instance : GameStateService.collectInstances(List.of(player)).values()) {
            Long cardId = instance.getCatalogCard() == null ? null : instance.getCatalogCard().getId();
            actual.merge(cardId, 1, Integer::sum);
        }
        Map<Long, Integer> expected = new HashMap<>();
        if (deck != null) {
            for (DeckCard card : deck.getCardInDeck()) {
                expected.merge(card.getCard().getId(), card.getAmount(), Integer::sum);
            }
        }
        return actual.equals(expected);
    }

    private static PlayerDeckAssignmentDto toAssignment(PlayerGameState player) {
        PreparedDeck deck = player.getPreparedDeck();
        return new PlayerDeckAssignmentDto(player.getPlayerId(), player.getDisplayName(),
                deck == null ? null : deck.getId());
    }

    @Transactional
    public List<PlayerDeckAssignmentDto> getDefaultDeckAssignments() {
        ensureSaveSlots();
        GameSession template = gameSessionRepository.findByDefaultTemplateTrue().orElseThrow(() ->
                new ResponseStatusException(HttpStatus.CONFLICT, "The default starting template is missing."));
        prepareDefaultTemplate(template);
        return template.getPlayers().stream()
                .sorted(Comparator.comparingInt(PlayerGameState::getPlayerId))
                .map(PlayerService::toAssignment)
                .toList();
    }

    @Transactional
    public List<PlayerDeckAssignmentDto> saveDefaultDeckAssignments(DeckAssignmentRequest request) {
        if (request == null || request.assignments() == null || request.assignments().size() != 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Exactly four player deck assignments are required.");
        }
        Map<Integer, PreparedDeck> requestedDecks = new HashMap<>();
        for (DeckAssignmentRequest.Assignment assignment : request.assignments()) {
            if (assignment == null || assignment.playerId() < 1 || assignment.playerId() > 4
                    || requestedDecks.containsKey(assignment.playerId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Each of the four player seats must appear exactly once.");
            }
            PreparedDeck deck = assignment.preparedDeckId() == null ? null
                    : preparedDeckRepository.findById(assignment.preparedDeckId()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Prepared deck not found: " + assignment.preparedDeckId()));
            requestedDecks.put(assignment.playerId(), deck);
        }
        if (requestedDecks.size() != 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Each of the four player seats must appear exactly once.");
        }

        ensureSaveSlots();
        GameSession template = gameSessionRepository.findByDefaultTemplateTrue().orElseThrow(() ->
                new ResponseStatusException(HttpStatus.CONFLICT, "The default starting template is missing."));
        prepareDefaultTemplate(template);
        for (PlayerGameState player : template.getPlayers()) {
            if (!requestedDecks.containsKey(player.getPlayerId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "The default template does not contain all four player seats.");
            }
            player.setPreparedDeck(requestedDecks.get(player.getPlayerId()));
        }
        prepareDefaultTemplate(template);
        return template.getPlayers().stream()
                .sorted(Comparator.comparingInt(PlayerGameState::getPlayerId))
                .map(PlayerService::toAssignment)
                .toList();
    }

    private List<PreparedDeck> resolveTemplateDecks(List<PlayerGameState> players) {
        List<PreparedDeck> decks = new ArrayList<>();
        // Only a brand-new, empty template falls back to the named default decks;
        // otherwise a null deck means the seat is intentionally (or temporarily) unassigned.
        boolean bootstrap = players.stream().allMatch(player -> player.getPreparedDeck() == null)
                && GameStateService.collectInstances(players).isEmpty();
        for (int i = 0; i < DEFAULT_DECK_NAMES.size(); i++) {
            PreparedDeck assigned = i < players.size() ? players.get(i).getPreparedDeck() : null;
            if (assigned != null) {
                decks.add(assigned);
            } else {
                decks.add(bootstrap ? findDefaultDeck(i) : null);
            }
        }
        return decks;
    }

    private PreparedDeck findDefaultDeck(int seatIndex) {
        String name = DEFAULT_DECK_NAMES.get(seatIndex);
        List<PreparedDeck> matches = preparedDeckRepository.findByName(name);
        if (matches.size() != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Default deck must exist exactly once: " + name);
        }
        return matches.get(0);
    }

    // The Squirrel name fallback only applies to legacy decks without an explicit commander flag.
    private static boolean isTemplateCommander(DeckCard card, boolean deckHasFlaggedCommander) {
        return card.isCommander()
                || (!deckHasFlaggedCommander && SQUIRREL_COMMANDER.equals(card.getCard().getName()));
    }

    private static GameCardInstance catalogInstance(PlayerGameState owner, Card card) {
        GameCardInstance instance = createCard(owner, card.getName(), card.getText(), card.getManaAsString(),
                card.getTypeLine(), card.getPower(), card.getToughness());
        instance.setCatalogCard(card);
        if (card.isDoubleFaced()) {
            instance.applyFace(true);
        }
        if (card.getColour() != null) {
            instance.setColours(card.getColour().stream().map(Colour::name).toList());
        }
        return instance;
    }

    private GameSession createDemoGame(String slotKey, boolean startingTemplate) {
        GameSession session = new GameSession();
        session.setSlotKey(slotKey);
        session.setTurnNumber(1);
        session.setCurrentPhase("UPKEEP");

        for (int seat = 1; seat <= 4; seat++) {
            Player identity = new Player();
            identity.setName("Player " + seat);
            identity.setHumanPlayer(true);
            PlayerGameState player = new PlayerGameState();
            player.setGameSession(session);
            player.setPlayer(identity);
            player.setPlayerId(seat);
            player.setDisplayName(identity.getName());
            player.setHumanPlayer(identity.isHumanPlayer());
            player.setLifePoints(40);
            session.getPlayers().add(player);

            if (!startingTemplate) {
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
            }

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
            int cardCount = startingTemplate ? 99 : deck.size();
            for (int i = 0; i < cardCount; i++) {
                String[] card = deck.get(i % deck.size());
                List<GameCardInstance> zone = startingTemplate && i < 7 ? player.getHand() : player.getDeck();
                addCard(zone, player, card[0], card[1], card[2], card[3],
                        emptyToNull(card[4]), emptyToNull(card[5]));
            }

            GameCardInstance commander = createCard(player, identity.getName() + "'s Commander",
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
            PlayerGameState owner,
            String name,
            String text,
            String manaCost,
            String typeLine,
            String power,
            String toughness) {
        zone.add(createCard(owner, name, text, manaCost, typeLine, power, toughness));
    }

    private static GameCardInstance createCard(
            PlayerGameState owner,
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
        card.setManaCostString(manaCost);
        card.setTypeLine(typeLine);
        card.setPower(power);
        card.setToughness(toughness);
        return card;
    }

    private static String emptyToNull(String value) {
        return value.isEmpty() ? null : value;
    }
}
