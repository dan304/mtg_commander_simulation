package com.mtg.commander.webapp;

import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ScryActionService;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.repository.GameMessageRepository;
import com.mtg.commander.service.AiConversationService;
import com.mtg.commander.service.GameMessageService;
import com.mtg.commander.service.GameSnapshotService;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.OllamaClient;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.PlayerService;
import com.mtg.commander.service.ActiveSessionEvents;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.DiscardDecisionService;
import com.mtg.commander.service.CommanderReturnService;
import com.mtg.commander.service.LifeActionService;
import com.mtg.commander.service.AccessRecordService;
import jakarta.servlet.http.Cookie;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionStatus;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.admin.password=ai-thread-test",
        "spring.datasource.url=jdbc:h2:mem:ai-threads;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
class GameMessageAiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired PlayerService players;
    @Autowired GameStateService states;
    @Autowired GameSnapshotService snapshots;
    @Autowired PlayerSeatService seats;
    @Autowired GameMessageService messages;
    @Autowired GameMessageRepository repository;
    @Autowired AccessRequestRepository requests;
    @Autowired AiConversationService conversations;
    @Autowired GameActionRepository actions;
    @Autowired GameSessionRepository games;
    @Autowired TransactionTemplate transactions;
    @Autowired EntityManager entityManager;
    @Autowired ActiveSessionEvents sessionEvents;
    @Autowired ActiveGameService activeGames;
    @Autowired DiscardDecisionService discards;
    @Autowired CommanderReturnService commanders;
    @Autowired LifeActionService life;
    @Autowired AccessRecordService accessRecords;
    @MockBean OllamaClient ollama;

    @Test
    void mandatoryLifeChangeIsDeliveredAsInformationWithoutAnAiDecision() throws Exception {
        GameSession game = game();
        GameStateDto loaded = states.load(game.getSlotKey());
        when(ollama.generate(eq("thread-model"), anyString())).thenReturn("Acknowledged.");
        LifeActionService.View result = life.start(new LifeActionService.Start(game.getSlotKey(), loaded.version(),
                2, 3, LifeActionService.Direction.GAIN, false));
        eventually(() -> assertThat(repository.findById(result.messageId()).orElseThrow().getAiResponseStatus())
                .isEqualTo(GameMessage.AiResponseStatus.COMPLETED));
        GameMessage message = repository.findById(result.messageId()).orElseThrow();
        assertThat(message.isResponseRequired()).isFalse();
        assertThat(actions.findById(result.id()).orElseThrow().getState()).isEqualTo(GameAction.State.COMPLETED);
        assertThat(repository.findByGameSessionIdOrderByIdAsc(game.getId())).hasSize(1);
        verify(ollama).generate(eq("thread-model"), org.mockito.ArgumentMatchers.contains("gained 3 life"));
    }

    @Test
    void optionalLifeChangeIsDeliveredAndAiCanDeclineIt() throws Exception {
        GameSession game = game();
        GameStateDto loaded = states.load(game.getSlotKey());
        when(ollama.generate(eq("thread-model"), anyString())).thenAnswer(invocation -> {
            assertThat(invocation.<String>getArgument(1)).contains("YOUR PENDING LIFE OFFERS");
            GameAction action = actions.findByGameSessionIdOrderByIdAsc(game.getId()).getFirst();
            return "{\"message\":\"Decline\",\"actions\":[{\"type\":\"LIFE_CHOICE\",\"data\":{\"actionId\":"
                    + action.getId() + ",\"version\":" + action.getVersion() + ",\"accept\":false}}]}";
        });
        LifeActionService.View offer = life.start(new LifeActionService.Start(game.getSlotKey(), loaded.version(),
                2, 2, LifeActionService.Direction.LOSS, true));
        eventually(() -> assertThat(actions.findById(offer.id()).orElseThrow().getState())
                .isEqualTo(GameAction.State.DISMISSED));
        assertThat(repository.findById(offer.messageId()).orElseThrow().getStatus())
                .isEqualTo(GameMessage.Status.ANSWERED);
    }

    @Test
    void optionalLifeChangeCanBeAcceptedByAi() throws Exception {
        GameSession game = game();
        GameStateDto loaded = states.load(game.getSlotKey());
        int originalLife = loaded.players().stream().filter(player -> player.playerId() == 2)
                .findFirst().orElseThrow().lifePoints();
        when(ollama.generate(eq("thread-model"), anyString())).thenAnswer(invocation -> {
            GameAction action = actions.findByGameSessionIdOrderByIdAsc(game.getId()).getFirst();
            return "{\"message\":\"Accept\",\"actions\":[{\"type\":\"LIFE_CHOICE\",\"data\":{\"actionId\":"
                    + action.getId() + ",\"version\":" + action.getVersion() + ",\"accept\":true}}]}";
        });
        LifeActionService.View offer = life.start(new LifeActionService.Start(game.getSlotKey(), loaded.version(),
                2, 2, LifeActionService.Direction.GAIN, true));
        eventually(() -> assertThat(actions.findById(offer.id()).orElseThrow().getState())
                .isEqualTo(GameAction.State.COMPLETED));
        assertThat(states.load(game.getSlotKey()).players().stream().filter(player -> player.playerId() == 2)
                .findFirst().orElseThrow().lifePoints()).isEqualTo(originalLife + 2);
    }

    @Test
    void revocationClosesAiLeasePromptWhileResponseIsInFlight() throws Exception {
        GameSession game = game();
        seats.setHuman(3, false);
        seats.setOllamaModel(3, "thread-model");
        GameStateDto loaded = states.load(game.getSlotKey());
        CountDownLatch generating = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        when(ollama.generate(eq("thread-model"), anyString())).thenAnswer(invocation -> {
            if (generating.getCount() != 0
                    && invocation.<String>getArgument(1).contains("Life request approved")) {
                generating.countDown();
                if (!release.await(8, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("AI response was not released");
                }
                GameAction action = actions.findByGameSessionIdOrderByIdAsc(game.getId()).getFirst();
                return "{\"message\":\"Use lease\",\"actions\":[{\"type\":\"LIFE_LEASE\",\"data\":{\"leaseId\":"
                        + action.getLeaseId() + "}}]}";
            }
            return "Acknowledged.";
        });
        life.request(new LifeActionService.Request(game.getSlotKey(), loaded.version(), 3, 2,
                LifeActionService.Direction.GAIN, "Effect", "Gain life"));
        LifeActionService.View request = life.reviews(game.getSlotKey()).getFirst().action();
        life.review(request.id(), new LifeActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        long promptId = action.getResponseMessageId();
        try {
            assertThat(generating.await(8, TimeUnit.SECONDS)).isTrue();
            accessRecords.revoke(action.getLeaseId());
            eventually(() -> assertThat(repository.findById(promptId).orElseThrow().getStatus())
                    .isEqualTo(GameMessage.Status.ANSWERED));
            long informationId = actions.findById(request.id()).orElseThrow().getResponseMessageId();
            eventually(() -> assertThat(repository.findById(informationId).orElseThrow().getAiResponseStatus())
                    .isEqualTo(GameMessage.AiResponseStatus.COMPLETED));
        } finally {
            release.countDown();
            seats.setHuman(3, true);
        }
        assertThat(actions.findById(request.id()).orElseThrow().getState()).isEqualTo(GameAction.State.DISMISSED);
        assertThat(states.load(game.getSlotKey()).players().stream().filter(player -> player.playerId() == 3)
                .findFirst().orElseThrow().lifePoints())
                .isEqualTo(loaded.players().stream().filter(player -> player.playerId() == 3)
                        .findFirst().orElseThrow().lifePoints());
    }

    @Test
    void lifeAdminAndPlayerMutationsEnforceAuthenticationAndCsrf() throws Exception {
        GameSession game = game();
        GameStateDto loaded = states.load(game.getSlotKey());
        String body = "{\"slotKey\":\"" + game.getSlotKey() + "\",\"gameVersion\":" + loaded.version()
                + ",\"seat\":2,\"amount\":2,\"direction\":\"GAIN\",\"mayChange\":false}";
        mvc.perform(post("/api/admin/actions/life").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        MvcResult login = login();
        mvc.perform(post("/api/admin/actions/life").session((MockHttpSession) login.getRequest().getSession())
                .contentType(APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post("/api/player/life-actions/direct").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());

        seats.setHuman(1, true);
        String pin = seats.enablePin(1);
        try {
            MvcResult playerLogin = mvc.perform(post("/api/player/login").contentType(APPLICATION_JSON)
                    .content("{\"seat\":1,\"pin\":\"" + pin + "\"}")).andExpect(status().isOk()).andReturn();
            Cookie token = playerLogin.getResponse().getCookie("XSRF-TOKEN");
            mvc.perform(post("/api/player/life-actions/request")
                    .session((MockHttpSession) playerLogin.getRequest().getSession())
                    .cookie(token).header("X-XSRF-TOKEN", token.getValue())
                    .contentType(APPLICATION_JSON).content(body))
                    .andExpect(status().isForbidden());
        } finally {
            seats.disablePin(1);
        }
    }

    @Test
    void adminSurveilAutomaticallyPromptsOllamaAndMovesCardsToGraveyard() throws Exception {
        GameSession game = game();
        transactions.executeWithoutResult(status -> {
            PlayerGameState player = games.findById(game.getId()).orElseThrow().getPlayerById(2);
            player.getDeck().clear();
            entityManager.flush();
            for (String name : List.of("Keep card", "Graveyard card", "Uninspected card")) {
                GameCardInstance card = new GameCardInstance();
                card.setOwner(player);
                card.setName(name);
                player.getDeck().add(card);
            }
        });
        conversations.updateSummary(game.getId(), 2, "Build the graveyard strategy.");
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = loaded.players().stream().filter(player -> player.playerId() == 2).findFirst()
                .orElseThrow().deck().stream().map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        when(ollama.generate(eq("thread-model"), anyString())).thenAnswer(invocation -> {
            assertThat(invocation.<String>getArgument(1)).contains("YOUR PENDING SURVEIL ACTIONS",
                    "Keep card", "Graveyard card", "Build the graveyard strategy.");
            GameAction action = actions.findByGameSessionIdOrderByIdAsc(game.getId()).get(0);
            return "{\"message\":\"Keep one, send the other to the graveyard\",\"actions\":[{\"type\":\"SURVEIL_CHOICE\","
                    + "\"data\":{\"actionId\":" + action.getId() + ",\"version\":" + action.getVersion()
                    + ",\"keepOnTop\":[" + library.get(0) + "],\"graveyard\":[" + library.get(1) + "]}}]}";
        });
        MvcResult login = login();
        Cookie token = login.getResponse().getCookie("XSRF-TOKEN");
        String body = "{\"slotKey\":\"" + game.getSlotKey() + "\",\"gameVersion\":" + loaded.version()
                + ",\"seat\":2,\"amount\":2,\"libraryIds\":" + library + "}";
        mvc.perform(post("/api/admin/actions/surveil").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/player/surveil").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/actions/surveil").session((MockHttpSession) login.getRequest().getSession())
                .cookie(token).header("X-XSRF-TOKEN", token.getValue()).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        eventually(() -> assertThat(actions.findByGameSessionIdOrderByIdAsc(game.getId()).get(0).getState())
                .isEqualTo(GameAction.State.COMPLETED));
        GameAction action = actions.findByGameSessionIdOrderByIdAsc(game.getId()).get(0);
        assertThat(action.getType()).isEqualTo(GameAction.Type.SURVEIL);
        assertThat(ScryActionService.decode(action.getGraveyardIds())).containsExactly(library.get(1));
        List<GameMessage> thread = repository.findByGameSessionIdOrderByIdAsc(game.getId());
        assertThat(thread).hasSize(2);
        assertThat(thread.get(0).getStatus()).isEqualTo(GameMessage.Status.ANSWERED);
        assertThat(thread.get(1).getParentId()).isEqualTo(thread.get(0).getId());
        GameStateDto result = states.load(game.getSlotKey());
        GameStateDto.PlayerStateDto player = result.players().stream().filter(candidate -> candidate.playerId() == 2)
                .findFirst().orElseThrow();
        assertThat(player.deck()).extracting(GameStateDto.CardInstanceDto::gameInstanceId)
                .containsExactly(library.get(0), library.get(2));
        assertThat(player.graveyard()).extracting(GameStateDto.CardInstanceDto::gameInstanceId).contains(library.get(1));
        verify(ollama, times(1)).generate(eq("thread-model"), anyString());
    }

    @Test
    void commanderRemovalAutomaticallyPromptsTheAiWithItsSummaryAndAppliesTheSharedAnswer() throws Exception {
        GameSession game = game();
        Long cardId = transactions.execute((TransactionStatus status) -> {
            PlayerGameState player = games.findById(game.getId()).orElseThrow().getPlayerById(2);
            GameCardInstance commander = new GameCardInstance();
            commander.setOwner(player);
            commander.setName("AI commander");
            commander.setCommander(true);
            player.getBattlefield().add(commander);
            player.setCommander(commander);
            entityManager.flush();
            return commander.getId();
        });
        conversations.updateSummary(game.getId(), 2, "Protect the commander strategy.");
        when(ollama.generate(eq("thread-model"), anyString())).thenAnswer((InvocationOnMock invocation) -> {
            assertThat(invocation.<String>getArgument(1)).contains("YOUR PENDING COMMANDER RETURN ACTIONS",
                    "Protect the commander strategy.", "AI commander");
            GameAction action = actions.findByGameSessionIdOrderByIdAsc(game.getId()).get(0);
            return "{\"message\":\"Yes, preserve my commander\",\"actions\":[{\"type\":\"COMMANDER_RETURN\","
                    + "\"data\":{\"actionId\":" + action.getId() + ",\"version\":" + action.getVersion()
                    + ",\"returnToCommandZone\":true}}]}";
        });
        GameStateDto loaded = states.load(game.getSlotKey());
        MvcResult login = login();
        Cookie token = login.getResponse().getCookie("XSRF-TOKEN");
        String body = "{\"slotKey\":\"" + game.getSlotKey() + "\",\"gameVersion\":" + loaded.version()
                + ",\"commanderId\":" + cardId + ",\"cause\":\"EXILE\"}";
        mvc.perform(post("/api/admin/commander-removals").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/commander-removals").session((MockHttpSession) login.getRequest().getSession())
                .cookie(token).header("X-XSRF-TOKEN", token.getValue()).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        eventually(() -> assertThat(repository.findByGameSessionIdOrderByIdAsc(game.getId()).get(0)
                .getAiResponseStatus()).isEqualTo(GameMessage.AiResponseStatus.COMPLETED));
        assertThat(actions.findByGameSessionIdOrderByIdAsc(game.getId()).get(0).getState())
                .isEqualTo(GameAction.State.COMPLETED);
        GameStateDto returned = states.load(game.getSlotKey());
        assertThat(returned.players().stream().filter((GameStateDto.PlayerStateDto player) -> player.playerId() == 2)
                .findFirst().orElseThrow().commandZone()).anySatisfy((GameStateDto.CardInstanceDto card) -> {
                    assertThat(card.gameInstanceId()).isEqualTo(cardId);
                    assertThat(card.commanderManaTax()).isEqualTo(2);
                });
        verify(ollama, times(1)).generate(eq("thread-model"), anyString());
    }

    @Test
    void adminScryAutomaticallyPromptsOllamaAndCompletesTheSharedAction() throws Exception {
        GameSession game = game();
        transactions.executeWithoutResult(status -> {
            PlayerGameState player = games.findById(game.getId()).orElseThrow().getPlayerById(2);
            player.getDeck().clear();
            entityManager.flush();
            for (String name : List.of("Keep card", "Bottom card", "Uninspected card")) {
                GameCardInstance card = new GameCardInstance();
                card.setOwner(player);
                card.setName(name);
                player.getDeck().add(card);
            }
        });
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = loaded.players().stream().filter(player -> player.playerId() == 2).findFirst()
                .orElseThrow().deck().stream().map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        when(ollama.generate(eq("thread-model"), anyString())).thenAnswer(invocation -> {
            assertThat(invocation.<String>getArgument(1)).contains("YOUR PENDING SCRY ACTIONS", "Keep card", "Bottom card");
            GameAction action = actions.findByGameSessionIdOrderByIdAsc(game.getId()).get(0);
            return "{\"message\":\"Keep one, bottom the other\",\"actions\":[{\"type\":\"SCRY_CHOICE\","
                    + "\"data\":{\"actionId\":" + action.getId() + ",\"version\":" + action.getVersion()
                    + ",\"keepOnTop\":[" + library.get(0) + "],\"bottom\":[" + library.get(1) + "]}}]}";
        });
        MvcResult login = login();
        Cookie token = login.getResponse().getCookie("XSRF-TOKEN");
        String body = "{\"slotKey\":\"" + game.getSlotKey() + "\",\"gameVersion\":" + loaded.version()
                + ",\"seat\":2,\"amount\":2,\"libraryIds\":" + library + "}";
        mvc.perform(post("/api/admin/actions/scry").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/actions/scry").session((MockHttpSession) login.getRequest().getSession())
                .contentType(APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/actions/scry").session((MockHttpSession) login.getRequest().getSession())
                .cookie(token).header("X-XSRF-TOKEN", token.getValue()).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        eventually(() -> assertThat(actions.findByGameSessionIdOrderByIdAsc(game.getId()).get(0).getState())
                .isEqualTo(GameAction.State.COMPLETED));
        GameAction action = actions.findByGameSessionIdOrderByIdAsc(game.getId()).get(0);
        assertThat(ScryActionService.decode(action.getTopIds())).containsExactly(library.get(0));
        assertThat(ScryActionService.decode(action.getBottomIds())).containsExactly(library.get(1));
        List<GameMessage> thread = repository.findByGameSessionIdOrderByIdAsc(game.getId());
        assertThat(thread).hasSize(2);
        assertThat(thread.get(0).getStatus()).isEqualTo(GameMessage.Status.ANSWERED);
        assertThat(thread.get(1).getParentId()).isEqualTo(thread.get(0).getId());
        assertThat(thread.get(1).getText()).contains("Keep one, bottom the other", "Scry completed");
        assertThat(states.load(game.getSlotKey()).players().stream().filter(player -> player.playerId() == 2)
                .findFirst().orElseThrow().deck()).extracting(GameStateDto.CardInstanceDto::gameInstanceId)
                .containsExactly(library.get(0), library.get(2), library.get(1));
    }

    @Test
    void aiRepliesInTheThreadUsingSummaryAndExistingActionHandling() throws Exception {
        GameSession game = game();
        GameMessage earlier = messages.send(game.getSlotKey(), GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_2, "Earlier question", null);
        messages.send(game.getSlotKey(), GameMessage.Participant.PLAYER_2,
                GameMessage.Participant.ADMIN, "Earlier answer", earlier.getId());
        conversations.updateSummary(game.getId(), 2, "Remember the squirrel strategy.");
        when(ollama.generate(eq("thread-model"), anyString())).thenReturn(
                "{\"message\":\"I need cards\",\"actions\":[{\"type\":\"DRAW_REQUEST\","
                        + "\"data\":{\"targetSeat\":2,\"amount\":1,\"sourceCardName\":\"Effect\","
                        + "\"reason\":\"Draw a card\"}}]}");
        MvcResult login = login();
        send(login, game.getSlotKey(), "What is your play?");

        eventually(() -> assertThat(repository.findByGameSessionIdOrderByIdAsc(game.getId())).hasSize(4));
        List<GameMessage> thread = repository.findByGameSessionIdOrderByIdAsc(game.getId());
        GameMessage prompt = thread.get(2);
        GameMessage response = thread.get(3);
        assertThat(prompt.getAiResponseStatus()).isEqualTo(GameMessage.AiResponseStatus.COMPLETED);
        assertThat(prompt.getStatus()).isEqualTo(GameMessage.Status.ANSWERED);
        assertThat(response.getParentId()).isEqualTo(prompt.getId());
        assertThat(response.getText()).contains("I need cards", "awaits administrator review");
        assertThat(response.isRateCounted()).isFalse();
        assertThat(requests.findByGameSessionIdAndStatusOrderByCreatedAtAsc(
                game.getId(), AccessRequestStatus.PENDING)).hasSize(1);
        ArgumentCaptor<String> promptText = ArgumentCaptor.forClass(String.class);
        verify(ollama).generate(eq("thread-model"), promptText.capture());
        assertThat(promptText.getValue()).contains("Remember the squirrel strategy.",
                "Earlier question", "Earlier answer", "Admin: What is your play?");
        assertThat(promptText.getValue().split("What is your play\\?", -1)).hasSize(2);
    }

    @Test
    void failedResponsesCanBeRetriedWithoutDuplicatingThePrompt() throws Exception {
        GameSession game = game();
        when(ollama.generate(eq("thread-model"), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Ollama unavailable"))
                .thenReturn("{\"message\":\"Ready\",\"actions\":[]}");
        MvcResult login = login();
        send(login, game.getSlotKey(), "Respond please");
        eventually(() -> assertThat(repository.findByGameSessionIdOrderByIdAsc(game.getId()).get(0)
                .getAiResponseStatus()).isEqualTo(GameMessage.AiResponseStatus.FAILED));
        GameMessage failed = repository.findByGameSessionIdOrderByIdAsc(game.getId()).get(0);
        assertThat(failed.getAiResponseError()).contains("Ollama unavailable");
        Cookie token = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/admin/messages/{id}/retry", failed.getId())
                .session((MockHttpSession) login.getRequest().getSession()).cookie(token)
                .header("X-XSRF-TOKEN", token.getValue()).contentType(APPLICATION_JSON)
                .content("{\"slotKey\":\"" + game.getSlotKey() + "\"}")).andExpect(status().isOk());
        eventually(() -> assertThat(repository.findByGameSessionIdOrderByIdAsc(game.getId())).hasSize(2));
        List<GameMessage> thread = repository.findByGameSessionIdOrderByIdAsc(game.getId());
        assertThat(thread.get(0).getAiResponseStatus()).isEqualTo(GameMessage.AiResponseStatus.COMPLETED);
        assertThat(thread.get(1).getParentId()).isEqualTo(failed.getId());
        ArgumentCaptor<String> promptText = ArgumentCaptor.forClass(String.class);
        verify(ollama, times(2)).generate(eq("thread-model"), promptText.capture());
        assertThat(promptText.getAllValues().get(1).split("Respond please", -1)).hasSize(2);
    }

    @Test
    void humanTextDeliveryDoesNotInvokeOllama() throws Exception {
        GameSession game = game();
        seats.setHuman(2, true);
        send(login(), game.getSlotKey(), "Hello human");
        List<GameMessage> thread = repository.findByGameSessionIdOrderByIdAsc(game.getId());
        assertThat(thread).hasSize(1);
        assertThat(thread.get(0).getAiResponseStatus()).isNull();
        verify(ollama, never()).generate(anyString(), anyString());
    }

    @Test
    void copyingAPendingResponseDoesNotMoveAnInFlightJobToTheNewGame() throws Exception {
        GameSession game = game();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        when(ollama.generate(eq("thread-model"), anyString())).thenAnswer(invocation -> {
            started.countDown();
            if (!release.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("AI response was not released");
            }
            return "{\"message\":\"Too late\",\"actions\":[]}";
        });
        try {
            send(login(), game.getSlotKey(), "Wait");
            assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();
            snapshots.createSnapshot(game.getSlotKey(), "ai-pending-snapshot");
            List<GameMessage> copied = messages.list(GameMessage.Participant.ADMIN).messages();
            assertThat(copied).hasSize(1);
            assertThat(copied.get(0).getAiResponseStatus()).isEqualTo(GameMessage.AiResponseStatus.FAILED);
            assertThat(copied.get(0).getAiResponseError()).contains("not copied");
            release.countDown();
            eventually(() -> assertThat(repository.findByGameSessionIdOrderByIdAsc(game.getId()).get(0)
                    .getAiResponseStatus()).isEqualTo(GameMessage.AiResponseStatus.FAILED));
            assertThat(repository.findByGameSessionIdOrderByIdAsc(game.getId())).hasSize(1);
            assertThat(messages.list(GameMessage.Participant.ADMIN).messages()).hasSize(1);
        } finally {
            release.countDown();
        }
    }

    @Test
    void sessionEventsPublishAfterCommitAndDistinguishReactivationAndSameSlotReplacement() {
        GameSession game = game();
        List<ActiveSessionEvents.State> received = new CopyOnWriteArrayList<>();
        Consumer<ActiveSessionEvents.State> listener = received::add;
        sessionEvents.subscribe(listener);
        try {
            String originalKey = received.get(0).interactionKey();
            transactions.executeWithoutResult(status -> {
                activeGames.clearActiveGame();
                assertThat(received).hasSize(1);
                status.setRollbackOnly();
            });
            assertThat(received).hasSize(1);
            GameSession other = players.createSaveSlot("Other event session");
            GameStateDto otherState = states.load(other.getSlotKey());
            assertThat(received.get(received.size() - 1).interactionKey()).isEqualTo(otherState.interactionKey());
            GameStateDto reactivated = states.load(game.getSlotKey());
            assertThat(reactivated.interactionKey()).isNotEqualTo(originalKey);
            assertThat(received.get(received.size() - 1).interactionKey()).isEqualTo(reactivated.interactionKey());
            states.saveLatest(reactivated);
            GameStateDto latest = states.load(PlayerService.LAST_SAVED_SLOT);
            GameStateDto replacement = states.saveLatest(new GameStateDto(null, latest.turnNumber(), latest.currentPhase(),
                    latest.currentPlayerId(), latest.version(), latest.players(), latest.rules()));
            assertThat(replacement.slotKey()).isEqualTo(latest.slotKey());
            assertThat(replacement.interactionKey()).isNotEqualTo(latest.interactionKey());
            assertThat(received.get(received.size() - 1).interactionKey()).isEqualTo(replacement.interactionKey());
            assertThatThrownBy(() -> states.save(latest.slotKey(), latest))
                    .isInstanceOf(ResponseStatusException.class).hasMessageContaining("active session changed");
            activeGames.clearActiveGame();
            assertThat(received.get(received.size() - 1).interactionKey()).isNull();
        } finally {
            sessionEvents.unsubscribe(listener);
        }
    }

    @Test
    void automaticAiCleanupUsesSharedSelectionAndWaitsForAdminApproval() throws Exception {
        GameSession game = game();
        messages.send(game.getSlotKey(), GameMessage.Participant.ADMIN, GameMessage.Participant.PLAYER_2,
                "Earlier strategy: keep the third card", null);
        List<String> originalGraveyard = new ArrayList<>();
        transactions.executeWithoutResult(status -> {
            PlayerGameState player = games.findById(game.getId()).orElseThrow().getPlayerById(2);
            originalGraveyard.addAll(player.getGraveyard().stream().map(GameCardInstance::getName).toList());
            player.getHand().clear();
            entityManager.flush();
            for (String name : List.of("Discard first", "Discard second", "Keep third")) {
                GameCardInstance card = new GameCardInstance();
                card.setOwner(player);
                card.setName(name);
                player.getHand().add(card);
            }
            player.setMaximumHandSize(1);
            player.getGameSession().setCurrentPlayer(player);
            player.getGameSession().setCurrentPhase("Cleanup");
        });
        when(ollama.generate(eq("thread-model"), anyString())).thenAnswer(invocation -> {
            assertThat(invocation.<String>getArgument(1)).contains("YOUR PENDING DISCARD ACTIONS", "Keep third",
                    "Earlier strategy", "DISCARD_CHOICE");
            DiscardDecisionService.View pending = discards.pending(game.getSlotKey(), 2).get(0);
            return "{\"message\":\"Keep the third card\",\"actions\":[{\"type\":\"DISCARD_CHOICE\","
                    + "\"data\":{\"actionId\":" + pending.id() + ",\"version\":" + pending.version()
                    + ",\"cardIds\":[" + pending.hand().get(0).id() + "," + pending.hand().get(1).id() + "]}}]}";
        });
        states.load(game.getSlotKey());
        eventually(() -> assertThat(discards.pending(game.getSlotKey(), 2).get(0).state())
                .isEqualTo(GameAction.State.RESPONDED));
        transactions.executeWithoutResult(status -> assertThat(games.findById(game.getId()).orElseThrow()
                .getPlayerById(2).getHand()).hasSize(3));
        DiscardDecisionService.View selected = discards.pending(game.getSlotKey(), 2).get(0);
        discards.resolve(game.getSlotKey(), 2, selected.id(),
                new DiscardDecisionService.Resolution(selected.version(), ""), true);
        transactions.executeWithoutResult(status -> {
            PlayerGameState player = games.findById(game.getId()).orElseThrow().getPlayerById(2);
            assertThat(player.getHand()).extracting(GameCardInstance::getName).containsExactly("Keep third");
            List<String> expectedGraveyard = new ArrayList<>(originalGraveyard);
            expectedGraveyard.addAll(List.of("Discard first", "Discard second"));
            assertThat(player.getGraveyard()).extracting(GameCardInstance::getName)
                    .containsExactlyElementsOf(expectedGraveyard);
        });
    }

    private GameSession game() {
        GameSession game = players.createSaveSlot("AI thread integration");
        states.load(game.getSlotKey());
        seats.setHuman(2, false);
        seats.setOllamaModel(2, "thread-model");
        return game;
    }

    private MvcResult login() throws Exception {
        return mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"ai-thread-test\"}")).andExpect(status().isOk()).andReturn();
    }

    private void send(MvcResult login, String slot, String text) throws Exception {
        Cookie token = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/admin/messages").session((MockHttpSession) login.getRequest().getSession())
                .cookie(token).header("X-XSRF-TOKEN", token.getValue()).contentType(APPLICATION_JSON)
                .content("{\"slotKey\":\"" + slot + "\",\"seat\":2,\"text\":\"" + text + "\"}"))
                .andExpect(status().isCreated());
    }

    private static void eventually(Runnable assertion) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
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
