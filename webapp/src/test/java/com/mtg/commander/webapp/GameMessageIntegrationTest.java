package com.mtg.commander.webapp;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameMessageRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AiConversationHistoryService;
import com.mtg.commander.service.ContextAssemblyService;
import com.mtg.commander.service.GameMessageService;
import com.mtg.commander.service.GameMessageAiWorker;
import com.mtg.commander.service.GameSnapshotService;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.PlayerService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.admin.password=message-test-password",
        "spring.datasource.url=jdbc:h2:mem:game-message;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
class GameMessageIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired GameSessionRepository games;
    @Autowired ActiveGameService activeGames;
    @Autowired PlayerSeatService seats;
    @Autowired PlayerService players;
    @Autowired GameStateService states;
    @Autowired GameSnapshotService snapshots;
    @Autowired GameMessageService messages;
    @Autowired GameMessageRepository messageRepository;
    @Autowired AiConversationHistoryService conversationHistory;
    @Autowired ContextAssemblyService context;
    @MockBean GameMessageAiWorker aiWorker;

    @Test
    void persistsMessagesAndEnforcesSeatAndAdminBoundaries() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("message-test");
        for (int seat : new int[]{2, 3}) {
            Player player = new Player();
            player.setName("Player " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName(player.getName());
            state.setGameSession(game);
            game.getPlayers().add(state);
        }
        game = games.saveAndFlush(game);
        activeGames.activate(game);
        seats.setHuman(2, false);
        seats.setHuman(3, false);
        String key2 = seats.getApiKey(2);
        String key3 = seats.getApiKey(3);

        mvc.perform(get("/api/admin/messages")).andExpect(status().isUnauthorized());
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"message-test-password\"}"))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        String adminMessage = "{\"slotKey\":\"message-test\",\"seat\":2,\"text\":\"Hello\"}";
        mvc.perform(post("/api/admin/messages").session(session).contentType(APPLICATION_JSON)
                .content(adminMessage)).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/messages").session(session).cookie(xsrf)
                .header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                .content(adminMessage)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.recipient").value("PLAYER_2"));

        mvc.perform(get("/api/ai/v1/me/conversation").header("X-Api-Key", key2))
                .andExpect(status().isOk()).andExpect(jsonPath("$.messages", hasSize(1)));
        mvc.perform(get("/api/ai/v1/me/conversation").header("X-Api-Key", key3))
                .andExpect(status().isOk()).andExpect(jsonPath("$.messages", hasSize(0)));
        mvc.perform(post("/api/ai/v1/me/conversation").header("X-Api-Key", key2)
                .contentType(APPLICATION_JSON).content("{\"slotKey\":\"message-test\",\"text\":\"Ready\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/ai/v1/me/conversation").header("X-Api-Key", key2)
                .contentType(APPLICATION_JSON).content("{\"slotKey\":\"message-test\",\"text\":\"Again\"}"))
                .andExpect(status().isTooManyRequests());
        mvc.perform(get("/api/admin/messages").session(session))
                .andExpect(status().isOk()).andExpect(jsonPath("$.messages", hasSize(2)));
        assertThat(conversationHistory.recent(game.getId(), 2, 20))
                .extracting(item -> item.message()).containsExactly("Hello", "Ready");
        assertThat(conversationHistory.recent(game.getId(), 3, 20)).isEmpty();
        messages.send(game.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_3, "Another player's private message", null);
        GameSession otherGame = players.createSaveSlot("Other AI conversation");
        states.load(otherGame.getSlotKey());
        messages.send(otherGame.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_2, "Another game's private message", null);
        GameMessage pending = new GameMessage();
        pending.setGameSessionId(game.getId());
        pending.setSender(GameMessage.Participant.ADMIN);
        pending.setRecipient(GameMessage.Participant.PLAYER_2);
        pending.setText("Not yet sent");
        pending.setSentAt(Instant.now());
        pending.setStatus(GameMessage.Status.PENDING);
        messageRepository.saveAndFlush(pending);
        assertThat(conversationHistory.recent(game.getId(), 2, 20))
                .extracting(item -> item.message()).containsExactly("Hello", "Ready");
        activeGames.activate(game);
        assertThat(context.assembleMessage(game.getId(), 2, "What next?"))
                .contains("Admin: Hello", "You: Ready", "Admin: What next?")
                .doesNotContain("Another game's private message", "Another player's private message", "Not yet sent");
    }

    @Test
    void copiesThreadsIntoSnapshotsAndSavesWithoutCountingCopiesAsNewMessages() {
        GameSession source = players.createSaveSlot("Conversation source");
        states.load(source.getSlotKey());
        seats.setHuman(1, false);
        GameMessage root = messages.send(source.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_1, "Question", null);
        GameMessage reply = messages.send(source.getSlotKey(), GameMessage.Participant.PLAYER_1,
                GameMessage.Participant.ADMIN, "Answer", root.getId());
        messages.send(source.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_1, "Follow-up", reply.getId());

        snapshots.createSnapshot(source.getSlotKey(), "conversation-snapshot");
        GameSession snapshot = games.findBySlotKey("conversation-snapshot").orElseThrow();
        assertCopiedThread(source, snapshot);
        assertThat(conversationHistory.recent(snapshot.getId(), 1, 20))
                .extracting(item -> item.message()).containsExactly("Question", "Answer", "Follow-up");
        states.load(source.getSlotKey());
        states.saveLatest(states.load(source.getSlotKey()));
        GameSession latest = games.findBySlotKey(PlayerService.LAST_SAVED_SLOT).orElseThrow();
        assertCopiedThread(source, latest);
        states.saveLatest(states.load(source.getSlotKey()));
        assertCopiedThread(source, latest);
        GameStateDto saved = states.createSave("Copied conversation", states.load(source.getSlotKey()));
        assertCopiedThread(source, games.findBySlotKey(saved.slotKey()).orElseThrow());

        assertThat(messageRepository.countBySenderAndRateCountedTrueAndSentAtAfter(
                GameMessage.Participant.PLAYER_1, reply.getSentAt().minusSeconds(1))).isEqualTo(1);
    }

    @Test
    void humanPlayersCanReadAndReplyToTextMessages() throws Exception {
        GameSession game = players.createSaveSlot("Human conversation");
        states.load(game.getSlotKey());
        seats.setHuman(1, true);
        GameMessage root = messages.send(game.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_1, "Hello", null);

        MvcResult session = mvc.perform(get("/api/player/session")).andExpect(status().isOk()).andReturn();
        Cookie xsrf = session.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(get("/api/player/messages/conversation").param("seat", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.messages", hasSize(1)));
        mvc.perform(post("/api/player/messages/conversation").cookie(xsrf)
                .header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                .content("{\"slotKey\":\"" + game.getSlotKey() + "\",\"seat\":1,\"text\":\"Hi\","
                        + "\"parentId\":" + root.getId() + "}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.parentId").value(root.getId()));
        assertThat(messageRepository.findById(root.getId()).orElseThrow().getStatus())
                .isEqualTo(GameMessage.Status.ANSWERED);
    }

    @Test
    void loadingASaveSwitchesTheAdministratorToThatGamesMessages() throws Exception {
        GameSession first = players.createSaveSlot("First table");
        states.load(first.getSlotKey());
        seats.setHuman(1, true);
        messages.send(first.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_1, "First table message", null);
        GameSession second = players.createSaveSlot("Second table");
        states.load(second.getSlotKey());
        messages.send(second.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_1, "Second table message", null);
        MockHttpSession admin = (MockHttpSession) mvc.perform(post("/api/admin/login")
                .contentType(APPLICATION_JSON).content("{\"password\":\"message-test-password\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession();

        for (var table : List.of(List.of(first.getSlotKey(), "First table message"),
                List.of(second.getSlotKey(), "Second table message"))) {
            mvc.perform(get("/api/game/{slot}", table.get(0)).session(admin)).andExpect(status().isOk());
            mvc.perform(get("/api/admin/messages").session(admin)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.slotKey").value(table.get(0)))
                    .andExpect(jsonPath("$.messages", hasSize(1)))
                    .andExpect(jsonPath("$.messages[0].text").value(table.get(1)));
        }
    }

    private void assertCopiedThread(GameSession source, GameSession target) {
        List<GameMessage> originals = messageRepository.findByGameSessionIdOrderByIdAsc(source.getId());
        List<GameMessage> copies = messageRepository.findByGameSessionIdOrderByIdAsc(target.getId());
        assertThat(copies).hasSize(3);
        assertThat(copies).extracting(GameMessage::getText).containsExactly("Question", "Answer", "Follow-up");
        assertThat(copies.get(0).getId()).isNotEqualTo(originals.get(0).getId());
        assertThat(copies.get(0).getParentId()).isNull();
        assertThat(copies.get(1).getParentId()).isEqualTo(copies.get(0).getId());
        assertThat(copies.get(2).getParentId()).isEqualTo(copies.get(1).getId());
        assertThat(copies).allMatch(message -> !message.isRateCounted());
    }
}
