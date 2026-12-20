package com.mtg.commander.webapp;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AiAdminQueueService;
import com.mtg.commander.service.AiMessageService;
import com.mtg.commander.service.OllamaClient;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.AiMulliganService;
import com.mtg.commander.service.AiGameInformationService;
import com.mtg.commander.service.GameStateService;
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
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.admin.password=queue-test-password",
        "spring.datasource.url=jdbc:h2:mem:aimessaging;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
class AiMessageH2IntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired AiAdminQueueItemRepository queueItems;
    @Autowired AiAdminQueueReplyRepository replies;
    @Autowired GameSessionRepository games;
    @Autowired ActiveGameService activeGames;
    @Autowired PlayerSeatService seats;
    @Autowired AiAdminQueueService queue;
    @Autowired AiMessageService messages;
    @Autowired AiMulliganService mulligans;
    @Autowired AiGameInformationService gameInformation;
    @Autowired GameStateService gameState;
    @MockBean OllamaClient ollama;

    @Test
    void directAdminMessageCanRequestMulliganAndSubmitAReviewedKeepChoice() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("h2-ai-mulligan-message");
        Player player = new Player();
        player.setName("Mulligan player");
        PlayerGameState state = new PlayerGameState();
        state.setGameSession(game);
        state.setPlayer(player);
        state.setPlayerId(2);
        state.setDisplayName("Mulligan player");
        game.getPlayers().add(state);
        for (int i = 0; i < 7; i++) {
            GameCardInstance hand = new GameCardInstance();
            hand.setName("Old " + i);
            hand.setOwner(state);
            state.getHand().add(hand);
            GameCardInstance deck = new GameCardInstance();
            deck.setName("Fresh " + i);
            deck.setOwner(state);
            state.getDeck().add(deck);
        }
        game = games.saveAndFlush(game);
        try {
            activeGames.activate(game);
            seats.setHuman(2, false);
            seats.setOllamaModel(2, "mulligan-model");
            when(ollama.generate(eq("mulligan-model"), any())).thenReturn(
                    "{\"message\":\"Mulligan please\",\"actions\":[{\"type\":\"MULLIGAN_REQUEST\",\"data\":{}}]}",
                    "{\"message\":\"Draw now\",\"actions\":[{\"type\":\"MULLIGAN_REQUEST\",\"data\":{}}]}",
                    "{\"message\":\"Keep\",\"actions\":[{\"type\":\"MULLIGAN_KEEP\",\"data\":{\"bottomCardIds\":[]}}]}");
            messages.sendMessage(2, "Review your opening hand.");
            eventually(() -> assertThat(mulligans.status(2).status()).isEqualTo("PENDING"));
            mulligans.decide(2, true);
            messages.sendMessage(2, "Your mulligan is approved.");
            eventually(() -> assertThat(mulligans.status(2).mulliganCount()).isEqualTo(1));
            assertThat(gameInformation.getHand(2).cards()).extracting(card -> card.name())
                    .containsExactly("Fresh 0", "Fresh 1", "Fresh 2", "Fresh 3", "Fresh 4", "Fresh 5", "Fresh 6");
            messages.sendMessage(2, "Keep or mulligan?");
            eventually(() -> assertThat(mulligans.status(2).status()).isEqualTo("BOTTOM_PENDING"));
            mulligans.decide(2, true);
            assertThatThrownBy(() -> mulligans.requestOrDraw(2))
                    .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        } finally {
            queue.deleteAll();
            activeGames.clearActiveGame();
            gameState.deleteSlot(game.getSlotKey());
        }
    }

    @Test
    void deletesOnlyActiveGameQueueIncludingReplies() throws Exception {
        GameSession first = new GameSession();
        first.setSlotKey("h2-delete-first");
        first = games.saveAndFlush(first);
        GameSession second = new GameSession();
        second.setSlotKey("h2-delete-second");
        second = games.saveAndFlush(second);
        try {
            activeGames.activate(second);
            seats.setHuman(2, false);
            queue.submit(2, new AiAdminQueueDtos.Submission(second.getSlotKey(), "MOVE",
                    new AiAdminQueueDtos.Move(List.of(), "other game"), null));
            activeGames.activate(first);
            long id = queue.submit(2, new AiAdminQueueDtos.Submission(first.getSlotKey(), "MOVE",
                    new AiAdminQueueDtos.Move(List.of(), "delete me"), null)).id();
            queue.reply(id, new AiAdminQueueDtos.ReplyBody(List.of(2), "reply"));
            queue.submit(2, new AiAdminQueueDtos.Submission(first.getSlotKey(), "DECISION",
                    null, new AiAdminQueueDtos.Decision("choice", "reason")));
            long pendingId = queue.submit(2, new AiAdminQueueDtos.Submission(first.getSlotKey(), "MOVE",
                    new AiAdminQueueDtos.Move(List.of(), "pending"), null)).id();
            AiAdminQueueItem pending = queueItems.findById(pendingId).orElseThrow();
            pending.setStatus(AiAdminQueueItem.STATUS_PENDING);
            queueItems.saveAndFlush(pending);

            MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                    .content("{\"password\":\"queue-test-password\"}")).andExpect(status().isOk()).andReturn();
            MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
            Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
            mvc.perform(delete("/api/admin/ai/queue").session(session)).andExpect(status().isForbidden());
            mvc.perform(delete("/api/admin/ai/queue").session(session)
                    .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())).andExpect(status().isNoContent());
            mvc.perform(get("/api/admin/ai/queue").session(session))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.items", hasSize(0)));
            assertThat(replies.findByQueueItemIdInOrderByIdAsc(List.of(id))).isEmpty();
            assertThat(queueItems.findById(pendingId)).isEmpty();
            mvc.perform(delete("/api/admin/ai/queue").session(session)
                    .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())).andExpect(status().isNoContent());
            activeGames.activate(games.findById(second.getId()).orElseThrow());
            mvc.perform(get("/api/admin/ai/queue").session(session))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.items", hasSize(1)));
        } finally {
            activeGames.clearActiveGame();
            games.deleteById(first.getId());
            games.deleteById(second.getId());
        }
    }

    @Test
    void persistsExistingSubmissionsAndConcurrentResponses() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("h2-ai-messaging");
        for (int seat : List.of(2, 3)) {
            Player player = new Player();
            player.setName("Player " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName("Player " + seat);
            game.getPlayers().add(state);
        }
        game = games.saveAndFlush(game);
        activeGames.activate(game);
        seats.setHuman(2, false);
        seats.setHuman(3, false);
        seats.setOllamaModel(2, "slow");
        seats.setOllamaModel(3, "fast");
        queue.submit(2, new AiAdminQueueDtos.Submission(game.getSlotKey(), "MOVE",
                new AiAdminQueueDtos.Move(List.of(), "existing"), null));
        assertThat(queue.list().items().get(0).status()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);

        CountDownLatch slowStarted = new CountDownLatch(1);
        CountDownLatch releaseSlow = new CountDownLatch(1);
        when(ollama.generate(eq("slow"), argThat(prompt -> prompt != null
                && prompt.contains("Admin: first") && prompt.contains("PUBLIC SAVED GAME STATE")
                && prompt.contains("YOUR PRIVATE INFORMATION")))).thenAnswer(invocation -> {
            assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
            slowStarted.countDown();
            if (!releaseSlow.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Slow request was not released");
            }
            return "first response";
        });
        when(ollama.generate(eq("fast"), argThat(prompt -> prompt != null && prompt.contains("Admin: second"))))
                .thenReturn("second response");
        try {
            messages.sendMessage(2, "first");
            assertThat(slowStarted.await(3, TimeUnit.SECONDS)).isTrue();
            messages.sendMessage(3, "second");
            eventually(() -> {
                List<AiAdminQueueDtos.Item> items = queue.list().items();
                assertThat(items.get(0).status()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
                assertThat(items.get(0).move().comment()).isEqualTo("second response");
                assertThat(items.get(1).status()).isEqualTo(AiAdminQueueItem.STATUS_PENDING);
                assertThat(items.get(1).move().comment()).isEqualTo("first");
            });
            releaseSlow.countDown();
            eventually(() -> {
                AiAdminQueueDtos.Item item = queue.list().items().get(1);
                assertThat(item.status()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
                assertThat(item.senderSeat()).isEqualTo(2);
                assertThat(item.move().comment()).isEqualTo("first response");
            });
        } finally {
            releaseSlow.countDown();
        }
    }

    private static void eventually(Runnable assertion) throws InterruptedException {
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
}
