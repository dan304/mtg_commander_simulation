package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.DeckCard;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.PreparedDeckRepository;
import com.mtg.commander.service.DatabaseStatisticsService;
import com.mtg.commander.service.PreparedDeckService;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.DirectoryResourceAccessor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@EnabledIfEnvironmentVariable(named = "COMMANDER_TEST_DATABASE_URL", matches = "jdbc:postgresql:.*")
@SpringBootTest
@AutoConfigureMockMvc
class PlayerGameStateIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired CardRepository cards;
    @Autowired PreparedDeckRepository decks;
    @Autowired DatabaseStatisticsService statistics;
    @Autowired PreparedDeckService preparedDeckService;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) throws Exception {
        String url = System.getenv("COMMANDER_TEST_DATABASE_URL");
        String user = System.getenv("COMMANDER_TEST_DATABASE_USER");
        String password = System.getenv("COMMANDER_TEST_DATABASE_PASSWORD");
        prepareLegacyDatabase(url, user, password);
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> user);
        registry.add("spring.datasource.password", () -> password);
        registry.add("spring.jpa.show-sql", () -> false);
    }

    private static void prepareLegacyDatabase(String url, String user, String password) throws Exception {
        Path root = Files.createTempDirectory("commander-legacy-migration");
        Path directory = root.resolve("db").resolve("changelog");
        Path changelog = directory.resolve("iteration.xml");
        try {
            Files.createDirectories(directory);
            String xml;
            try (InputStream input = PlayerGameStateIntegrationTest.class.getClassLoader()
                    .getResourceAsStream("db/changelog/iteration.xml")) {
                if (input == null) {
                    throw new IllegalStateException("Liquibase changelog is missing");
                }
                xml = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }
            int migration = xml.indexOf("<changeSet id=\"separate-player-game-state\"");
            if (migration < 0) {
                throw new IllegalStateException("Player state migration is missing");
            }
            Files.writeString(changelog, xml.substring(0, migration) + "</databaseChangeLog>");
            try (Connection connection = DriverManager.getConnection(url, user, password);
                 Statement statement = connection.createStatement()) {
                try (ResultSet tables = statement.executeQuery(
                        "select count(*) from information_schema.tables where table_schema=current_schema()")) {
                    tables.next();
                    if (tables.getInt(1) != 0) {
                        throw new IllegalStateException("Integration tests require an empty disposable database.");
                    }
                }
                try (Liquibase liquibase = new Liquibase("db/changelog/iteration.xml",
                        new DirectoryResourceAccessor(root), new JdbcConnection(connection))) {
                    liquibase.update(new Contexts(), new LabelExpression());
                }
            }
            try (Connection connection = DriverManager.getConnection(url, user, password);
                 Statement sql = connection.createStatement()) {
                sql.execute("insert into game_sessions (id,slot_key,turn_number,current_phase,version,created_at,updated_at) "
                        + "values (42,'default',4,'MAIN',0,now(),now())");
                sql.execute("insert into game_players (id,game_session_id,player_id,name,life_points,poison_counters,human_player) "
                        + "values (101,42,1,'Alice',27,3,true),(102,42,2,'Bob',40,0,true),"
                        + "(103,42,3,'Carol',40,0,true),(104,42,4,'Dave',40,0,true)");
                sql.execute("insert into game_card_instances (id,owner_player_id,name,is_commander) values "
                        + "(201,101,'Commander',true),(202,101,'Creature',false),"
                        + "(203,101,'Equipment',false),(204,101,'Hand card',false)");
                sql.execute("insert into player_command_zone values (101,201,0)");
                sql.execute("insert into player_battlefield values (101,202,0),(101,203,1)");
                sql.execute("insert into player_hand values (101,204,0)");
                sql.execute("insert into game_card_attachments values (202,203)");
                sql.execute("insert into game_card_counters (card_instance_id,counter_type,counter_name,amount) "
                        + "values (202,'PLUS_ONE','+1/+1',2)");
                sql.execute("insert into player_commander_damage values (101,2,5)");
                sql.execute("insert into import_stats (import_date,cards_imported,unique_types_imported,"
                        + "status_message,imported_at) values (now(),12,3,'Import completed',now())");
                sql.execute("update game_players set commander_instance_id=201 where id=101");
                sql.execute("update game_sessions set current_player_id=101 where id=42");
                sql.execute("select setval(pg_get_serial_sequence('game_sessions','id'),42,true)");
                sql.execute("select setval(pg_get_serial_sequence('game_players','id'),104,true)");
                sql.execute("select setval(pg_get_serial_sequence('game_card_instances','id'),204,true)");
            }
            int rename = xml.indexOf("<changeSet id=\"rename-prepared-deck-card-quantity-to-amount\"");
            if (rename < 0) {
                throw new IllegalStateException("Deck card amount migration is missing");
            }
            Files.writeString(changelog, xml.substring(0, rename) + "</databaseChangeLog>");
            try (Connection connection = DriverManager.getConnection(url, user, password);
                 Liquibase liquibase = new Liquibase("db/changelog/iteration.xml",
                         new DirectoryResourceAccessor(root), new JdbcConnection(connection))) {
                liquibase.update(new Contexts(), new LabelExpression());
            }
            try (Connection connection = DriverManager.getConnection(url, user, password);
                 Statement sql = connection.createStatement()) {
                sql.execute("insert into cards (id,name) values (501,'Legacy deck card')");
                sql.execute("insert into prepared_decks (id,name) values (601,'Legacy deck')");
                sql.execute("insert into prepared_deck_cards (prepared_deck_id,card_id,quantity,is_commander) "
                        + "values (601,501,3,false)");
                sql.execute("select setval(pg_get_serial_sequence('cards','id'),501,true)");
                sql.execute("select setval(pg_get_serial_sequence('prepared_decks','id'),601,true)");
            }
        } finally {
            Files.deleteIfExists(changelog);
            Files.deleteIfExists(directory);
            Files.deleteIfExists(directory.getParent());
            Files.deleteIfExists(root);
        }
    }

    @Test
    @Transactional
    void migratesExistingDeckCardAmountAndPersistsUpdates() {
        PreparedDeck deck = decks.findById(601L).orElseThrow();
        assertThat(deck.getCardInDeck()).hasSize(1);
        DeckCard card = deck.getCardInDeck().iterator().next();
        assertThat(card.getAmount()).isEqualTo(3);
        assertThat(deck.getCards()).hasSize(3).containsOnly(card.getCard());
        card.setAmount(5);
        decks.flush();
        assertThat(jdbc.queryForObject("select amount from prepared_deck_cards where prepared_deck_id = 601",
                Integer.class)).isEqualTo(5);
    }

    @Test
    @Transactional
    void savesAndLoadsSplitTokenStacksAsIndividualCards() throws Exception {
        ObjectNode game = (ObjectNode) request(post("/api/game/default/snapshots/token-stack-test"), 200);
        ArrayNode battlefield = (ArrayNode) game.path("players").get(0).path("battlefield");
        for (int i = 0; i < 5; i++) {
            ObjectNode token = battlefield.addObject();
            token.put("name", "Blue Spirit");
            token.put("text", "Flying");
            token.put("typeLine", "Creature Spirit");
            token.put("power", "1");
            token.put("toughness", "1");
            token.put("isToken", true);
            token.put("temporaryToken", true);
            token.put("tapped", i < 3);
            token.putArray("colour").add("Blue");
            ArrayNode counters = token.putArray("counters");
            if (i < 3) {
                counters.addObject().put("type", "+1/+1").put("name", "+1/+1").put("amount", 2);
            }
        }
        request(put("/api/game/token-stack-test").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(game)), 200);
        JsonNode reloaded = request(get("/api/game/token-stack-test"), 200);
        List<JsonNode> tokens = new java.util.ArrayList<>();
        reloaded.path("players").get(0).path("battlefield").forEach(card -> {
            if ("Blue Spirit".equals(card.path("name").asText())) tokens.add(card);
        });
        assertThat(tokens).hasSize(5);
        assertThat(tokens.stream().map(card -> card.path("gameInstanceId").asLong()).distinct()).hasSize(5);
        assertThat(tokens.stream().filter(card -> card.path("tapped").asBoolean()
                && card.path("counters").get(0).path("amount").asInt() == 2)).hasSize(3);
        assertThat(tokens).allSatisfy(token -> {
            assertThat(token.path("temporaryToken").asBoolean()).isTrue();
            assertThat(token.path("text").asText()).isEqualTo("Flying");
            assertThat(token.path("colour").get(0).asText()).isEqualTo("Blue");
        });
        JsonNode stacks = request(get("/api/ai/v1/game/battlefield/token-stacks"), 200)
                .get(0).path("stacks");
        assertThat(stacks).hasSize(2);
        assertThat(stacks.get(0).path("quantity").asInt()).isEqualTo(3);
        assertThat(stacks.get(1).path("quantity").asInt()).isEqualTo(2);
    }

    @Test
    void importsMultipartDeckAndRejectsIncompleteDecks() throws Exception {
        cards.saveAndFlush(new Card("Legacy deck card"));
        cards.saveAndFlush(new Card("Another catalog card"));
        Card doubleFaced = cards.saveAndFlush(new Card("Front face // Back face"));
        String text = "About\nName Test deck\n\nCommander\n1 Legacy deck card\n"
                + "\nDeck\n3 Legacy deck card\n2 Another catalog card\n1 Front face\nSideboard\n1 Unknown card\n";
        MockMultipartFile file = new MockMultipartFile("file", "deck.txt", "text/plain",
                text.getBytes(StandardCharsets.UTF_8));
        MockHttpServletResponse response = mvc.perform(multipart("/api/import/deck").file(file)
                .header("Origin", "http://localhost:4201"))
                .andExpect(status().isOk()).andReturn().getResponse();
        assertThat(response.getHeader("Access-Control-Allow-Origin")).isEqualTo("http://localhost:4201");
        Long deckId = jdbc.queryForObject("select id from prepared_decks where name = 'Test deck'", Long.class);
        assertThat(jdbc.queryForObject("select count(*) from prepared_deck_cards where prepared_deck_id = ?",
                Long.class, deckId)).isEqualTo(4);
        assertThat(jdbc.queryForObject("select card_id from prepared_deck_cards "
                        + "where prepared_deck_id = ? and is_commander", Long.class, deckId)).isEqualTo(501);
        assertThat(jdbc.queryForObject("select sum(amount) from prepared_deck_cards where prepared_deck_id = ?",
                Long.class, deckId)).isEqualTo(7);
        assertThat(jdbc.queryForObject("select count(*) from prepared_deck_cards "
                        + "where prepared_deck_id = ? and card_id = ?", Long.class, deckId, doubleFaced.getId()))
                .isEqualTo(1);
        JsonNode importStats = request(get("/api/import/statistics").param("deckImport", "true"), 200);
        assertThat(importStats.path("cardsImported").asInt()).isEqualTo(7);
        assertThat(request(get("/api/database/overview"), 200).path("cardCount").asLong()).isGreaterThanOrEqualTo(4);
        long count = jdbc.queryForObject("select count(*) from prepared_decks", Long.class);
        MockMultipartFile missing = new MockMultipartFile("file", "bad.txt", "text/plain",
                "Name Bad deck\nDeck\n1 Legacy deck card\n1 Missing card\n".getBytes(StandardCharsets.UTF_8));
        MockHttpServletResponse result = mvc.perform(multipart("/api/import/deck").file(missing))
                .andExpect(status().isBadRequest()).andReturn().getResponse();
        assertThat(result.getContentAsString()).contains("Missing card");
        for (String invalid : new String[] {
                "", "Name Bad deck\nDeck\n0 Legacy deck card\n",
                "Name Bad deck\nCommander\nDeck\n1 Legacy deck card\n"
        }) {
            MockMultipartFile invalidFile = new MockMultipartFile("file", "bad.txt", "text/plain",
                    invalid.getBytes(StandardCharsets.UTF_8));
            mvc.perform(multipart("/api/import/deck").file(invalidFile)).andExpect(status().isBadRequest());
        }
        assertThat(jdbc.queryForObject("select count(*) from prepared_decks", Long.class)).isEqualTo(count);
        mvc.perform(post("/api/import/cards").param("testOnly", "true"))
                .andExpect(status().isBadRequest());
        jdbc.update("delete from import_stats where id = ?", importStats.path("id").asLong());
    }

    @Test
    void createsProtectedStartingTemplateAndPreservesLegacySave() throws Exception {
        importDefaultDeckFixtures();
        jdbc.update("update game_sessions set session_title = 'Saved game' where slot_key = 'default'");
        jdbc.update("update game_sessions set session_title = '   ' where slot_key = 'last_saved'");
        JsonNode slots = request(get("/api/game/slots"), 200);
        JsonNode templateSlot = null;
        for (JsonNode slot : slots) {
            if (slot.path("defaultTemplate").asBoolean()) {
                assertThat(templateSlot).isNull();
                templateSlot = slot;
            } else if (slot.path("slotKey").asText().equals("default")) {
                assertThat(slot.path("id").asLong()).isEqualTo(42);
                assertThat(slot.path("sessionTitle").asText()).isEqualTo("Saved game");
            } else if (slot.path("slotKey").asText().equals("last_saved")) {
                assertThat(slot.path("sessionTitle").asText()).isEqualTo("   ");
            }
        }
        assertThat(templateSlot).isNotNull();
        String templateKey = templateSlot.path("slotKey").asText();
        JsonNode template = request(get("/api/game/{slot}", templateKey), 200);
        assertThat(template.path("players")).hasSize(4);
        int[] remaining = {70, 64, 73, 78};
        String[] commanders = {"Serah Farron", "Y'shtola, Night's Blessed",
                "Tippy-Toe, Terrific Partner", "Ghalta, Primal Hunger"};
        for (int i = 0; i < 4; i++) {
            JsonNode seat = template.path("players").get(i);
            assertThat(seat.path("lifePoints").asInt()).isEqualTo(40);
            assertThat(seat.path("hand")).hasSize(7);
            assertThat(seat.path("deck")).hasSize(remaining[i]);
            assertThat(seat.path("battlefield")).isEmpty();
            assertThat(seat.path("graveyard")).isEmpty();
            assertThat(seat.path("lands")).isEmpty();
            assertThat(seat.path("exiled")).isEmpty();
            assertThat(seat.path("commandZone")).hasSize(1);
            assertThat(seat.path("commander").path("name").asText()).isEqualTo(commanders[i]);
        }
        JsonNode serah = template.path("players").get(0);
        assertThat(countCards(serah, "Plains")).isEqualTo(14);
        assertThat(countCards(serah, "Forest")).isEqualTo(9);
        Set<Long> instances = new HashSet<>();
        for (String zone : List.of("deck", "hand")) {
            for (JsonNode card : serah.path(zone)) {
                assertThat(card.path("gameInstanceId").asLong()).isPositive();
                assertThat(instances.add(card.path("gameInstanceId").asLong())).isTrue();
            }
        }
        assertThat(instances).hasSize(77);
        assertThat(countCards(template.path("players").get(2), "Tippy-Toe, Terrific Partner")).isZero();
        JsonNode reloadedTemplate = request(get("/api/game/{slot}", templateKey), 200);
        assertThat(reloadedTemplate.path("players").get(0).path("hand")).hasSize(7);
        assertThat(jdbc.queryForObject("select count(*) from player_hand ph join player_game_states p "
                + "on ph.player_state_id=p.id join game_sessions g on p.game_session_id=g.id "
                + "where g.slot_key=?", Long.class, templateKey)).isZero();
        request(put("/api/game/{slot}", templateKey).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(template)), 409);
        JsonNode templatePlayer = request(get("/api/game/{slot}/player-states", templateKey), 200).get(0);
        request(put("/api/game/player-states/{id}", templatePlayer.path("id").asLong())
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsBytes(templatePlayer)), 409);
        JsonNode copy = request(post("/api/game/{source}/snapshots/{target}", templateKey, "new-game"), 200);
        assertThat(copy.path("players").get(0).path("hand")).hasSize(7);
        assertThat(copy.path("players").get(0).path("deck")).hasSize(70);
        assertThat(request(get("/api/game/new-game"), 200).path("players").get(0).path("hand"))
                .isEqualTo(copy.path("players").get(0).path("hand"));
        ((ObjectNode) copy.path("players").get(0)).put("lifePoints", 17);
        request(put("/api/game/new-game").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(copy)), 200);
        assertThat(request(get("/api/game/{slot}", templateKey), 200)
                .path("players").get(0).path("lifePoints").asInt()).isEqualTo(40);
        assertThat(request(get("/api/game/default"), 200).path("players").get(0).path("lifePoints").asInt())
                .isEqualTo(27);
    }

    private void importDefaultDeckFixtures() throws Exception {
        Path directory = Path.of("..", "import decklists");
        for (String filename : List.of("serah decklist.txt", "yshtola deck.txt",
                "squirrel deck list.txt", "trample dinosauers decklist .txt")) {
            Path file = directory.resolve(filename);
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                line = line.trim();
                if (line.startsWith("Sideboard")) {
                    break;
                }
                int separator = line.indexOf(' ');
                if (separator > 0 && line.substring(0, separator).matches("\\d+")) {
                    String name = line.substring(separator + 1).trim();
                    if (cards.findFirstByNameOrderByIdAsc(name).isEmpty()) {
                        cards.save(new Card(name));
                    }
                }
            }
            try (InputStream input = Files.newInputStream(file)) {
                preparedDeckService.importPreparedDeck(input);
            }
        }
    }

    private static long countCards(JsonNode player, String name) {
        long count = 0;
        for (String zone : List.of("deck", "hand")) {
            for (JsonNode card : player.path(zone)) {
                if (name.equals(card.path("name").asText())) {
                    count++;
                }
            }
        }
        return count;
    }

    @Test
    void legacySaveRemainsLoadableAndEditableViaSnapshot() throws Exception {
        JsonNode original = request(get("/api/game/default"), 200);
        assertThat(original.path("players").get(0).path("name").asText()).isEqualTo("Alice");
        assertThat(original.path("players").get(0).path("lifePoints").asInt()).isEqualTo(27);
        JsonNode copy = request(post("/api/game/default/snapshots/legacy-check"), 200);
        assertThat(copy.path("players").get(0).path("battlefield").get(0).path("attached").get(0)
                .path("name").asText()).isEqualTo("Equipment");
        ((ObjectNode) copy.path("players").get(0)).put("lifePoints", 19);
        request(put("/api/game/legacy-check").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(copy)), 200);
        assertThat(request(get("/api/game/legacy-check"), 200).path("players").get(0).path("lifePoints").asInt())
                .isEqualTo(19);
        assertThat(request(get("/api/game/default"), 200).path("players").get(0).path("lifePoints").asInt())
                .isEqualTo(27);
    }

    @Test
    void migratesExistingGamesAndKeepsSnapshotsIndependent() throws Exception {
        assertThat(statistics.getLastImportStats(false).getCardsImported()).isEqualTo(12);
        assertThat(statistics.getLastImportStats(true).getStatusMessage()).isEqualTo("never");
        statistics.saveImportStats(LocalDateTime.now(), 7, 0, true);
        assertThat(request(get("/api/import/statistics").param("deckImport", "true"), 200)
                .path("cardsImported").asInt()).isEqualTo(7);
        assertThat(request(get("/api/import/statistics"), 200).path("cardsImported").asInt()).isEqualTo(12);
        mvc.perform(multipart("/api/import/deck").file(new MockMultipartFile("file", "deck.txt",
                "text/plain", "test".getBytes(StandardCharsets.UTF_8)))).andExpect(status().isBadRequest());
        JsonNode original = request(get("/api/game/default"), 200);
        assertThat(original.path("turnNumber").asInt()).isEqualTo(4);
        assertThat(original.path("currentPlayerId").asInt()).isEqualTo(1);
        JsonNode slotStates = request(get("/api/game/default/player-states"), 200);
        assertThat(slotStates.get(0).path("id").asLong()).isEqualTo(101);
        assertThat(slotStates.get(0).path("playerId").asLong()).isEqualTo(101);
        JsonNode player = original.path("players").get(0);
        assertThat(player.path("name").asText()).isEqualTo("Alice");
        assertThat(player.path("lifePoints").asInt()).isEqualTo(27);
        assertThat(player.path("poisonCounters").asInt()).isEqualTo(3);
        assertThat(player.path("commanderDamageByPlayerId").path("2").asInt()).isEqualTo(5);
        assertThat(player.path("battlefield").get(0).path("attached").get(0).path("name").asText())
                .isEqualTo("Equipment");
        assertThat(player.path("battlefield").get(0).path("counters").get(0).path("amount").asInt()).isEqualTo(2);

        JsonNode saved = request(post("/api/game/default/snapshots/match-one"), 200);
        assertThat(saved.path("players").get(0).path("lifePoints").asInt()).isEqualTo(27);
        assertThat(saved.path("players").get(0).path("battlefield").get(0).path("gameInstanceId").asLong())
                .isNotEqualTo(202);
        assertThat(saved.path("players").get(0).path("battlefield").get(0).path("attached").get(0)
                .path("gameInstanceId").asLong())
                .isEqualTo(saved.path("players").get(0).path("battlefield").get(1).path("gameInstanceId").asLong());
        assertThat(request(get("/api/game/player-states").param("playerId", "101"), 200)).hasSize(2);
        request(post("/api/game/default/snapshots/match-one"), 409);

        ((ObjectNode) saved.path("players").get(0)).put("lifePoints", 19).put("name", "Changed");
        ArrayNode battlefield = (ArrayNode) saved.path("players").get(0).path("battlefield");
        JsonNode first = battlefield.get(0);
        JsonNode second = battlefield.get(1);
        battlefield.set(0, second);
        battlefield.set(1, first);
        JsonNode updated = request(put("/api/game/match-one").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(saved)), 200);
        JsonNode reloaded = request(get("/api/game/match-one"), 200);
        assertThat(updated.path("version").asLong()).isEqualTo(reloaded.path("version").asLong());
        assertThat(reloaded.path("players").get(0).path("lifePoints").asInt()).isEqualTo(19);
        assertThat(reloaded.path("players").get(0).path("battlefield").get(0).path("name").asText())
                .isEqualTo("Equipment");
        assertThat(request(get("/api/game/default"), 200).path("players").get(0).path("name").asText())
                .isEqualTo("Alice");
        request(put("/api/game/match-one").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(saved)), 409);

        Card catalogCard = cards.save(new Card("Prepared card"));
        DeckCard deckCard = new DeckCard();
        deckCard.setCard(catalogCard);
        deckCard.setAmount(1);
        deckCard.setCommander(true);
        PreparedDeck deck = new PreparedDeck();
        deck.setName("Prepared deck");
        deck.setCardInDeck(List.of(deckCard));
        deck = decks.saveAndFlush(deck);
        assertThat(jdbc.queryForObject("select count(*) from prepared_deck_cards where prepared_deck_id=?",
                Long.class, deck.getId())).isEqualTo(1);

        JsonNode states = request(get("/api/game/player-states").param("playerId", "101"), 200);
        ObjectNode snapshotState = (ObjectNode) states.get(1);
        snapshotState.put("preparedDeckId", deck.getId());
        ((ObjectNode) snapshotState.path("player")).put("lifePoints", 14);
        long stateId = snapshotState.path("id").asLong();
        JsonNode singleUpdated = request(put("/api/game/player-states/{id}", stateId)
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsBytes(snapshotState)), 200);
        JsonNode singleReloaded = request(get("/api/game/player-states/{id}", stateId), 200);
        assertThat(singleReloaded.path("player").path("lifePoints").asInt()).isEqualTo(14);
        assertThat(singleReloaded.path("preparedDeckId").asLong()).isEqualTo(deck.getId());
        assertThat(singleUpdated.path("version").asLong()).isEqualTo(singleReloaded.path("version").asLong());
        request(put("/api/game/player-states/{id}", stateId).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(snapshotState)), 409);
        request(post("/api/game/match-one/snapshots/match-two"), 200);
        assertThat(request(get("/api/game/match-two/player-states"), 200).get(0).path("preparedDeckId").asLong())
                .isEqualTo(deck.getId());
        ObjectNode movedGame = (ObjectNode) request(get("/api/game/match-two"), 200);
        ArrayNode sourceHand = (ArrayNode) movedGame.path("players").get(0).path("hand");
        ArrayNode targetHand = (ArrayNode) movedGame.path("players").get(1).path("hand");
        targetHand.add(sourceHand.remove(0));
        JsonNode moved = request(put("/api/game/match-two").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(movedGame)), 200);
        assertThat(moved.path("players").get(0).path("hand")).isEmpty();
        assertThat(moved.path("players").get(1).path("hand").get(0).path("name").asText())
                .isEqualTo("Hand card");
        ((ArrayNode) moved.path("players").get(0).path("hand"))
                .add(moved.path("players").get(1).path("hand").get(0));
        request(put("/api/game/match-two").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(moved)), 400);
        assertThat(request(get("/api/game/match-two"), 200).path("players").get(1).path("hand")).hasSize(1);
        assertConcurrentSaveAndSnapshot();
        assertThat(request(get("/api/game/default"), 200).path("players").get(0).path("lifePoints").asInt())
                .isEqualTo(27);
    }

    private void assertConcurrentSaveAndSnapshot() throws Exception {
        byte[] game = mapper.writeValueAsBytes(request(get("/api/game/match-two"), 200));
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            CountDownLatch start = new CountDownLatch(1);
            Future<Integer> first = executor.submit(() -> {
                start.await();
                return mvc.perform(put("/api/game/match-two").contentType(MediaType.APPLICATION_JSON)
                        .content(game)).andReturn().getResponse().getStatus();
            });
            Future<Integer> second = executor.submit(() -> {
                start.await();
                return mvc.perform(put("/api/game/match-two").contentType(MediaType.APPLICATION_JSON)
                        .content(game)).andReturn().getResponse().getStatus();
            });
            start.countDown();
            assertThat(new int[]{first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(200, 409);

            CountDownLatch snapshotStart = new CountDownLatch(1);
            Future<Integer> snapshot1 = executor.submit(() -> {
                snapshotStart.await();
                return mvc.perform(post("/api/game/default/snapshots/concurrent"))
                        .andReturn().getResponse().getStatus();
            });
            Future<Integer> snapshot2 = executor.submit(() -> {
                snapshotStart.await();
                return mvc.perform(post("/api/game/default/snapshots/concurrent"))
                        .andReturn().getResponse().getStatus();
            });
            snapshotStart.countDown();
            assertThat(new int[]{snapshot1.get(30, TimeUnit.SECONDS), snapshot2.get(30, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(200, 409);
        } finally {
            executor.shutdownNow();
        }
    }

    private JsonNode request(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
            int expectedStatus) throws Exception {
        String body = mvc.perform(request).andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return body.isBlank() ? mapper.nullNode() : mapper.readTree(body);
    }
}
