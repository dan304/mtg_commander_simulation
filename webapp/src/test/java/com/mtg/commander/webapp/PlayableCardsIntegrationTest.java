package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.DeckCard;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.PreparedDeckRepository;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.PreparedDeckManaExamples;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:playable;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@Transactional
class PlayableCardsIntegrationTest {
    @Autowired GameStateService service;
    @Autowired GameSessionRepository games;
    @Autowired CardRepository cards;
    @Autowired PreparedDeckRepository decks;
    @Autowired PreparedDeckManaExamples examples;
    @Autowired EntityManager entityManager;
    @Autowired ActiveGameService activeGames;
    @Autowired PlayerSeatService seats;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @ParameterizedTest(name = "{0}")
    @MethodSource("boardStates")
    void evaluatesElevenImportedSpellsIndependently(String board, boolean payLife, int life, Set<String> expected) {
        PlayerGameState player = player(life);
        addHand(player);
        switch (board) {
            case "forest" -> land(player, "Forest");
            case "forest-ring" -> {
                land(player, "Forest");
                permanent(player, "Sol Ring");
            }
            case "forests-birds" -> {
                land(player, "Forest");
                land(player, "Forest");
                permanent(player, "Birds of Paradise");
            }
            case "esper" -> {
                land(player, "Island");
                land(player, "Plains");
                land(player, "Swamp");
            }
            case "swamps" -> {
                land(player, "Swamp");
                land(player, "Swamp");
                land(player, "Swamp");
            }
            case "unavailable" -> {
                land(player, "Forest").setTapped(true);
                permanent(player, "Birds of Paradise").setSummoningSick(true);
            }
            case "tower-ring" -> {
                land(player, "Command Tower");
                permanent(player, "Sol Ring");
            }
            case "tower" -> land(player, "Command Tower");
            case "tribe" -> permanent(player, "Llanowar Tribe");
            default -> throw new IllegalArgumentException(board);
        }
        long id = persist(player);

        assertThat(service.getPlayableCardsOnHand(id, 1, false, payLife))
                .extracting(GameCardInstance::getName).containsExactlyInAnyOrderElementsOf(expected);
    }

    static Stream<Arguments> boardStates() {
        return Stream.of(
                Arguments.of("forest", false, 40, Set.of("Sol Ring", "Birds of Paradise")),
                Arguments.of("forest-ring", true, 40, Set.of("Sol Ring", "Birds of Paradise",
                        "Heroic Intervention", "Cultivate", "Dismember", "Norn's Annex")),
                Arguments.of("forests-birds", false, 40, Set.of("Sol Ring", "Birds of Paradise",
                        "Heroic Intervention", "Cultivate", "Llanowar Tribe", "Swords to Plowshares")),
                Arguments.of("esper", false, 40, Set.of("Sol Ring", "Swords to Plowshares", "Anguished Unmaking")),
                Arguments.of("swamps", true, 3, Set.of("Sol Ring", "Dismember")),
                Arguments.of("unavailable", false, 40, Set.of()),
                Arguments.of("tower-ring", true, 40, Set.of("Sol Ring", "Swords to Plowshares",
                        "Dismember", "Norn's Annex")),
                Arguments.of("tower", false, 40, Set.of("Sol Ring", "Swords to Plowshares")),
                Arguments.of("tribe", false, 40, Set.of("Sol Ring", "Birds of Paradise", "Heroic Intervention",
                        "Cultivate", "Llanowar Tribe")));
    }

    @ParameterizedTest(name = "{0}, forecast={1}")
    @MethodSource("landDrops")
    void considersAtMostOneUsableLandFromHand(String board, boolean forecast, boolean greenSpell, boolean whiteSpell) {
        PlayerGameState player = player(40);
        addHand(player);
        switch (board) {
            case "forest-and-two-lands" -> {
                land(player, "Forest");
                handLand(player, "Forest");
                handLand(player, "Plains");
            }
            case "only-tapped-land" -> {
                land(player, "Forest");
                handLand(player, "Arcane Sanctum");
            }
            case "check-land" -> {
                land(player, "Forest");
                handLand(player, "Sunpetal Grove");
            }
            case "check-land-no-forest" -> {
                land(player, "Swamp");
                handLand(player, "Sunpetal Grove");
            }
            case "empty-board" -> {
                handLand(player, "Forest");
                handLand(player, "Plains");
            }
            case "canopy-one" -> {
                land(player, "Forest");
                handLand(player, "Canopy Vista");
            }
            case "canopy-two" -> {
                land(player, "Forest");
                land(player, "Forest");
                handLand(player, "Canopy Vista");
            }
            default -> throw new IllegalArgumentException(board);
        }
        long id = persist(player);
        List<String> result = service.getPlayableCardsOnHand(id, 1, forecast, false).stream()
                .map(GameCardInstance::getName).toList();
        assertThat(result.contains("Heroic Intervention")).isEqualTo(greenSpell);
        assertThat(result.contains("Swords to Plowshares")).isEqualTo(whiteSpell);
    }

    static Stream<Arguments> landDrops() {
        return Stream.of(
                Arguments.of("forest-and-two-lands", false, false, false),
                Arguments.of("forest-and-two-lands", true, true, true),
                Arguments.of("only-tapped-land", true, false, false),
                Arguments.of("check-land", true, true, true),
                Arguments.of("check-land-no-forest", true, false, false),
                Arguments.of("empty-board", true, false, true),
                Arguments.of("canopy-one", true, false, false),
                Arguments.of("canopy-two", true, true, true));
    }

    @Test
    void exampleSearchOnlyIncludesPreparedDeckCards() {
        Card deckCard = new Card("Sol Ring");
        deckCard.setText("{T}: Add {C}{C}.");
        Card unrelated = new Card("Not in a deck");
        unrelated.setText("{T}: Add {G}.");
        cards.saveAllAndFlush(List.of(deckCard, unrelated));
        PreparedDeck deck = new PreparedDeck();
        deck.setName("Imported examples");
        DeckCard entry = new DeckCard();
        entry.setCard(deckCard);
        entry.setAmount(100);
        deck.addCard(entry);
        decks.saveAndFlush(deck);
        PreparedDeck incomplete = new PreparedDeck();
        incomplete.setName("Incomplete deck");
        DeckCard incompleteEntry = new DeckCard();
        incompleteEntry.setCard(unrelated);
        incompleteEntry.setAmount(99);
        incomplete.addCard(incompleteEntry);
        decks.saveAndFlush(incomplete);
        entityManager.clear();

        assertThat(examples.find("%Add%")).extracting(Card::getName).containsExactly("Sol Ring");
    }

    @Test
    void missingGameAndPlayerAreReported() {
        assertThatThrownBy(() -> service.getPlayableCardsOnHand(-1, 1, false, false))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Game session not found");
        long id = persist(player(40));
        assertThatThrownBy(() -> service.getPlayableCardsOnHand(id, 2, false, false))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Player not found");
    }

    @Test
    void aiEndpointReturnsOnlyCompactPlayableCardsForTheKeyOwner() throws Exception {
        PlayerGameState first = player(40);
        GameCardInstance elf = card("Llanowar Elves", "{G}", "Creature — Elf Druid", "{T}: Add {G}.");
        elf.setPower("1");
        elf.setToughness("1");
        elf.setOwner(first);
        first.getHand().add(elf);
        hand(first, "Cultivate", "{2}{G}", "Sorcery");
        handLand(first, "Forest");
        land(first, "Forest");
        GameCardInstance faceDown = card("Hidden", "{G}", "Creature", "Hidden text");
        faceDown.setFaceDown(true);
        faceDown.setOwner(first);
        first.getHand().add(faceDown);

        PlayerGameState second = player(40);
        second.setPlayerId(2);
        hand(second, "Other player's spell", "{0}", "Artifact");
        GameSession game = new GameSession();
        game.setSlotKey("playable-endpoint");
        for (PlayerGameState state : List.of(first, second)) {
            state.setGameSession(game);
            game.getPlayers().add(state);
        }
        game = games.saveAndFlush(game);
        activeGames.activate(game);
        String firstKey = seats.regenerateApiKey(1);
        String secondKey = seats.regenerateApiKey(2);
        entityManager.flush();
        entityManager.clear();

        JsonNode result = mapper.readTree(mvc.perform(get("/api/ai/v1/me/playable-cards")
                        .header("X-Api-Key", firstKey))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(result).hasSize(2);
        JsonNode elfJson = result.get(0);
        assertThat(elfJson.properties()).extracting(Entry::getKey)
                .containsExactlyInAnyOrder("name", "text", "type", "power", "toughness", "manaCost", "colouredMana");
        assertThat(elfJson.path("name").asText()).isEqualTo("Llanowar Elves");
        assertThat(elfJson.path("text").asText()).isEqualTo("{T}: Add {G}.");
        assertThat(elfJson.path("type")).extracting(JsonNode::asText)
                .containsExactly("Creature", "Elf", "Druid");
        assertThat(elfJson.path("power").asText()).isEqualTo("1");
        assertThat(elfJson.path("toughness").asText()).isEqualTo("1");
        assertThat(elfJson.path("manaCost").asText()).isEqualTo("{G}");
        assertThat(elfJson.path("colouredMana").path("G").asInt()).isEqualTo(1);
        assertThat(result.get(1).path("name").asText()).isEqualTo("Forest");
        assertThat(result.get(1).path("colouredMana").isEmpty()).isTrue();
        JsonNode otherResult = mapper.readTree(mvc.perform(get("/api/ai/v1/me/playable-cards")
                        .header("X-Api-Key", secondKey))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(otherResult).hasSize(1);
        assertThat(otherResult.get(0).path("name").asText()).isEqualTo("Other player's spell");
        mvc.perform(get("/api/ai/v1/me/playable-cards")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/ai/v1/me/playable-cards").header("X-Api-Key", "invalid"))
                .andExpect(status().isUnauthorized());
    }

    private PlayerGameState player(int life) {
        Player player = new Player();
        player.setName("Test player");
        PlayerGameState state = new PlayerGameState();
        state.setPlayer(player);
        state.setPlayerId(1);
        state.setDisplayName("Test player");
        state.setLifePoints(life);
        GameCardInstance commander = card("Y'shtola, Night's Blessed", "{1}{W}{U}{B}",
                "Legendary Creature — Cat Warlock", "");
        commander.setOwner(state);
        state.getCommandZone().add(commander);
        state.setCommander(commander);
        return state;
    }

    private long persist(PlayerGameState state) {
        GameSession game = new GameSession();
        game.setSlotKey("playable-test");
        state.setGameSession(game);
        game.getPlayers().add(state);
        long id = games.saveAndFlush(game).getId();
        entityManager.clear();
        return id;
    }

    private void addHand(PlayerGameState player) {
        hand(player, "Sol Ring", "{1}", "Artifact");
        hand(player, "Birds of Paradise", "{G}", "Creature — Bird");
        hand(player, "Heroic Intervention", "{1}{G}", "Instant");
        hand(player, "Cultivate", "{2}{G}", "Sorcery");
        hand(player, "Llanowar Tribe", "{G}{G}{G}", "Creature — Elf Druid");
        hand(player, "Gigantosaurus", "{G}{G}{G}{G}{G}", "Creature — Dinosaur");
        hand(player, "Swords to Plowshares", "{W}", "Instant");
        hand(player, "Anguished Unmaking", "{1}{W}{B}", "Instant");
        hand(player, "Render Silent", "{W}{U}{U}", "Instant");
        hand(player, "Dismember", "{1}{B/P}{B/P}", "Instant");
        hand(player, "Norn's Annex", "{3}{W/P}{W/P}", "Artifact");
    }

    private void hand(PlayerGameState player, String name, String cost, String type) {
        GameCardInstance card = card(name, cost, type, "");
        card.setOwner(player);
        player.getHand().add(card);
    }

    private GameCardInstance handLand(PlayerGameState player, String name) {
        GameCardInstance card = source(name);
        card.setOwner(player);
        player.getHand().add(card);
        return card;
    }

    private GameCardInstance land(PlayerGameState player, String name) {
        GameCardInstance card = source(name);
        card.setOwner(player);
        player.getLands().add(card);
        return card;
    }

    private GameCardInstance permanent(PlayerGameState player, String name) {
        GameCardInstance card = source(name);
        card.setOwner(player);
        player.getBattlefield().add(card);
        return card;
    }

    private GameCardInstance source(String name) {
        return switch (name) {
            case "Forest", "Island", "Plains", "Swamp" -> card(name, "", "Basic Land — " + name, "");
            case "Sol Ring" -> card(name, "{1}", "Artifact", "{T}: Add {C}{C}.");
            case "Birds of Paradise" -> card(name, "{G}", "Creature — Bird", "{T}: Add one mana of any color.");
            case "Llanowar Tribe" -> card(name, "{G}{G}{G}", "Creature — Elf Druid", "{T}: Add {G}{G}{G}.");
            case "Command Tower" -> card(name, "", "Land",
                    "{T}: Add one mana of any color in your commander's color identity.");
            case "Arcane Sanctum" -> card(name, "", "Land", "This land enters tapped.\n{T}: Add {W}, {U}, or {B}.");
            case "Sunpetal Grove" -> card(name, "", "Land",
                    "This land enters tapped unless you control a Forest or a Plains.\n{T}: Add {G} or {W}.");
            case "Canopy Vista" -> card(name, "", "Land — Forest Plains",
                    "({T}: Add {G} or {W}.)\nThis land enters tapped unless you control two or more basic lands.");
            default -> throw new IllegalArgumentException(name);
        };
    }

    private GameCardInstance card(String name, String cost, String type, String text) {
        GameCardInstance card = new GameCardInstance();
        card.setName(name);
        card.setManaCostString(cost);
        card.setTypeLine(type);
        card.setText(text);
        return card;
    }
}
