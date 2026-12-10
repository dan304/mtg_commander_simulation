package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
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
            var login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                    .content("{\"password\":\"queue-test-password\"}")).andExpect(status().isOk()).andReturn();
            var session = (MockHttpSession) login.getRequest().getSession();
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
            var submitted = mvc.perform(post("/api/ai/v1/me/queue").header("X-Api-Key", aiKey)
                    .contentType(APPLICATION_JSON).content(move)).andExpect(status().isCreated()).andReturn();
            long moveId = mapper.readTree(submitted.getResponse().getContentAsString()).get("id").asLong();
            var decisionResult = mvc.perform(post("/api/ai/v1/me/queue").header("X-Api-Key", aiKey)
                    .contentType(APPLICATION_JSON).content(decision)).andExpect(status().isCreated()).andReturn();
            long decisionId = mapper.readTree(decisionResult.getResponse().getContentAsString()).get("id").asLong();

            mvc.perform(get("/api/admin/ai/queue").session(session))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.items", hasSize(2)))
                    .andExpect(jsonPath("$.items[0].decision.choice").value("TreasureToken"))
                    .andExpect(jsonPath("$.items[1].move.cards[0].targets[0]").value("Player 3"))
                    .andExpect(jsonPath("$.items[1].senderSeat").value(2))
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
}
