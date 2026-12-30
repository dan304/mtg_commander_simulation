package com.mtg.commander.webapp;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessLeaseStatus;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.AiAdminQueueReply;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.DeckCard;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardCounter;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameMessageRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.PreparedDeckRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AutoSaveService;
import com.mtg.commander.service.AutoSaveSessionCopier;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.PlayerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.reset;

/**
 * Runs against H2 by default. Pass -Dautosave.db.url (plus .user and .password) to measure against
 * a disposable PostgreSQL copy of the real database instead; the tests write into that database.
 */
@SpringBootTest
class AutoSaveIntegrationTest {
    private static final Logger LOG = LoggerFactory.getLogger(AutoSaveIntegrationTest.class);
    private static final String EXTERNAL_DATABASE = System.getProperty("autosave.db.url");
    private static final String BROWSER = "browser";

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        boolean external = EXTERNAL_DATABASE != null;
        registry.add("spring.datasource.url", () -> external ? EXTERNAL_DATABASE
                : "jdbc:h2:mem:auto_save;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        registry.add("spring.datasource.driver-class-name",
                () -> external ? "org.postgresql.Driver" : "org.h2.Driver");
        registry.add("spring.datasource.username",
                () -> external ? System.getProperty("autosave.db.user") : "sa");
        registry.add("spring.datasource.password",
                () -> external ? System.getProperty("autosave.db.password") : "");
        registry.add("spring.jpa.properties.hibernate.dialect", () -> external
                ? "org.hibernate.dialect.PostgreSQLDialect" : "org.hibernate.dialect.H2Dialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> external ? "none" : "create-drop");
        registry.add("spring.liquibase.enabled", () -> external);
    }

    @Autowired AutoSaveService autoSave;
    @MockitoSpyBean AutoSaveSessionCopier copier;
    @Autowired PlayerService players;
    @Autowired GameStateService states;
    @Autowired ActiveGameService activeGames;
    @Autowired GameSessionRepository games;
    @Autowired CardRepository cards;
    @Autowired PreparedDeckRepository decks;
    @Autowired GameActionRepository actions;
    @Autowired GameMessageRepository messages;
    @Autowired DecisionQueueRepository decisions;
    @Autowired AccessRequestRepository requests;
    @Autowired AccessLeaseRepository leases;
    @Autowired AiAdminQueueItemRepository queue;
    @Autowired AiAdminQueueReplyRepository replies;
    @Autowired TransactionTemplate transaction;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        reset(copier);
        jdbc.update("DELETE FROM auto_save_heartbeats");
    }

    @Test
    void aLoadedAutoSaveResumesInAWorkingCopyThatOverwritesTheSameSlot() {
        long sourceId = fullBoardGame();
        autoSave.heartbeat(BROWSER, null);
        String slot = autoSave.saveActiveGame().orElseThrow();

        String playSlot = autoSave.restore(slot);
        states.load(playSlot);

        assertThat(playSlot).isEqualTo("play-" + sourceId);
        GameSession resumed = games.findBySlotKey(playSlot).orElseThrow();
        assertThat(resumed.isActiveGame()).isTrue();
        assertThat(resumed.getSessionTitle()).isEqualTo("Performance (resumed)");
        jdbc.update("UPDATE player_game_states SET life_points = 3 WHERE game_session_id = ?", resumed.getId());

        assertThat(autoSave.saveActiveGame()).contains(slot);

        GameSession auto = games.findBySlotKey(slot).orElseThrow();
        assertThat(auto.getSessionTitle()).isEqualTo("Performance-auto");
        assertThat(auto.isActiveGame()).isFalse();
        assertThat(life(auto.getId(), 1)).isEqualTo(3);
        assertThat(games.findBySlotKey("auto-" + resumed.getId())).isEmpty();
        GameSession running = games.findByActiveGameTrue().orElseThrow();
        assertThat(running.getId()).isEqualTo(resumed.getId());
        assertThat(running.getVersion()).isEqualTo(resumed.getVersion());
        assertThat(count("game_card_counters", running.getId())).isEqualTo(80);
        assertThat(count("decision_queue", running.getId())).isEqualTo(1);

        assertThat(autoSave.restore(slot)).isEqualTo(playSlot);
        assertThat(games.findBySlotKey(playSlot).orElseThrow().getId()).isEqualTo(resumed.getId());
        assertThat(life(resumed.getId(), 1)).isEqualTo(3);
        assertThat(autoSave.delete(playSlot)).isFalse();
        assertThat(autoSave.delete(slot)).isTrue();
        assertThat(games.findBySlotKey(slot)).isEmpty();
        assertThat(count("game_card_instances", auto.getId())).isZero();
        assertThat(games.findBySlotKey(playSlot)).isPresent();
    }

    @Test
    void onlyOneBrowserAtATimeHasAutoSaveOn() {
        autoSave.heartbeat(BROWSER, null);

        assertThatThrownBy(() -> autoSave.heartbeat("other", null)).isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("another browser");
        autoSave.stop("other");
        assertThatThrownBy(() -> autoSave.heartbeat("other", null)).isInstanceOf(ResponseStatusException.class);

        jdbc.update("UPDATE auto_save_heartbeats SET seen_at = ?",
                Timestamp.from(Instant.now().minusSeconds(600)));
        autoSave.heartbeat("other", null);
        assertThatThrownBy(() -> autoSave.heartbeat(BROWSER, null)).isInstanceOf(ResponseStatusException.class);
        autoSave.stop("other");
        autoSave.heartbeat(BROWSER, null);
    }

    @Test
    void performanceWithFourFullBoards() {
        long sourceId = fullBoardGame();
        autoSave.heartbeat(BROWSER, null);

        long firstStart = System.nanoTime();
        String slot = autoSave.saveActiveGame().orElseThrow();
        long firstMillis = (System.nanoTime() - firstStart) / 1_000_000;
        long overwriteStart = System.nanoTime();
        assertThat(autoSave.saveActiveGame()).contains(slot);
        long overwriteMillis = (System.nanoTime() - overwriteStart) / 1_000_000;
        LOG.info("AUTO SAVE PERFORMANCE: first save {} ms, overwriting save {} ms ({} cards, {} counters).",
                firstMillis, overwriteMillis, count("game_card_instances", sourceId),
                count("game_card_counters", sourceId));

        GameSession copy = games.findBySlotKey(slot).orElseThrow();
        assertThat(slot).isEqualTo("auto-" + sourceId);
        assertThat(copy.getSessionTitle()).isEqualTo("Performance-auto");
        assertThat(copy.isActiveGame()).isFalse();
        assertThat(games.findByActiveGameTrue().orElseThrow().getId()).isEqualTo(sourceId);
        for (String table : List.of("player_game_states", "game_card_instances", "game_card_counters",
                "game_messages", "decision_queue")) {
            assertThat(count(table, copy.getId())).as(table).isEqualTo(count(table, sourceId));
        }
        assertThat(count("game_card_counters", copy.getId())).isEqualTo(80);
        assertThat(count("game_messages", copy.getId())).isEqualTo(16);
        assertThat(count("decision_queue", copy.getId())).isEqualTo(1);
        transaction.executeWithoutResult(status -> {
            for (PlayerGameState player : games.findById(copy.getId()).orElseThrow().getPlayers()) {
                assertThat(player.getBattlefield()).hasSize(20)
                        .allSatisfy(card -> assertThat(card.getCounters()).singleElement()
                                .extracting(GameCardCounter::getName).isEqualTo("+1/+1"));
                assertThat(player.getLands()).hasSize(10);
                assertThat(player.getExiled()).hasSize(10);
                assertThat(player.getHand()).hasSize(7);
                assertThat(player.getLifePoints()).isEqualTo(30 + player.getPlayerId());
                assertThat(player.getCommanderDamageByPlayerId()).containsEntry(player.getPlayerId() % 4 + 1, 5);
                assertThat(player.getCommander()).isIn(player.getCommandZone());
            }
        });
    }

    @Test
    void pendingWorkDoesNotBlockAndPointsAtTheCopiedRecords() {
        long sourceId = fullBoardGame();
        List<Long> library = ids(sourceId, "player_deck", 1);
        AccessRequest request = new AccessRequest();
        request.setGameSessionId(sourceId);
        request.setRequesterSeat(2);
        request.setTargetSeat(1);
        request.setScope(AccessScope.LIBRARY_TOP_N);
        request.setSourceCardName("Spy");
        request.setReason("Look at the top card");
        request.setRequestedAmount(2);
        request.setTurnNumber(3);
        request.setCreatedAt(Instant.now());
        request.setExpiresAt(Instant.now().plusSeconds(600));
        requests.save(request);
        AccessLease lease = new AccessLease();
        lease.setRequestId(request.getId());
        lease.setGameSessionId(sourceId);
        lease.setRequesterSeat(2);
        lease.setTargetSeat(1);
        lease.setScope(AccessScope.LIBRARY_TOP_N);
        lease.setMaxAmount(2);
        lease.setStatus(AccessLeaseStatus.ACTIVE);
        lease.setLibraryPreview(library.get(0) + "," + library.get(1));
        lease.setCreatedAt(Instant.now());
        lease.setExpiresAt(Instant.now().plusSeconds(600));
        lease.setApprovedBy("admin");
        leases.save(lease);
        GameMessage prompt = message(sourceId, GameMessage.Participant.ADMIN, GameMessage.Participant.PLAYER_1, null);
        GameMessage answer = message(sourceId, GameMessage.Participant.PLAYER_1, GameMessage.Participant.ADMIN,
                prompt.getId());
        AiAdminQueueItem item = new AiAdminQueueItem();
        item.setGameSessionId(sourceId);
        item.setSenderSeat(2);
        item.setKind("ACCESS_REQUEST");
        item.setAccessRequestId(request.getId());
        item.setStatus(AiAdminQueueItem.STATUS_PENDING);
        item.setCreatedAt(Instant.now());
        queue.save(item);
        AiAdminQueueReply reply = new AiAdminQueueReply();
        reply.setQueueItemId(item.getId());
        reply.setRecipientSeats(List.of(2));
        reply.setMessage("Waiting");
        reply.setCreatedAt(Instant.now());
        replies.save(reply);
        GameAction action = new GameAction();
        action.setGameSessionId(sourceId);
        action.setPlayerSeat(1);
        action.setType(GameAction.Type.SCRY);
        action.setState(GameAction.State.LEASED);
        action.setAmount(2);
        action.setPreviewIds(library.get(0) + "," + library.get(1));
        action.setLeaseId(lease.getId());
        action.setLeaseUse(1);
        action.setGameMessageId(prompt.getId());
        action.setResponseMessageId(answer.getId());
        action.setCreatedAt(Instant.now());
        actions.save(action);
        DecisionQueueItem decision = decision(sourceId);
        decision.setActionPayload("{\"action\":\"ADD_COUNTERS\",\"cardInstanceId\":" + library.get(0) + "}");
        decisions.save(decision);
        autoSave.heartbeat(BROWSER, null);

        autoSave.saveActiveGame().orElseThrow();
        String slot = autoSave.saveActiveGame().orElseThrow();

        long targetId = games.findBySlotKey(slot).orElseThrow().getId();
        List<Long> copiedLibrary = ids(targetId, "player_deck", 1);
        AccessRequest copiedRequest = requests.findByGameSessionIdOrderByCreatedAtDesc(targetId).get(0);
        AccessLease copiedLease = leases.findByGameSessionIdOrderByCreatedAtDesc(targetId).get(0);
        assertThat(copiedLease.getRequestId()).isEqualTo(copiedRequest.getId());
        assertThat(copiedLease.getLibraryPreview()).isEqualTo(copiedLibrary.get(0) + "," + copiedLibrary.get(1));
        GameAction copiedAction = actions.findByGameSessionIdOrderByIdAsc(targetId).get(0);
        assertThat(copiedAction.getPreviewIds()).isEqualTo(copiedLibrary.get(0) + "," + copiedLibrary.get(1));
        assertThat(copiedAction.getLeaseId()).isEqualTo(copiedLease.getId());
        List<GameMessage> copiedMessages = messages.findByGameSessionIdOrderByIdAsc(targetId);
        GameMessage copiedAnswer = copiedMessages.stream().filter(entry -> entry.getParentId() != null)
                .findFirst().orElseThrow();
        assertThat(copiedAction.getResponseMessageId()).isEqualTo(copiedAnswer.getId());
        assertThat(copiedAction.getGameMessageId()).isEqualTo(copiedAnswer.getParentId());
        AiAdminQueueItem copiedItem = queue.findByGameSessionIdOrderByIdDesc(targetId).get(0);
        assertThat(copiedItem.getAccessRequestId()).isEqualTo(copiedRequest.getId());
        assertThat(count("ai_admin_queue_items", targetId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ai_admin_queue_replies WHERE queue_item_id = ?",
                Integer.class, copiedItem.getId())).isEqualTo(1);
        assertThat(decisions.findByGameSessionIdAndStatusOrderByCreatedAtAsc(targetId,
                DecisionQueueItem.STATUS_PENDING)).extracting(DecisionQueueItem::getActionPayload)
                .contains("{\"action\":\"ADD_COUNTERS\",\"cardInstanceId\":" + copiedLibrary.get(0) + "}");
    }

    @Test
    void unsavedBrowserMovesGoOnlyIntoTheAutoSlot() {
        long sourceId = fullBoardGame();
        GameSession source = games.findById(sourceId).orElseThrow();
        GameStateDto state = states.load(source.getSlotKey());
        GameStateDto.PlayerStateDto first = state.players().get(0);
        List<GameStateDto.CardInstanceDto> hand = new ArrayList<>(first.hand());
        List<GameStateDto.CardInstanceDto> battlefield = new ArrayList<>(first.battlefield());
        battlefield.add(hand.remove(0));
        List<GameStateDto.PlayerStateDto> moved = new ArrayList<>(state.players());
        moved.set(0, new GameStateDto.PlayerStateDto(first.playerId(), first.name(), 12, first.poisonCounters(),
                first.humanPlayer(), first.commanderDamageByPlayerId(), first.commander(), first.deck(), hand,
                first.graveyard(), battlefield, first.exiled(), first.lands(), first.commandZone()));
        autoSave.heartbeat(BROWSER, new GameStateDto(state.slotKey(), state.turnNumber(), state.currentPhase(),
                state.currentPlayerId(), state.version(), moved, state.rules(), state.interactionKey()));

        String slot = autoSave.saveActiveGame().orElseThrow();

        long targetId = games.findBySlotKey(slot).orElseThrow().getId();
        assertThat(ids(targetId, "player_battlefield", 1)).hasSize(21);
        assertThat(ids(targetId, "player_hand", 1)).hasSize(6);
        assertThat(life(targetId, 1)).isEqualTo(12);
        assertThat(ids(sourceId, "player_battlefield", 1)).hasSize(20);
        assertThat(life(sourceId, 1)).isEqualTo(31);
        assertThat(games.findById(sourceId).orElseThrow().getVersion()).isEqualTo(state.version());
        assertThat(games.findByActiveGameTrue().orElseThrow().getId()).isEqualTo(sourceId);
    }

    @Test
    void aFailedSaveKeepsThePreviousAutoSaveAndTheNextRunSucceeds() {
        long sourceId = fullBoardGame();
        autoSave.heartbeat(BROWSER, null);
        String slot = autoSave.saveActiveGame().orElseThrow();
        jdbc.update("UPDATE player_game_states SET life_points = 1 WHERE game_session_id = ?", sourceId);
        doAnswer(invocation -> {
            invocation.callRealMethod();
            throw new IllegalStateException("simulated failure");
        }).when(copier).copy(anyLong());

        assertThat(autoSave.saveActiveGame()).isEmpty();
        long targetId = games.findBySlotKey(slot).orElseThrow().getId();
        assertThat(life(targetId, 1)).isEqualTo(31);

        reset(copier);
        assertThat(autoSave.saveActiveGame()).contains(slot);
        assertThat(life(targetId, 1)).isEqualTo(1);
    }

    @Test
    void savesOnlyWhileABrowserHasAutoSaveOnAndTheScheduledRunUsesShedLock() {
        jdbc.execute("CREATE TABLE IF NOT EXISTS shedlock (name VARCHAR(64) PRIMARY KEY, lock_until TIMESTAMP "
                + "NOT NULL, locked_at TIMESTAMP NOT NULL, locked_by VARCHAR(255) NOT NULL)");
        jdbc.update("DELETE FROM shedlock");
        long sourceId = fullBoardGame();
        autoSave.run();
        assertThat(games.findBySlotKey("auto-" + sourceId)).isEmpty();
        autoSave.heartbeat(BROWSER, null);
        autoSave.stop(BROWSER);
        assertThat(autoSave.saveActiveGame()).isEmpty();

        autoSave.heartbeat(BROWSER, null);
        autoSave.run();

        assertThat(games.findBySlotKey("auto-" + sourceId)).isPresent();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM shedlock WHERE name = 'autoSaveActiveGame'",
                Integer.class)).isEqualTo(1);
    }

    private long fullBoardGame() {
        List<PreparedDeck> prepared = fourDecks();
        return transaction.execute(status -> {
            GameSession game = players.createSaveSlot("Performance");
            game.setTurnNumber(3);
            games.saveAndFlush(game);
            for (PlayerGameState player : game.getPlayers()) {
                player.setCommander(null);
                List<List<GameCardInstance>> zones = List.of(player.getDeck(), player.getHand(),
                        player.getGraveyard(), player.getBattlefield(), player.getExiled(), player.getLands(),
                        player.getCommandZone());
                zones.forEach(List::clear);
                PreparedDeck deck = decks.findById(prepared.get(player.getPlayerId() - 1).getId()).orElseThrow();
                player.setPreparedDeck(deck);
                player.setLifePoints(30 + player.getPlayerId());
                player.getCommanderDamageByPlayerId().put(player.getPlayerId() % 4 + 1, 5);
                List<Card> catalog = deck.getCards();
                int next = 0;
                next = fill(player, player.getCommandZone(), catalog, next, 1);
                next = fill(player, player.getBattlefield(), catalog, next, 20);
                next = fill(player, player.getLands(), catalog, next, 10);
                next = fill(player, player.getExiled(), catalog, next, 10);
                next = fill(player, player.getHand(), catalog, next, 7);
                fill(player, player.getDeck(), catalog, next, 52);
                for (GameCardInstance card : player.getBattlefield()) {
                    card.getCounters().add(new GameCardCounter(card, "PLUS_ONE_PLUS_ONE", "+1/+1", 1));
                }
                player.getCommandZone().get(0).setCommander(true);
                player.setCommander(player.getCommandZone().get(0));
            }
            game.setCurrentPlayer(game.getPlayers().get(0));
            games.saveAndFlush(game);
            activeGames.activate(game);
            for (int seat = 1; seat <= 4; seat++) {
                for (int index = 1; index <= 4; index++) {
                    message(game.getId(), GameMessage.Participant.valueOf("PLAYER_" + seat),
                            GameMessage.Participant.ADMIN, null);
                }
            }
            decisions.save(decision(game.getId()));
            return game.getId();
        });
    }

    private static int fill(PlayerGameState owner, List<GameCardInstance> zone, List<Card> catalog, int next,
            int amount) {
        for (int index = 0; index < amount; index++) {
            Card card = catalog.get((next + index) % catalog.size());
            GameCardInstance instance = new GameCardInstance();
            instance.setOwner(owner);
            instance.setCatalogCard(card);
            instance.setName(card.getName());
            instance.setText(card.getText());
            zone.add(instance);
        }
        return next + amount;
    }

    /** Uses the decks already in the database, or creates four when there are fewer. */
    private List<PreparedDeck> fourDecks() {
        List<PreparedDeck> existing = transaction.execute(status -> decks.findAll().stream()
                .filter(deck -> !deck.getCardInDeck().isEmpty()).limit(4).toList());
        if (existing.size() == 4) {
            return existing;
        }
        return transaction.execute(status -> {
            List<PreparedDeck> created = new ArrayList<>();
            for (int number = 1; number <= 4; number++) {
                PreparedDeck deck = new PreparedDeck();
                deck.setName("Performance deck " + number + " " + UUID.randomUUID());
                for (int index = 1; index <= 25; index++) {
                    Card card = new Card("Card " + number + "-" + index);
                    card.setText("Rules text of card " + index);
                    DeckCard entry = new DeckCard();
                    entry.setCard(cards.save(card));
                    entry.setAmount(4);
                    deck.addCard(entry);
                }
                created.add(decks.save(deck));
            }
            return created;
        });
    }

    private GameMessage message(long sessionId, GameMessage.Participant sender, GameMessage.Participant recipient,
            Long parentId) {
        GameMessage message = new GameMessage();
        message.setGameSessionId(sessionId);
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setText("Test message from " + sender);
        message.setSentAt(Instant.now());
        message.setStatus(GameMessage.Status.PENDING);
        message.setParentId(parentId);
        return messages.save(message);
    }

    private static DecisionQueueItem decision(long sessionId) {
        DecisionQueueItem decision = new DecisionQueueItem();
        decision.setGameSessionId(sessionId);
        decision.setPlayerSeat(1);
        decision.setDecisionType(DecisionQueueItem.TYPE_ADMIN_REQUEST);
        decision.setDecisionReason("Do you want to respond?");
        return decision;
    }

    private int count(String table, long sessionId) {
        Map<String, String> byOwner = Map.of(
                "game_card_instances", "owner_state_id IN (SELECT id FROM player_game_states WHERE game_session_id = ?)",
                "game_card_counters", "card_instance_id IN (SELECT c.id FROM game_card_instances c JOIN "
                        + "player_game_states p ON c.owner_state_id = p.id WHERE p.game_session_id = ?)");
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE "
                + byOwner.getOrDefault(table, "game_session_id = ?"), Integer.class, sessionId);
    }

    private int life(long sessionId, int seat) {
        return jdbc.queryForObject("SELECT life_points FROM player_game_states WHERE game_session_id = ? "
                + "AND seat = ?", Integer.class, sessionId, seat);
    }

    private List<Long> ids(long sessionId, String zone, int seat) {
        return jdbc.queryForList("SELECT z.card_instance_id FROM " + zone + " z JOIN player_game_states p "
                + "ON z.player_state_id = p.id WHERE p.game_session_id = ? AND p.seat = ? ORDER BY z.position",
                Long.class, sessionId, seat);
    }
}
