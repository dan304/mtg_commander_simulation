package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.OllamaClient;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@EnabledIfEnvironmentVariable(named = "COMMANDER_TEST_DATABASE_URL", matches = "jdbc:postgresql:.*")
@SpringBootTest(properties = "app.admin.password=queue-test-password")
@AutoConfigureMockMvc
class AiAdminQueueIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired PlayerSeatService seats;
    @Autowired ActiveGameService activeGames;
    @Autowired GameSessionRepository games;
    @MockBean OllamaClient ollama;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> System.getenv("COMMANDER_TEST_DATABASE_URL"));
        registry.add("spring.datasource.username", () -> System.getenv("COMMANDER_TEST_DATABASE_USER"));
        registry.add("spring.datasource.password", () -> System.getenv("COMMANDER_TEST_DATABASE_PASSWORD"));
    }

    @Test
    void queuePersistsMovesDecisionsRepliesAndIsolatesGames() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        GameSession first = new GameSession();
        first.setSlotKey("queue-a-" + suffix);
        first = games.saveAndFlush(first);
        GameSession second = new GameSession();
        second.setSlotKey("queue-b-" + suffix);
        second = games.saveAndFlush(second);
        try {
            activeGames.activate(first);
            seats.setHuman(2, false);
            seats.setHuman(3, false);
            String aiKey = seats.getApiKey(2);
            String humanKey = seats.getApiKey(1);
            MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                    .content("{\"password\":\"queue-test-password\"}")).andExpect(status().isOk()).andReturn();
            MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
            Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
            String move = "{\"slotKey\":\"" + first.getSlotKey() + "\",\"kind\":\"MOVE\","
                    + "\"move\":{\"cards\":[{\"cardName\":\"Sol Ring\",\"targets\":[\"Player 3\"]}],"
                    + "\"comment\":\"More mana\"}}";
            String decision = "{\"slotKey\":\"" + first.getSlotKey() + "\",\"kind\":\"DECISION\","
                    + "\"decision\":{\"choice\":\"TreasureToken\",\"reasoning\":\"Need more mana\"}}";

            mvc.perform(get("/api/admin/ai/queue").header("X-Api-Key", aiKey)).andExpect(status().isUnauthorized());
            mvc.perform(post("/api/ai/v1/me/queue").contentType(APPLICATION_JSON).content(move))
                    .andExpect(status().isUnauthorized());
            mvc.perform(post("/api/ai/v1/me/queue").header("X-Api-Key", humanKey)
                    .contentType(APPLICATION_JSON).content(move)).andExpect(status().isForbidden());
            mvc.perform(post("/api/ai/v1/me/queue").header("X-Api-Key", aiKey)
                    .contentType(APPLICATION_JSON).content("{\"slotKey\":\"wrong\",\"kind\":\"MOVE\"}"))
                    .andExpect(status().isConflict());
            mvc.perform(post("/api/ai/v1/me/queue").header("X-Api-Key", aiKey).contentType(APPLICATION_JSON)
                    .content("{\"slotKey\":\"" + first.getSlotKey() + "\",\"kind\":\"MOVE\","
                            + "\"move\":{\"cards\":[{\"cardName\":\"Sol Ring\"}],\"comment\":\"x\"}}"))
                    .andExpect(status().isBadRequest());
            MvcResult submitted = mvc.perform(post("/api/ai/v1/me/queue").header("X-Api-Key", aiKey)
                    .contentType(APPLICATION_JSON).content(move)).andExpect(status().isCreated()).andReturn();
            long moveId = mapper.readTree(submitted.getResponse().getContentAsString()).get("id").asLong();
            MvcResult decisionResult = mvc.perform(post("/api/ai/v1/me/queue").header("X-Api-Key", aiKey)
                    .contentType(APPLICATION_JSON).content(decision)).andExpect(status().isCreated()).andReturn();
            long decisionId = mapper.readTree(decisionResult.getResponse().getContentAsString()).get("id").asLong();

            mvc.perform(get("/api/admin/ai/queue").session(session))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.items", hasSize(2)))
                    .andExpect(jsonPath("$.items[0].decision.choice").value("TreasureToken"))
                    .andExpect(jsonPath("$.items[1].move.cards[0].targets[0]").value("Player 3"))
                    .andExpect(jsonPath("$.items[1].senderSeat").value(2))
                    .andExpect(jsonPath("$.items[1].status").value("COMPLETED"))
                    .andExpect(jsonPath("$.items[1].acknowledged").value(false));
            mvc.perform(post("/api/admin/ai/queue/" + moveId + "/replies").session(session)
                    .contentType(APPLICATION_JSON).content("{\"recipientSeats\":[2],\"message\":\"Okay\"}"))
                    .andExpect(status().isForbidden());
            mvc.perform(post("/api/admin/ai/queue/" + moveId + "/replies").session(session)
                    .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                    .content("{\"recipientSeats\":[1],\"message\":\"Okay\"}"))
                    .andExpect(status().isBadRequest());
            mvc.perform(post("/api/admin/ai/queue/" + moveId + "/replies").session(session)
                    .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                    .content("{\"recipientSeats\":[2,3],\"message\":\"Okay\"}"))
                    .andExpect(status().isCreated());
            mvc.perform(get("/api/admin/ai/queue").session(session))
                    .andExpect(jsonPath("$.items[1].acknowledged").value(true))
                    .andExpect(jsonPath("$.items[1].replies[0].recipientSeats", hasSize(2)))
                    .andExpect(jsonPath("$.items[1].replies[0].message").value("Okay"));
            mvc.perform(post("/api/admin/ai/queue/" + decisionId + "/acknowledge").session(session)
                    .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())).andExpect(status().isNoContent());
            mvc.perform(get("/api/admin/ai/queue").session(session))
                    .andExpect(jsonPath("$.items[0].acknowledged").value(true));

            activeGames.activate(second);
            mvc.perform(get("/api/admin/ai/queue").session(session))
                    .andExpect(jsonPath("$.items", hasSize(0)));
            mvc.perform(post("/api/admin/ai/queue/" + moveId + "/acknowledge").session(session)
                    .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())).andExpect(status().isNotFound());
            activeGames.activate(games.findById(first.getId()).orElseThrow());
            mvc.perform(post("/api/admin/ai/queue/" + moveId + "/acknowledge").session(session)
                    .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())).andExpect(status().isNoContent());
            mvc.perform(get("/api/admin/ai/queue").session(session))
                    .andExpect(jsonPath("$.items[1].replies[0].message").value("Okay"));
        } finally {
            activeGames.clearActiveGame();
            games.deleteById(first.getId());
            games.deleteById(second.getId());
        }
    }

    @Test
    void slowAndFastMessagesPersistIndependently() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("queue-async-" + UUID.randomUUID().toString().substring(0, 8));
        game = games.saveAndFlush(game);
        CountDownLatch slowStarted = new CountDownLatch(1);
        CountDownLatch releaseSlow = new CountDownLatch(1);
        try {
        activeGames.activate(game);
        seats.setHuman(2, false);
        seats.setHuman(3, false);
        when(ollama.generate(anyString(), eq("slow prompt"))).thenAnswer(invocation -> {
            slowStarted.countDown();
            if (!releaseSlow.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Slow request was not released");
            }
            return "slow response";
        });
        when(ollama.generate(anyString(), eq("fast prompt"))).thenReturn("fast response");
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"queue-test-password\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        MvcResult slowSubmission = mvc.perform(post("/api/admin/ai/messages").session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                .content("{\"targetSeat\":2,\"message\":\"slow prompt\"}"))
                .andExpect(status().isAccepted()).andReturn();
        assertTrue(slowStarted.await(3, TimeUnit.SECONDS));
        long slowId = mapper.readTree(slowSubmission.getResponse().getContentAsString()).get("queueItemId").asLong();
        mvc.perform(post("/api/admin/ai/queue/" + slowId + "/acknowledge").session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())).andExpect(status().isConflict());
        mvc.perform(post("/api/admin/ai/messages").session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                .content("{\"targetSeat\":3,\"message\":\"fast prompt\"}")).andExpect(status().isAccepted());
        eventually(() ->
                mvc.perform(get("/api/admin/ai/queue").session(session))
                        .andExpect(jsonPath("$.items[0].status").value("COMPLETED"))
                        .andExpect(jsonPath("$.items[0].move.comment").value("fast response"))
                        .andExpect(jsonPath("$.items[1].status").value("PENDING")));
        releaseSlow.countDown();
        eventually(() ->
                mvc.perform(get("/api/admin/ai/queue").session(session))
                        .andExpect(jsonPath("$.items[1].status").value("COMPLETED"))
                        .andExpect(jsonPath("$.items[1].senderSeat").value(2))
                        .andExpect(jsonPath("$.items[1].move.comment").value("slow response")));
        } finally {
            releaseSlow.countDown();
            activeGames.clearActiveGame();
            games.deleteById(game.getId());
        }
    }

    private static void eventually(CheckedAssertion assertion) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (true) {
            try {
                assertion.run();
                return;
            } catch (AssertionError error) {
                if (System.nanoTime() >= deadline) {
                    throw error;
                }
                Thread.sleep(25);
            }
        }
    }

    @FunctionalInterface
    private interface CheckedAssertion {
        void run() throws Exception;
    }
}
