package com.mtg.commander.webapp;

import com.mtg.commander.service.CommanderReturnService;
import com.mtg.commander.dto.OrchestratorDtos.CreateDecisionRequest;
import com.mtg.commander.dto.OrchestratorDtos.CreateDecisionResponse;
import com.mtg.commander.dto.OrchestratorDtos.CreateChoiceDecisionRequest;
import com.mtg.commander.dto.OrchestratorDtos.ChoiceOption;
import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.dto.OrchestratorDtos.ResolveDecisionRequest;
import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.DecisionHistory;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.repository.DecisionHistoryRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.PlayerGameStateRepository;
import com.mtg.commander.repository.AiConversationSummaryRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.AccessAuditEventRepository;
import com.mtg.commander.repository.AiRevealedObservationRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.OrchestratorService;
import com.mtg.commander.service.DecisionRoutingService;
import com.mtg.commander.service.AiAdminQueueService;
import com.mtg.commander.service.ContextAssemblyService;
import com.mtg.commander.service.OllamaClient;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.AiConversationService;
import com.mtg.commander.service.AiMemoryService;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.service.AiConversationHistoryService;
import com.mtg.commander.service.AiGameInformationService;
import com.mtg.commander.service.ActionProposalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:orchestrator;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
class OrchestratorH2IntegrationTest {
    @Autowired GameSessionRepository games;
    @Autowired ActiveGameService activeGames;
    @Autowired OrchestratorService orchestrator;
    @Autowired DecisionHistoryRepository history;
    @Autowired DecisionQueueRepository queue;
    @Autowired DecisionRoutingService routing;
    @Autowired AiAdminQueueService messages;
    @Autowired PlayerSeatService seats;
    @Autowired PlayerGameStateRepository playerStates;
    @Autowired AiMemoryService memory;
    @Autowired AiConversationService conversation;
    @Autowired AiConversationSummaryRepository summaries;
    @Autowired AccessRecordService accessRecords;
    @Autowired AccessRequestRepository accessRequests;
    @Autowired AccessLeaseRepository accessLeases;
    @Autowired AccessAuditEventRepository accessAudit;
    @Autowired AiConversationHistoryService conversationHistory;
    @Autowired AiRevealedObservationRepository observations;
    @Autowired AiGameInformationService gameInformation;
    @Autowired ActionProposalService actionProposals;
    @Autowired HumanDecisionController humanDecisions;
    @Autowired com.mtg.commander.service.PublicGameEventService publicEvents;
    @Autowired ObjectMapper objectMapper;
    @MockBean OllamaClient ollama;
    @MockBean ContextAssemblyService context;

    @Test
    void inactiveGamePermissionsDoNotExpireAndResumeWithRemainingTime() {
        GameSession game = new GameSession();
        game.setSlotKey("paused-permissions");
        game = games.saveAndFlush(game);
        GameSession other = new GameSession();
        other.setSlotKey("paused-other");
        other = games.saveAndFlush(other);
        try {
            activeGames.activate(game);
            AccessRequest pending = accessRecords.createRequest(new AccessRecordService.NewRequest(
                    2, 2, AccessScope.DRAW, "Effect", "Draw", 1, null));
            AccessRequest approved = accessRecords.createRequest(new AccessRecordService.NewRequest(
                    2, 2, AccessScope.DRAW, "Effect", "Draw", 1, null));
            AccessLease lease = accessRecords.approve(approved.getId(), "human", List.of(
                    new AccessRecordService.GrantDefinition(AccessScope.DRAW, 2, 1, "LIBRARY",
                            null, Duration.ofMinutes(10), 1))).get(0);
            activeGames.activate(other);
            Instant paused = Instant.now().minusSeconds(3600);
            GameSession inactive = games.findById(game.getId()).orElseThrow();
            inactive.setInactiveSince(paused);
            games.saveAndFlush(inactive);
            AccessRequest pendingRecord = accessRequests.findById(pending.getId()).orElseThrow();
            pendingRecord.setExpiresAt(paused.plusSeconds(600));
            accessRequests.saveAndFlush(pendingRecord);
            AccessLease leaseRecord = accessLeases.findById(lease.getId()).orElseThrow();
            leaseRecord.setExpiresAt(paused.plusSeconds(300));
            accessLeases.saveAndFlush(leaseRecord);

            accessRecords.expireDueRecords();
            assertThat(accessRequests.findById(pending.getId()).orElseThrow().getStatus().name())
                    .isEqualTo("PENDING");
            assertThat(accessLeases.findById(lease.getId()).orElseThrow().getStatus().name())
                    .isEqualTo("ACTIVE");
            activeGames.activate(games.findById(game.getId()).orElseThrow());
            assertThat(accessRequests.findById(pending.getId()).orElseThrow().getExpiresAt())
                    .isAfter(Instant.now().plusSeconds(590));
            assertThat(accessLeases.findById(lease.getId()).orElseThrow().getExpiresAt())
                    .isAfter(Instant.now().plusSeconds(290));
        } finally {
            activeGames.activate(games.findById(game.getId()).orElseThrow());
            messages.deleteAll();
            accessAudit.deleteAll(accessAudit.findFiltered(game.getId(), null, null, null, null,
                    PageRequest.of(0, 200)));
            accessLeases.deleteAll(accessLeases.findByGameSessionIdOrderByCreatedAtDesc(game.getId()));
            accessRequests.deleteAll(accessRequests.findByGameSessionIdOrderByCreatedAtDesc(game.getId()));
            activeGames.clearActiveGame();
            games.deleteById(game.getId());
            games.deleteById(other.getId());
        }
    }

    @Test
    void humanStructuredChoiceUsesActionValidationAndAppearsInQueue() {
        GameSession game = new GameSession();
        game.setSlotKey("human-structured-choice");
        game = games.saveAndFlush(game);
        try {
            activeGames.activate(game);
            seats.setHuman(1, true);
            ChoiceOption draw = new ChoiceOption("DRAW", 2, null, null, null,
                    List.of(), List.of(), List.of(), null);
            ChoiceOption scry = new ChoiceOption("SCRY", 1, null, null, null,
                    List.of(), List.of(), List.of(), null);
            long id = orchestrator.createChoiceDecision(
                    new CreateChoiceDecisionRequest(1, "Choose an effect", List.of(draw, scry)),
                    "human-structured-choice").decisionId();
            routing.routeDecision(id);
            String response = """
                    {"message":"Draw","actions":[
                      {"type":"CHOOSE_OPTION","data":{"optionNumber":1,"reasoning":"Cards"}},
                      {"type":"DRAW_REQUEST","data":{"targetSeat":1,"amount":2,
                          "sourceCardName":"Effect","reason":"Chosen effect"}}
                    ]}
                    """;
            assertThatThrownBy(() -> humanDecisions.respondStructured(1, id, "human-structured-choice",
                    response.replace("\"amount\":2", "\"amount\":3")))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
            assertThat(messages.list().items()).singleElement().satisfies(item -> {
                assertThat(item.kind()).isEqualTo("DECISION");
                assertThat(item.status()).isEqualTo("PENDING");
            });
            humanDecisions.respondStructured(1, id, "human-structured-choice", response);
            assertThat(messages.list().items()).anySatisfy(item -> {
                assertThat(item.kind()).isEqualTo("DECISION");
                assertThat(item.status()).isEqualTo("COMPLETED");
                assertThat(item.move().comment()).contains("Chose option 1");
            }).anySatisfy(item -> {
                assertThat(item.kind()).isEqualTo("ACCESS_REQUEST");
                assertThat(item.accessRequest().requestedAmount()).isEqualTo(2);
            });
        } finally {
            messages.deleteAll();
            queue.deleteAll(queue.findByGameSessionIdAndStatusInOrderByCreatedAtAscIdAsc(
                    game.getId(), List.of("PENDING", "WAITING")));
            accessAudit.deleteAll(accessAudit.findFiltered(game.getId(), null, null, null, null,
                    PageRequest.of(0, 200)));
            accessRequests.deleteAll(accessRequests.findByGameSessionIdOrderByCreatedAtDesc(game.getId()));
            activeGames.clearActiveGame();
            games.deleteById(game.getId());
        }
    }

    @Test
    void structuredAiBatchCreatesSeparateProposalsWithoutExecutingThem() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("structured-action-batch");
        Player player = new Player();
        player.setName("Action player");
        PlayerGameState state = new PlayerGameState();
        state.setGameSession(game);
        state.setPlayer(player);
        state.setPlayerId(2);
        state.setDisplayName("Action player");
        game.getPlayers().add(state);
        game.setCurrentPlayer(state);
        game.setCurrentPhase("Upkeep");
        game = games.saveAndFlush(game);
        try {
            activeGames.activate(game);
            seats.setHuman(2, false);
            seats.setOllamaModel(2, "batch-model");
            when(context.assembleContext(any())).thenReturn("action prompt");
            when(ollama.generate(eq("batch-model"), any())).thenReturn("""
                    {"message":"My plan","actions":[
                      {"type":"PHASE_ADVANCE","data":{"targetPhase":"MAIN_PHASE_1","reasoning":"advance"}},
                      {"type":"PHASE_ADVANCE","data":{"targetPhase":"END_STEP","reasoning":"later"}}
                    ]}
                    """);
            long original = orchestrator.createDecision(
                    new CreateDecisionRequest(2, "PLAYER_ACTION", "Plan turn")).decisionId();
            routing.routeDecision(original);
            eventually(() -> assertThat(orchestrator.getAllPendingDecisions()).hasSize(3)
                    .anySatisfy(decision -> {
                        assertThat(decision.id()).isEqualTo(original);
                        assertThat(decision.structuredResponse()).isTrue();
                    }));
            assertThat(games.findById(game.getId()).orElseThrow().getCurrentPhase()).isEqualTo("Upkeep");
            List<DecisionView> proposed = orchestrator.getAllPendingDecisions().stream()
                    .filter(DecisionView::actionProposal).toList();
            assertThat(proposed).hasSize(2);
            actionProposals.approveActionProposal(proposed.get(0).id());
            assertThat(games.findById(game.getId()).orElseThrow().getCurrentPhase()).isEqualTo("Main");
            actionProposals.rejectActionProposal(proposed.get(1).id(), "Not yet");
            orchestrator.resolveDecision(original, new ResolveDecisionRequest("APPROVED", null, null));
            assertThat(orchestrator.getAllPendingDecisions()).isEmpty();
        } finally {
            messages.deleteAll();
            activeGames.clearActiveGame();
            queue.deleteAll(queue.findByGameSessionIdAndStatusOrderByCreatedAtAsc(game.getId(), "PENDING"));
            history.deleteAll(history.findByGameSessionIdOrderByCreatedAtAsc(game.getId()));
            games.deleteById(game.getId());
        }
    }

    @Test
    void invalidAiBatchRollsBackItsEarlierProposals() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("invalid-action-batch");
        Player player = new Player();
        player.setName("Action player");
        PlayerGameState state = new PlayerGameState();
        state.setGameSession(game);
        state.setPlayer(player);
        state.setPlayerId(2);
        state.setDisplayName("Action player");
        game.getPlayers().add(state);
        game = games.saveAndFlush(game);
        try {
            activeGames.activate(game);
            seats.setHuman(2, false);
            seats.setOllamaModel(2, "invalid-batch-model");
            when(context.assembleContext(any())).thenReturn("action prompt");
            when(ollama.generate(eq("invalid-batch-model"), any())).thenReturn("""
                    {"message":"My plan","actions":[
                      {"type":"PHASE_ADVANCE","data":{"targetPhase":"MAIN_PHASE_1","reasoning":"advance"}},
                      {"type":"UNKNOWN","data":{}}
                    ]}
                    """);
            long original = orchestrator.createDecision(
                    new CreateDecisionRequest(2, "PLAYER_ACTION", "Plan turn")).decisionId();
            routing.routeDecision(original);
            eventually(() -> {
                assertThat(messages.list().items()).singleElement()
                        .satisfies(item -> assertThat(item.status()).isEqualTo("FAILED"));
                assertThat(orchestrator.getAllPendingDecisions()).singleElement().satisfies(decision -> {
                    assertThat(decision.id()).isEqualTo(original);
                    assertThat(decision.status()).isEqualTo("PENDING");
                });
            });
        } finally {
            messages.deleteAll();
            activeGames.clearActiveGame();
            queue.deleteAll(queue.findByGameSessionIdAndStatusOrderByCreatedAtAsc(game.getId(), "PENDING"));
            games.deleteById(game.getId());
        }
    }

    @Test
    void accessRequestIsQueuedAndDecisionBecomesSeatScopedConversation() {
        GameSession game = new GameSession();
        game.setSlotKey("orchestrator-access");
        game = games.saveAndFlush(game);
        GameSession other = new GameSession();
        other.setSlotKey("orchestrator-access-other");
        other = games.saveAndFlush(other);
        try {
            activeGames.activate(game);
            AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(
                    2, 2, AccessScope.DRAW, "Card", "Draw cards", 6, null));
            assertThat(messages.list().items()).singleElement().satisfies(item -> {
                assertThat(item.kind()).isEqualTo("ACCESS_REQUEST");
                assertThat(item.accessRequest().requestedAmount()).isEqualTo(6);
                assertThat(item.accessRequest().status()).isEqualTo("PENDING");
                assertThat(item.replies()).isEmpty();
            });
            activeGames.activate(other);
            assertThat(messages.list().items()).isEmpty();
            assertThatThrownBy(() -> accessRecords.approve(request.getId(), "human", List.of(
                    new AccessRecordService.GrantDefinition(AccessScope.DRAW, 2, 3, "LIBRARY",
                            null, Duration.ofMinutes(10), 1))))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
            activeGames.activate(games.findById(game.getId()).orElseThrow());
            accessRecords.decideFromQueue(request.getId(), true, 3, "Only three");
            List<AccessLease> leases = accessLeases.findByGameSessionIdOrderByCreatedAtDesc(game.getId());
            assertThat(leases).singleElement().satisfies(lease -> {
                assertThat(lease.getMaxAmount()).isEqualTo(3);
                assertThat(lease.getRequesterSeat()).isEqualTo(2);
                assertThat(lease.getMaxUses()).isEqualTo(1);
            });
            assertThat(messages.list().items()).singleElement().satisfies(item -> {
                assertThat(item.accessRequest().status()).isEqualTo("APPROVED");
                assertThat(item.replies()).singleElement().satisfies(reply -> {
                    assertThat(reply.recipientSeats()).containsExactly(2);
                    assertThat(reply.message()).contains("maximum amount 3", "Only three");
                });
            });
            assertThat(conversationHistory.recent(game.getId(), 2, 20)).singleElement()
                    .satisfies(entry -> assertThat(entry.message()).contains("maximum amount 3"));
            assertThat(conversationHistory.recent(game.getId(), 3, 20)).isEmpty();
            assertThatThrownBy(() -> accessRecords.approve(request.getId(), "human", List.of(
                    new AccessRecordService.GrantDefinition(AccessScope.DRAW, 2, 3, "LIBRARY",
                            null, Duration.ofMinutes(10), 1))))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
            AccessRequest denied = accessRecords.createRequest(new AccessRecordService.NewRequest(
                    2, 3, AccessScope.HAND_VIEW, "Other card", "Inspect hand", 1, null));
            accessRecords.decideFromQueue(denied.getId(), false, null, "Not allowed");
            assertThat(conversationHistory.recent(game.getId(), 2, 20)).anySatisfy(entry ->
                    assertThat(entry.message()).contains("denied", "Not allowed"));
            assertThat(conversationHistory.recent(game.getId(), 3, 20)).isEmpty();
            AccessRequest expired = accessRecords.createRequest(new AccessRecordService.NewRequest(
                    2, 2, AccessScope.DRAW, "Old card", "Draw", 1, null));
            expired.setExpiresAt(Instant.now().minusSeconds(1));
            accessRequests.saveAndFlush(expired);
            assertThat(messages.list().items()).anySatisfy(item -> {
                assertThat(item.accessRequest().id()).isEqualTo(expired.getId());
                assertThat(item.accessRequest().status()).isEqualTo("EXPIRED");
            });
            assertThatThrownBy(() -> accessRecords.decideFromQueue(expired.getId(), false, null, null))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
            AccessRequest pending = accessRecords.createRequest(new AccessRecordService.NewRequest(
                    2, 2, AccessScope.DRAW, "Another card", "Draw", 1, null));
            messages.deleteAll();
            assertThat(messages.list().items()).isEmpty();
            assertThat(accessRequests.findById(pending.getId()).orElseThrow().getStatus().name())
                    .isEqualTo("PENDING");
        } finally {
            activeGames.activate(games.findById(game.getId()).orElseThrow());
            messages.deleteAll();
            accessAudit.deleteAll(accessAudit.findFiltered(game.getId(), null, null, null, null,
                    PageRequest.of(0, 200)));
            accessLeases.deleteAll(accessLeases.findByGameSessionIdOrderByCreatedAtDesc(game.getId()));
            accessRequests.deleteAll(accessRequests.findByGameSessionIdOrderByCreatedAtDesc(game.getId()));
            activeGames.clearActiveGame();
            games.deleteById(game.getId());
            games.deleteById(other.getId());
        }
    }

    @Test
    void queuePersistsMultipleDecisionsAndRejectsWithoutLosingTheNextOne() {
        GameSession game = new GameSession();
        game.setSlotKey("orchestrator-test");
        game = games.saveAndFlush(game);
        GameSession other = new GameSession();
        other.setSlotKey("orchestrator-other");
        other = games.saveAndFlush(other);
        try {
            activeGames.activate(game);
            assertThatThrownBy(() -> orchestrator.createDecision(
                    new CreateDecisionRequest(2, "PLAYER_ACTION", "Wrong save"), "other-save"))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
            assertThatThrownBy(() -> orchestrator.getAllPendingDecisions("other-save"))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
            CreateDecisionResponse first = orchestrator.createDecision(new CreateDecisionRequest(2, "PLAYER_ACTION", "Cast Murder"));
            CreateDecisionResponse second = orchestrator.createDecision(new CreateDecisionRequest(2, "CARD_TRIGGER", "Choose a land"));
            orchestrator.createDecision(new CreateDecisionRequest(3, "ADMIN_REQUEST", "Choose a card"));
            assertThat(orchestrator.getNextPendingDecision(2).id()).isEqualTo(first.decisionId());
            Instant createdAt = orchestrator.getNextPendingDecision(2).createdAt();
            assertThatThrownBy(() -> orchestrator.resolveDecision(first.decisionId(),
                    new ResolveDecisionRequest("APPROVED", null, "Cast")))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_IMPLEMENTED));
            assertThat(orchestrator.getAllPendingDecisions()).hasSize(3);
            orchestrator.resolveDecision(first.decisionId(),
                    new ResolveDecisionRequest("REJECTED", "Indestructible", "Cast Murder"));
            assertThat(orchestrator.getNextPendingDecision(2).id()).isEqualTo(second.decisionId());
            assertThat(orchestrator.getPlayerDecisionHistory(2, 10)).singleElement().satisfies(entry -> {
                assertThat(entry.rejectionReason()).isEqualTo("Indestructible");
                assertThat(entry.createdAt()).isEqualTo(createdAt);
            });
            activeGames.activate(other);
            assertThat(orchestrator.getAllPendingDecisions()).isEmpty();
            activeGames.activate(games.findById(game.getId()).orElseThrow());
            assertThat(orchestrator.getNextPendingDecision(2).id()).isEqualTo(second.decisionId());
        } finally {
            activeGames.clearActiveGame();
            queue.deleteAll(queue.findByGameSessionIdAndStatusOrderByCreatedAtAsc(game.getId(), "PENDING"));
            history.deleteAll(history.findByGameSessionIdOrderByCreatedAtAsc(game.getId()));
            games.deleteById(game.getId());
            games.deleteById(other.getId());
        }
    }

    @Test
    void conversationSummariesAreStoredSeparatelyForEachSeat() {
        GameSession game = new GameSession();
        game.setSlotKey("orchestrator-summaries");
        game = games.saveAndFlush(game);
        try {
            conversation.updateSummary(game.getId(), 2, "Seat two");
            conversation.updateSummary(game.getId(), 3, "Seat three");
            assertThat(conversation.getSummary(game.getId(), 2)).isEqualTo("Seat two");
            assertThat(conversation.getSummary(game.getId(), 3)).isEqualTo("Seat three");
        } finally {
            summaries.deleteAll(List.of(
                    summaries.findByGameSessionIdAndSeat(game.getId(), 2).orElseThrow(),
                    summaries.findByGameSessionIdAndSeat(game.getId(), 3).orElseThrow()));
            games.deleteById(game.getId());
        }
    }

    @Test
    void failedModelResponseCanBeRetried() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("orchestrator-retry");
        Player player = new Player();
        player.setName("Retry player");
        PlayerGameState state = new PlayerGameState();
        state.setGameSession(game);
        state.setPlayer(player);
        state.setPlayerId(2);
        state.setDisplayName("Retry player");
        game.getPlayers().add(state);
        game = games.saveAndFlush(game);
        try {
            activeGames.activate(game);
            seats.setHuman(2, false);
            seats.setOllamaModel(2, "retry-model");
            when(context.assembleContext(any())).thenReturn("retry prompt");
            when(ollama.generate(eq("retry-model"), any()))
                    .thenThrow(new IllegalStateException("Model unavailable"))
                    .thenReturn("Choose Plains");
            long id = orchestrator.createDecision(
                    new CreateDecisionRequest(2, "CARD_TRIGGER", "Choose a land")).decisionId();
            routing.routeDecision(id);
            eventually(() -> {
                assertThat(orchestrator.getAllPendingDecisions()).singleElement().satisfies(decision -> {
                    assertThat(decision.status()).isEqualTo("PENDING");
                    assertThat(decision.messageQueueItemId()).isNull();
                });
                assertThat(messages.list().items()).singleElement()
                        .satisfies(item -> assertThat(item.status()).isEqualTo("FAILED"));
            });
            routing.routeDecision(id);
            eventually(() -> assertThat(messages.list().items()).anySatisfy(item -> {
                assertThat(item.status()).isEqualTo("COMPLETED");
                assertThat(item.move().comment()).isEqualTo("Choose Plains");
            }));
            orchestrator.resolveDecision(id, new ResolveDecisionRequest("APPROVED", null, null));
            assertThat(orchestrator.getPlayerDecisionHistory(2, 10)).singleElement()
                    .satisfies(entry -> assertThat(entry.decisionText()).isEqualTo("Choose Plains"));
        } finally {
            messages.deleteAll();
            activeGames.clearActiveGame();
            queue.deleteAll(queue.findByGameSessionIdAndStatusOrderByCreatedAtAsc(game.getId(), "PENDING"));
            history.deleteAll(history.findByGameSessionIdOrderByCreatedAtAsc(game.getId()));
            games.deleteById(game.getId());
        }
    }

    @Test
    void routingLaterDecisionAssemblesItsRealContext() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("orchestrator-context");
        Player player = new Player();
        player.setName("Context player");
        PlayerGameState state = new PlayerGameState();
        state.setGameSession(game);
        state.setPlayer(player);
        state.setPlayerId(2);
        state.setDisplayName("Context player");
        game.getPlayers().add(state);
        game = games.saveAndFlush(game);
        GameSession otherGame = new GameSession();
        otherGame.setSlotKey("orchestrator-context-other");
        otherGame = games.saveAndFlush(otherGame);
        AtomicReference<String> sentPrompt = new AtomicReference<>();
        try {
            activeGames.activate(game);
            seats.setHuman(2, false);
            seats.setOllamaModel(2, "context-model");
            ContextAssemblyService realContext = new ContextAssemblyService(
                    activeGames, gameInformation, history, memory, conversation, publicEvents, objectMapper,
                    org.mockito.Mockito.mock(com.mtg.commander.service.AiLeaseService.class),
                    org.mockito.Mockito.mock(com.mtg.commander.service.DiscardDecisionService.class),
                    org.mockito.Mockito.mock(CommanderReturnService.class),
                    org.mockito.Mockito.mock(com.mtg.commander.service.LifeActionService.class),
                    org.mockito.Mockito.mock(com.mtg.commander.service.CounterActionService.class));
            when(context.assembleContext(any())).thenAnswer(invocation ->
                    realContext.assembleContext(invocation.getArgument(0)));
            when(ollama.generate(eq("context-model"), any())).thenAnswer(invocation -> {
                sentPrompt.set(invocation.getArgument(1));
                return "Plains";
            });
            long ownReview = orchestrator.createDecision(
                    new CreateDecisionRequest(2, "CARD_TRIGGER", "Owner review")).decisionId();
            orchestrator.resolveDecision(ownReview, new ResolveDecisionRequest("REJECTED", "Owner feedback", null));
            long otherReview = orchestrator.createDecision(
                    new CreateDecisionRequest(3, "CARD_TRIGGER", "Other seat private review")).decisionId();
            orchestrator.resolveDecision(otherReview, new ResolveDecisionRequest("REJECTED", "Other feedback", null));
            memory.recordObservation(game, 2, 3, "Reveal", "HAND",
                    List.of(new AiGameDtos.PrivateCard(1L, "Owner observed", "Owner observed text",
                            "{U}", "Instant", false, false)));
            memory.recordObservation(game, 3, 2, "Reveal", "HAND",
                    List.of(new AiGameDtos.PrivateCard(2L, "Other seat observed", "Other secret text",
                            "{B}", "Sorcery", false, false)));
            memory.recordObservation(otherGame, 2, 3, "Reveal", "HAND",
                    List.of(new AiGameDtos.PrivateCard(3L, "Other game observed", "Other game secret",
                            "{R}", "Instant", false, false)));
            DecisionHistory otherGameHistory = new DecisionHistory();
            otherGameHistory.setGameSessionId(otherGame.getId());
            otherGameHistory.setPlayerSeat(2);
            otherGameHistory.setTurnNumber(1);
            otherGameHistory.setPhase("UPKEEP");
            otherGameHistory.setDecisionType("CARD_TRIGGER");
            otherGameHistory.setDecisionReason("Other game review");
            otherGameHistory.setResult("REJECTED");
            otherGameHistory.setResolvedAt(Instant.now());
            history.saveAndFlush(otherGameHistory);
            orchestrator.createDecision(new CreateDecisionRequest(2, "PLAYER_ACTION", "Earlier action"));
            long selected = orchestrator.createDecision(
                    new CreateDecisionRequest(2, "CARD_TRIGGER", "Choose a land")).decisionId();
            routing.routeDecision(selected);
            eventually(() -> assertThat(messages.list().items()).singleElement()
                    .satisfies(item -> assertThat(item.status()).isEqualTo("COMPLETED")));
            assertThat(sentPrompt.get()).contains("Type: CARD_TRIGGER", "Reason: Choose a land",
                            "Owner review", "Owner feedback", "Owner observed", "Owner observed text")
                    .doesNotContain("Earlier action", "Type: PLAYER_ACTION", "Other seat private review",
                            "Other feedback", "Other seat observed", "Other secret text");
            assertThat(sentPrompt.get()).doesNotContain("Other game observed", "Other game secret", "Other game review");
        } finally {
            messages.deleteAll();
            activeGames.clearActiveGame();
            observations.deleteAll(observations.findByGameSessionIdAndRecipientSeatOrderByObservedAtAsc(game.getId(), 2));
            observations.deleteAll(observations.findByGameSessionIdAndRecipientSeatOrderByObservedAtAsc(game.getId(), 3));
            observations.deleteAll(observations.findByGameSessionIdAndRecipientSeatOrderByObservedAtAsc(otherGame.getId(), 2));
            queue.deleteAll(queue.findByGameSessionIdAndStatusOrderByCreatedAtAsc(game.getId(), "PENDING"));
            history.deleteAll(history.findByGameSessionIdOrderByCreatedAtAsc(game.getId()));
            history.deleteAll(history.findByGameSessionIdOrderByCreatedAtAsc(otherGame.getId()));
            games.deleteById(game.getId());
            games.deleteById(otherGame.getId());
        }
    }

    @Test
    void aiDecisionMustBeRetriedAfterSwitchingAwayAndBack() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("stale-ai-source");
        game = games.saveAndFlush(game);
        GameSession other = new GameSession();
        other.setSlotKey("stale-ai-other");
        other = games.saveAndFlush(other);
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        try {
            activeGames.activate(game);
            seats.setHuman(2, false);
            seats.setOllamaModel(2, "stale-model");
            when(context.assembleContext(any())).thenReturn("prompt");
            when(ollama.generate(eq("stale-model"), any())).thenAnswer(invocation -> {
                started.countDown();
                if (!release.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Decision was not released");
                }
                return "Late response";
            });
            long id = orchestrator.createDecision(
                    new CreateDecisionRequest(2, "CARD_TRIGGER", "Choose")).decisionId();
            routing.routeDecision(id);
            assertThat(started.await(3, TimeUnit.SECONDS)).isTrue();
            activeGames.activate(other);
            activeGames.activate(games.findById(game.getId()).orElseThrow());
            release.countDown();
            eventually(() -> assertThat(orchestrator.getAllPendingDecisions()).singleElement()
                    .satisfies(item -> assertThat(item.status()).isEqualTo("PENDING")));
            assertThat(messages.list().items()).singleElement()
                    .satisfies(item -> assertThat(item.status()).isEqualTo("FAILED"));
        } finally {
            release.countDown();
            messages.deleteAll();
            queue.deleteAll(queue.findByGameSessionIdAndStatusInOrderByCreatedAtAscIdAsc(
                    game.getId(), List.of("PENDING", "WAITING")));
            activeGames.clearActiveGame();
            games.deleteById(game.getId());
            games.deleteById(other.getId());
        }
    }

    @Test
    void aiDecisionIsDeliveredOnceAndItsResponseIsRecorded() throws Exception {
            GameSession game = new GameSession();
            game.setSlotKey("orchestrator-delivery");
            Player player = new Player();
            player.setName("Delivery player");
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(2);
            state.setDisplayName("Delivery player");
            game.getPlayers().add(state);
            game = games.saveAndFlush(game);
            CountDownLatch started = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            try {
                activeGames.activate(game);
                seats.setHuman(2, false);
                seats.setOllamaModel(2, "decision-model");
                when(context.assembleContext(argThat(decision -> decision.playerSeat() == 2
                        && decision.decisionReason().equals("Choose a land")))).thenReturn("seat-specific prompt");
                when(ollama.generate(eq("decision-model"), any())).thenAnswer(invocation -> {
                    started.countDown();
                    if (!release.await(10, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Decision was not released");
                    }
                    return "Choose Plains";
                });
                long id = orchestrator.createDecision(new CreateDecisionRequest(2, "CARD_TRIGGER", "Choose a land"))
                        .decisionId();
                routing.routeDecision(id);
                assertThat(started.await(3, TimeUnit.SECONDS)).isTrue();
                DecisionView decision = orchestrator.getAllPendingDecisions().get(0);
                assertThat(decision.status()).isEqualTo("WAITING");
                assertThat(decision.messageQueueItemId()).isNotNull();
                assertThat(messages.list().items()).singleElement()
                        .satisfies(item -> assertThat(item.status()).isEqualTo("PENDING"));
                assertThatThrownBy(() -> routing.routeDecision(id))
                        .isInstanceOfSatisfying(ResponseStatusException.class,
                                error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
                assertThatThrownBy(() -> orchestrator.resolveDecision(id, new ResolveDecisionRequest("APPROVED", null, null)))
                        .isInstanceOfSatisfying(ResponseStatusException.class,
                                error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
                release.countDown();
                eventually(() -> assertThat(messages.list().items()).singleElement().satisfies(item -> {
                    assertThat(item.status()).isEqualTo("COMPLETED");
                    assertThat(item.adminMessage()).isEqualTo("Choose a land");
                    assertThat(item.move().comment()).isEqualTo("Choose Plains");
                }));
                orchestrator.resolveDecision(id, new ResolveDecisionRequest("APPROVED", null, null));
                assertThat(orchestrator.getPlayerDecisionHistory(2, 10)).singleElement()
                        .satisfies(entry -> assertThat(entry.decisionText()).isEqualTo("Choose Plains"));
            } finally {
                release.countDown();
                messages.deleteAll();
                activeGames.clearActiveGame();
                queue.deleteAll(queue.findByGameSessionIdAndStatusOrderByCreatedAtAsc(game.getId(), "PENDING"));
                history.deleteAll(history.findByGameSessionIdOrderByCreatedAtAsc(game.getId()));
                games.deleteById(game.getId());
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
