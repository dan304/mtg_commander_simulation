package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.DeckAssignmentRequest;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.GameStateDto.PlayerStateDto;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.PreparedDeckRepository;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@EnabledIfEnvironmentVariable(named = "COMMANDER_ENDPOINT_TEST_DATABASE_URL", matches = "jdbc:postgresql:.*")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PreparedDeckAiEndpointIntegrationTest {
    private static final List<String> TEST_DECKS = List.of(
            "Serah & Venat, Hydelins Company",
            "Squirrel Deck",
            "Trample Dinosaur Deck",
            "Y'shtola, Night's Blessed Less Scions Updated");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private PreparedDeckRepository decks;
    @Autowired private GameSessionRepository gameSessions;
    @Autowired private PlayerService players;
    @Autowired private GameStateService games;
    @Autowired private PlayerSeatService seats;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> System.getenv("COMMANDER_ENDPOINT_TEST_DATABASE_URL"));
        registry.add("spring.datasource.username", () -> System.getenv("COMMANDER_ENDPOINT_TEST_DATABASE_USER"));
        registry.add("spring.datasource.password", () -> System.getenv("COMMANDER_ENDPOINT_TEST_DATABASE_PASSWORD"));
    }

    @Test
    void publicAndPrivateEndpointsUseTheFourCurrentNinetyNinePlusCommanderDecks() throws Exception {
        Map<String, PreparedDeck> decksByName = decks.findAllByOrderByNameAscIdAsc().stream()
                .collect(Collectors.toMap(PreparedDeck::getName, Function.identity()));
        List<PreparedDeck> selectedDecks = TEST_DECKS.stream().map(name -> {
            PreparedDeck deck = decksByName.get(name);
            assertThat(deck).as("prepared deck %s", name).isNotNull();
            assertThat(deck.getCardInDeck().stream().filter(card -> !card.isCommander())
                    .mapToInt(card -> card.getAmount()).sum()).as("%s main-deck count", name).isEqualTo(99);
            assertThat(deck.getCardInDeck().stream().filter(card -> card.isCommander())
                    .mapToInt(card -> card.getAmount()).sum()).as("%s commander count", name).isEqualTo(1);
            return deck;
        }).toList();

        players.saveDefaultDeckAssignments(new DeckAssignmentRequest(
                java.util.stream.IntStream.range(0, selectedDecks.size())
                        .mapToObj(index -> new DeckAssignmentRequest.Assignment(
                                index + 1, selectedDecks.get(index).getId()))
                        .toList()));
        String templateSlot = gameSessions.findByDefaultTemplateTrue().orElseThrow().getSlotKey();
        GameStateDto template = games.load(templateSlot);
        for (PlayerStateDto player : template.players()) {
            assertThat(player.hand().size() + player.deck().size() + player.commandZone().size())
                    .as("template seat %s", player.playerId()).isEqualTo(100);
        }
        GameStateDto savedGame = games.createSave("AI endpoint test " + UUID.randomUUID(), template);
        for (PlayerStateDto player : savedGame.players()) {
            assertThat(player.hand().size() + player.deck().size() + player.commandZone().size())
                    .as("saved seat %s", player.playerId()).isEqualTo(100);
        }

        JsonNode summaries = mapper.readTree(mvc.perform(get("/api/ai/v1/game/players"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(summaries.size()).isEqualTo(4);
        for (JsonNode player : summaries) {
            assertThat(player.path("handSize").asInt() + player.path("deckSize").asInt()
                    + player.path("commandZoneSize").asInt())
                    .as("seat %s (hand=%s, library=%s, commander=%s)", player.path("playerId").asInt(),
                            player.path("handSize").asInt(), player.path("deckSize").asInt(),
                            player.path("commandZoneSize").asInt())
                    .isEqualTo(100);
        }

        String apiKey = seats.regenerateApiKey(1);
        JsonNode ownHand = mapper.readTree(mvc.perform(get("/api/ai/v1/me/hand")
                        .header("X-Api-Key", apiKey))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(ownHand.path("cards").size()).isEqualTo(7);
        mvc.perform(get("/api/ai/v1/me/hand").header("X-Api-Key", "invalid-key"))
                .andExpect(status().isUnauthorized());
    }
}
