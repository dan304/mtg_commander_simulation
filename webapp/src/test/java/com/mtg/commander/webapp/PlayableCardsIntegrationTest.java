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
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.CardType;
import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.dto.OrchestratorDtos.ProposeCastSpellRequest;
import com.mtg.commander.dto.OrchestratorDtos.ProposeAttackRequest;
import com.mtg.commander.dto.OrchestratorDtos.ProposePhaseAdvanceRequest;
import com.mtg.commander.dto.OrchestratorDtos.ProposeTokenRequest;
import com.mtg.commander.dto.BattlefieldFeatureDtos.CreateTokenRequest;
import com.mtg.commander.dto.BattlefieldFeatureDtos.StackActionRequest;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.PreparedDeckRepository;
import com.mtg.commander.repository.CardTypeRepository;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.PreparedDeckManaExamples;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.ContextAssemblyService;
import com.mtg.commander.service.PublicGameEventService;
import com.mtg.commander.service.BattlefieldFeatureService;
import com.mtg.commander.service.ActionProposalService;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.service.AiMulliganService;
import com.mtg.commander.service.AiActionCallService;
import com.mtg.commander.service.CounterActionService;
import com.mtg.commander.service.AiLeaseService;
import com.mtg.commander.service.OrchestratorService;
import com.mtg.commander.service.LibrarySearchService;
import com.mtg.commander.service.SearchActionService;
import com.mtg.commander.repository.GameActionRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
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
import java.time.Duration;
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
    @Autowired ContextAssemblyService context;
    @Autowired PublicGameEventService publicEvents;
    @Autowired BattlefieldFeatureService battlefield;
    @Autowired ActionProposalService proposals;
    @Autowired AccessRecordService accessRecords;
    @Autowired AiMulliganService mulligans;
    @Autowired AiActionCallService actionCalls;
    @Autowired CounterActionService counters;
    @Autowired AiLeaseService aiLeases;
    @Autowired OrchestratorService orchestrator;
    @Autowired CardTypeRepository cardTypes;
    @Autowired com.mtg.commander.service.AiMemoryService memory;
    @Autowired SearchActionService searchActions;
    @Autowired GameActionRepository gameActions;
    @Autowired PlayerSearchActionController playerSearchController;
    @Autowired SearchActionController searchController;

    private void authenticateAs(String principal, String role) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                principal, null, List.of(new SimpleGrantedAuthority(role))));
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    private SearchActionService.Completion reviewSearch(long actionId, String outcome, String reason) {
        com.mtg.commander.model.GameAction action = gameActions.findById(actionId).orElseThrow();
        return searchActions.review(actionId, new SearchActionService.Review(
                activeGames.getActiveGame().getSlotKey(), action.getVersion(), outcome, reason,
                null, null, List.of(), List.of()));
    }

    @Test
    void humanSearchUsesSharedRequestsAndTwoApprovalsWithRetry() throws Exception {
        PlayerGameState player = player(40);
        GameCardInstance secret = card("Private search card", "", "Creature", "");
        secret.setOwner(player);
        player.getDeck().add(secret);
        long gameId = persist(player);
        activeGames.activate(games.findById(gameId).orElseThrow());
        seats.setHuman(1, true);
        seats.enablePin(1);
        authenticateAs("player-seat-1", "ROLE_PLAYER_SEAT_1");
        String slot = activeGames.getActiveGame().getSlotKey();
        LibrarySearchService.Spec options = new LibrarySearchService.Spec(
                "ALL", "", List.of(), true, "HAND", false, false, false);
        playerSearchController.request(new SearchActionService.Request(
                slot, 1, 1, 1, "Search spell", "Find a card", options));
        assertThat(orchestrator.getAllPendingDecisions()).isEmpty();
        SearchActionService.AdminView requested = searchActions.reviews(slot).get(0);
        assertThat(requested.action().state()).isEqualTo("PROPOSED");
        assertThat(requested.action().primary()).isEmpty();
        assertThat(requested.action().fallback()).isEmpty();
        assertThat(searchActions.pendingForHuman(slot, 1)).isEmpty();
        SearchActionService.Review grant = new SearchActionService.Review(
                slot, requested.action().version(), "APPROVE", "", 1, 10, List.of(), List.of());
        assertThatThrownBy(() -> searchController.review(requested.action().id(), grant))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("403");
        assertThatThrownBy(() -> playerSearchController.pending(slot, 2))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("403");
        authenticateAs("admin", "ROLE_HUMAN");
        searchController.review(requested.action().id(), grant);
        authenticateAs("player-seat-1", "ROLE_PLAYER_SEAT_1");
        SearchActionService.View leased = searchActions.pendingForHuman(slot, 1).get(0);
        long selectedId = leased.primary().get(0).id();
        playerSearchController.update(leased.id(), slot, 1,
                new SearchActionService.Selection(leased.version(), List.of(selectedId)));
        SearchActionService.View saved = searchActions.pendingForHuman(slot, 1).get(0);
        playerSearchController.complete(saved.id(), slot, 1,
                new PlayerSearchActionController.Completion(saved.version()));
        assertThat(games.findById(gameId).orElseThrow().getPlayerById(1).getHand()).isEmpty();
        assertThat(searchActions.pendingForHuman(slot, 1).get(0).state()).isEqualTo("RESPONDED");
        assertThatThrownBy(() -> searchActions.complete(slot, 1, saved.id(),
                gameActions.findById(saved.id()).orElseThrow().getVersion()))
                .isInstanceOf(ResponseStatusException.class);
        reviewSearch(saved.id(), "TRY_AGAIN", "Please confirm this selection");
        SearchActionService.View retry = searchActions.pendingForHuman(slot, 1).get(0);
        assertThat(retry.state()).isEqualTo("TRY_AGAIN");
        assertThat(retry.selected()).containsExactly(selectedId);
        searchActions.complete(slot, 1, retry.id(), retry.version());
        reviewSearch(saved.id(), "APPROVE", "");
        assertThat(games.findById(gameId).orElseThrow().getPlayerById(1).getHand())
                .extracting(GameCardInstance::getId).containsExactly(selectedId);
        assertThat(searchActions.pendingForHuman(slot, 1)).isEmpty();
        assertThat(orchestrator.getAllPendingDecisions()).isEmpty();
        assertThat(entityManager.createQuery(
                "select count(q) from AiAdminQueueItem q where q.gameSessionId = :game", Long.class)
                .setParameter("game", gameId).getSingleResult()).isZero();
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans = {false, true})
    void sharedSearchDismissalNeverMovesCards(boolean selectionSubmitted) {
        PlayerGameState player = player(40);
        GameCardInstance secret = card("Unmoved search card", "", "Creature", "");
        secret.setOwner(player);
        player.getDeck().add(secret);
        long gameId = persist(player);
        activeGames.activate(games.findById(gameId).orElseThrow());
        String slot = activeGames.getActiveGame().getSlotKey();
        AccessRequest request = searchActions.request(new SearchActionService.Request(slot, 1, 1, 1,
                "Search spell", "Find a card", new LibrarySearchService.Spec(
                        "ALL", "", List.of(), true, "HAND", false, false, false)));
        SearchActionService.View action = searchActions.reviews(slot).get(0).action();
        AccessLease lease = null;
        if (selectionSubmitted) {
            lease = accessRecords.approve(request.getId(), "admin", List.of(
                    new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, 1, 1, "LIBRARY", null,
                            Duration.ofMinutes(10), 1, List.of(), List.of()))).get(0);
            action = searchActions.pendingForAi(gameId, 1).get(0);
            aiLeases.submitSearchChoice(1, lease.getId(), List.of(action.primary().get(0).id()));
        }
        reviewSearch(action.id(), "DISMISS", "Search not permitted");
        assertThat(gameActions.findById(action.id()).orElseThrow().getState())
                .isEqualTo(com.mtg.commander.model.GameAction.State.DISMISSED);
        if (lease != null) {
            assertThat(lease.getStatus()).isEqualTo(com.mtg.commander.model.AccessLeaseStatus.REVOKED);
            assertThat(lease.getUsesConsumed()).isZero();
        }
        assertThat(games.findById(gameId).orElseThrow().getPlayerById(1).getHand()).isEmpty();
        assertThat(searchActions.reviews(slot)).isEmpty();
        assertThat(orchestrator.getAllPendingDecisions()).isEmpty();
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"HAND", "BATTLEFIELD", "LIBRARY_TOP", "LIBRARY_BOTTOM"})
    void approvedSearchExecutesOnlyReviewedEligibleChoices(String destination) {
        PlayerGameState player = player(40);
        for (String[] details : List.of(
                new String[] {"Legend", "Legendary Creature — Elf", "draw a card"},
                new String[] {"Ineligible", "Creature — Elf", "draw a card"},
                new String[] {"Relic", "Legendary Artifact", ""},
                new String[] {"Land", "Land", ""})) {
            GameCardInstance card = card(details[0], "", details[1], details[2]);
            card.setOwner(player);
            player.getDeck().add(card);
        }
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        CardType legendary = cardTypes.saveAndFlush(new CardType("Legendary", "SUPERTYPE"));
        CardType creature = cardTypes.saveAndFlush(new CardType("Creature", "CARD_TYPE"));
        CardType artifact = cardTypes.saveAndFlush(new CardType("Artifact", "CARD_TYPE"));
        String call = "{\"message\":\"Search\",\"actions\":[{\"type\":\"SEARCH_REQUEST\",\"data\":{"
                + "\"targetSeat\":1,\"amount\":2,\"sourceCardName\":\"Example\",\"reason\":\"Find cards\","
                + "\"search\":{\"mode\":\"FILTERED\",\"textFilter\":\"draw\",\"types\":[],"
                + "\"searchFirstHalf\":true,\"destination\":\"" + destination
                + "\",\"reveal\":true,\"shuffle\":true,\"tapped\":" + destination.equals("BATTLEFIELD") + "}}}]}";
        assertThat(actionCalls.process(1, call).text()).contains("awaits administrator review");
        AccessRequest request = accessRecords.listPendingRequests().get(0);
        assertThat(request.getSearchSpec()).contains(destination);
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, 1, 2, "LIBRARY", null,
                        Duration.ofMinutes(10), 1, List.of(legendary.getId(), creature.getId(), artifact.getId()),
                        List.of()))).get(0);
        actionCalls.process(1, "{\"message\":\"Inspect\",\"actions\":[{\"type\":\"PREVIEW_LIBRARY\","
                + "\"data\":{\"leaseId\":" + lease.getId() + "}}]}");
        entityManager.flush();
        entityManager.clear();
        assertThat(aiLeases.searchPreviews(id, 2)).isEmpty();
        AiLeaseService.SearchPreview preview = aiLeases.searchPreviews(id, 1).get(0);
        assertThat(preview.primary()).extracting(card -> card.name()).containsExactly("Legend");
        assertThat(preview.fallback()).extracting(card -> card.name()).containsExactly("Relic");
        assertThat(preview.fallbackLimit()).isEqualTo(1);
        long legendId = preview.primary().get(0).instanceId();
        long relicId = preview.fallback().get(0).instanceId();
        actionCalls.process(1, "{\"message\":\"Choose\",\"actions\":[{\"type\":\"SEARCH_CHOICE\","
                + "\"data\":{\"leaseId\":" + lease.getId() + ",\"cardIds\":[" + relicId + "," + legendId + "]}}]}");
        assertThat(orchestrator.getAllPendingDecisions()).isEmpty();
        assertThat(entityManager.createQuery(
                "select count(q) from AiAdminQueueItem q where q.gameSessionId = :game", Long.class)
                .setParameter("game", id).getSingleResult()).isZero();
        long proposal = searchActions.reviews(activeGames.getActiveGame().getSlotKey()).get(0).action().id();
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getDeck()).hasSize(4);
        reviewSearch(proposal, "APPROVE", "");
        entityManager.flush();
        entityManager.clear();
        PlayerGameState saved = games.findById(id).orElseThrow().getPlayerById(1);
        if ("HAND".equals(destination)) {
            assertThat(saved.getHand()).extracting(GameCardInstance::getId).containsExactly(relicId, legendId);
            assertThat(saved.getDeck()).hasSize(2);
        } else if ("BATTLEFIELD".equals(destination)) {
            assertThat(saved.getBattlefield()).extracting(GameCardInstance::getId).containsExactly(relicId, legendId);
            assertThat(saved.getBattlefield()).allMatch(GameCardInstance::isTapped);
        } else if ("LIBRARY_TOP".equals(destination)) {
            assertThat(saved.getDeck()).extracting(GameCardInstance::getId).startsWith(relicId, legendId);
        } else {
            assertThat(saved.getDeck()).extracting(GameCardInstance::getId).endsWith(relicId, legendId);
        }
        assertThat(publicEvents.recent(id)).extracting(event -> event.description())
                .anySatisfy(text -> assertThat(text).contains("Legend"));
        assertThatThrownBy(() -> reviewSearch(proposal, "APPROVE", "")).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void searchRejectsCheatingAndDoesNotUseLegacyQueueApproval() {
        PlayerGameState player = player(40);
        for (String type : List.of("Legendary Creature — Elf", "Creature — Elf", "Legendary Artifact")) {
            GameCardInstance card = card(type, "", type, "");
            card.setOwner(player);
            player.getDeck().add(card);
        }
        GameCardInstance hand = card("Hand", "", "Legendary Creature", "");
        hand.setOwner(player);
        player.getHand().add(hand);
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        CardType legendary = cardTypes.saveAndFlush(new CardType("Legendary", "SUPERTYPE"));
        LibrarySearchService.Spec spec = new LibrarySearchService.Spec("SECTION", "", List.of(), true,
                "HAND", false, false, false);
        AccessRequest request = accessRecords.createSearchRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SEARCH_AND_MOVE, "Example", "Search", 2, null), spec);
        assertThatThrownBy(() -> accessRecords.decideFromQueue(request.getId(), true, 2, ""))
                .isInstanceOf(ResponseStatusException.class);
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, 1, 2, "LIBRARY", null,
                        Duration.ofMinutes(10), 1, List.of(legendary.getId()), List.of()))).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        PlayerGameState saved = games.findById(id).orElseThrow().getPlayerById(1);
        long ineligible = saved.getDeck().get(1).getId();
        assertThatThrownBy(() -> aiLeases.validateSearchChoice(lease.getId(), 1, List.of(ineligible)))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> aiLeases.validateSearchChoice(lease.getId(), 1, List.of(saved.getHand().get(0).getId())))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> aiLeases.validateSearchChoice(lease.getId(), 2, List.of()))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(saved.getDeck()).hasSize(3);
    }

    @Test
    void unrestrictedSearchCanBeDeniedWithoutMovingOrRevealingCards() {
        PlayerGameState player = player(40);
        for (String type : List.of("Creature", "Instant")) {
            GameCardInstance card = card(type, "", type, "");
            card.setOwner(player);
            player.getDeck().add(card);
        }
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        AccessRequest request = accessRecords.createSearchRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SEARCH_AND_MOVE, "Example", "Search", 1, null),
                new LibrarySearchService.Spec("SECTION", "", List.of(), true, "HAND", false, false, false));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, 1, 1, "LIBRARY", null,
                        Duration.ofMinutes(10), 1, List.of(), List.of()))).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        AiLeaseService.SearchPreview preview = aiLeases.searchPreviews(id, 1).get(0);
        assertThat(preview.primary()).hasSize(2);
        long cardId = preview.primary().get(1).instanceId();
        long proposal = aiLeases.submitSearchChoice(1, lease.getId(), List.of(cardId)).getId();
        reviewSearch(proposal, "TRY_AGAIN", "Not permitted");
        entityManager.flush();
        entityManager.clear();
        PlayerGameState saved = games.findById(id).orElseThrow().getPlayerById(1);
        assertThat(saved.getDeck()).hasSize(2);
        assertThat(saved.getHand()).isEmpty();
        long secondProposal = aiLeases.submitSearchChoice(1, lease.getId(), List.of(cardId)).getId();
        reviewSearch(secondProposal, "APPROVE", "");
        entityManager.flush();
        entityManager.clear();
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getHand())
                .extracting(GameCardInstance::getId).containsExactly(cardId);
        assertThat(publicEvents.recent(id)).noneMatch(event -> event.description().contains("revealed"));
    }

    @Test
    void staleSearchCannotBeApprovedAfterLibraryChanges() {
        PlayerGameState player = player(40);
        for (String type : List.of("Creature", "Instant")) {
            GameCardInstance card = card(type, "", type, "");
            card.setOwner(player);
            player.getDeck().add(card);
        }
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        AccessRequest request = accessRecords.createSearchRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SEARCH_AND_MOVE, "Example", "Search", 1, null),
                new LibrarySearchService.Spec("SECTION", "", List.of(), true, "HAND", false, false, false));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, 1, 1, "LIBRARY", null,
                        Duration.ofMinutes(10), 1, List.of(), List.of()))).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        PlayerGameState saved = games.findById(id).orElseThrow().getPlayerById(1);
        long proposal = aiLeases.submitSearchChoice(1, lease.getId(), List.of(saved.getDeck().get(0).getId())).getId();
        saved.getDeck().remove(1);
        entityManager.flush();
        assertThat(aiLeases.searchPreviews(id, 1).get(0).stale()).isTrue();
        assertThat(aiLeases.searchPreviews(id, 1).get(0).primary()).isEmpty();
        assertThatThrownBy(() -> reviewSearch(proposal, "APPROVE", "")).isInstanceOf(ResponseStatusException.class);
        assertThat(saved.getHand()).isEmpty();
    }

    @Test
    void searchPreviewIsPrivateToRequesterWhenTargetingAnotherSeat() {
        PlayerGameState requester = player(40);
        PlayerGameState target = player(40);
        target.setPlayerId(2);
        GameCardInstance card = card("Target secret", "", "Land — Forest", "");
        card.setOwner(target);
        target.getDeck().add(card);
        GameSession game = new GameSession();
        game.setSlotKey("cross-seat-search");
        requester.setGameSession(game);
        target.setGameSession(game);
        game.getPlayers().addAll(List.of(requester, target));
        long id = games.saveAndFlush(game).getId();
        entityManager.clear();
        activeGames.activate(games.findById(id).orElseThrow());
        AccessRequest request = accessRecords.createSearchRequest(new AccessRecordService.NewRequest(
                1, 2, AccessScope.SEARCH_AND_MOVE, "Example", "Search opponent library", 1, null),
                new LibrarySearchService.Spec("SECTION", "", List.of(), true, "HAND", false, false, false));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, 2, 1, "LIBRARY", null,
                        Duration.ofMinutes(10), 1, List.of(), List.of()))).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        assertThat(aiLeases.searchPreviews(id, 2)).isEmpty();
        AiLeaseService.SearchPreview preview = aiLeases.searchPreviews(id, 1).get(0);
        long proposal = aiLeases.submitSearchChoice(1, lease.getId(),
                List.of(preview.primary().get(0).instanceId())).getId();
        reviewSearch(proposal, "APPROVE", "");
        entityManager.flush();
        entityManager.clear();
        GameSession saved = games.findById(id).orElseThrow();
        assertThat(saved.getPlayerById(1).getHand()).isEmpty();
        assertThat(saved.getPlayerById(2).getHand()).extracting(GameCardInstance::getName)
                .containsExactly("Target secret");
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"expired", "revoked"})
    void searchApprovalRejectsExpiredOrRevokedLease(String state) {
        PlayerGameState player = player(40);
        GameCardInstance card = card("Card", "", "Creature", "");
        card.setOwner(player);
        player.getDeck().add(card);
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        AccessRequest request = accessRecords.createSearchRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SEARCH_AND_MOVE, "Example", "Search", 1, null),
                new LibrarySearchService.Spec("SECTION", "", List.of(), true, "HAND", false, false, false));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, 1, 1, "LIBRARY", null,
                        Duration.ofMinutes(10), 1, List.of(), List.of()))).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        long proposal = aiLeases.submitSearchChoice(1, lease.getId(),
                List.of(games.findById(id).orElseThrow().getPlayerById(1).getDeck().get(0).getId())).getId();
        if ("revoked".equals(state)) {
            accessRecords.revoke(lease.getId());
        } else {
            lease.setExpiresAt(java.time.Instant.now().minusSeconds(1));
            entityManager.flush();
        }
        assertThat(aiLeases.searchPreviews(id, 1)).isEmpty();
        assertThatThrownBy(() -> reviewSearch(proposal, "APPROVE", "")).isInstanceOf(ResponseStatusException.class);
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getHand()).isEmpty();
    }

    @Test
    void searchCanApproveOneHundredCardsWithoutTruncatingReview() {
        PlayerGameState player = player(40);
        for (int i = 0; i < 100; i++) {
            GameCardInstance card = card("Long card name for a search choice number " + i + " example", "", "Land", "");
            card.setOwner(player);
            player.getDeck().add(card);
        }
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        AccessRequest request = accessRecords.createSearchRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SEARCH_AND_MOVE, "Example", "Search", 100, null),
                new LibrarySearchService.Spec("FILTERED", "", List.of("Land"), true,
                        "HAND", false, false, false));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, 1, 100, "LIBRARY", null,
                        Duration.ofMinutes(10), 1, List.of(), List.of()))).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        List<Long> choices = aiLeases.searchPreviews(id, 1).get(0).primary().stream()
                .map(card -> card.instanceId()).toList();
        assertThat(choices).hasSize(100);
        long proposal = aiLeases.submitSearchChoice(1, lease.getId(), choices).getId();
        assertThat(searchActions.reviews(activeGames.getActiveGame().getSlotKey()).get(0)
                .action().selectedCards()).hasSize(100);
        assertThat(orchestrator.getAllPendingDecisions()).isEmpty();
        reviewSearch(proposal, "APPROVE", "");
        entityManager.flush();
        entityManager.clear();
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getHand()).hasSize(100);
    }

    @Test
    void searchRejectsTooManyFallbackChoicesAndDuplicateCards() {
        PlayerGameState player = player(40);
        for (int i = 0; i < 3; i++) {
            GameCardInstance card = card("Card " + i, "", "Creature", i == 0 ? "draw" : "");
            card.setOwner(player);
            player.getDeck().add(card);
        }
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        AccessRequest request = accessRecords.createSearchRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SEARCH_AND_MOVE, "Example", "Search", 2, null),
                new LibrarySearchService.Spec("FILTERED", "draw", List.of(), true,
                        "HAND", false, false, false));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SEARCH_AND_MOVE, 1, 2, "LIBRARY", null,
                        Duration.ofMinutes(10), 1, List.of(), List.of()))).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        AiLeaseService.SearchPreview preview = aiLeases.searchPreviews(id, 1).get(0);
        long first = preview.primary().get(0).instanceId();
        long fallbackA = preview.fallback().get(0).instanceId();
        long fallbackB = preview.fallback().get(1).instanceId();
        assertThat(preview.fallbackLimit()).isEqualTo(1);
        assertThatThrownBy(() -> aiLeases.validateSearchChoice(lease.getId(), 1, List.of(fallbackA, fallbackB)))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> aiLeases.validateSearchChoice(lease.getId(), 1, List.of(first, first)))
                .isInstanceOf(ResponseStatusException.class);
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(value = AccessScope.class, names = {"SCRY", "SURVEIL"})
    void approvedLibraryChoiceMovesOnlyPreviewedCards(AccessScope scope) {
        PlayerGameState player = player(40);
        for (int i = 0; i < 3; i++) {
            GameCardInstance card = card("Library " + i, "", "Creature", "");
            card.setOwner(player);
            player.getDeck().add(card);
        }
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(
                1, 1, scope, "Example", "Inspect cards", 2, null));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(scope, 1, 2, "LIBRARY",
                        null, Duration.ofMinutes(10), 1))).get(0);
        assertThat(actionCalls.process(1, "{\"message\":\"Inspect\",\"actions\":["
                + "{\"type\":\"PREVIEW_LIBRARY\",\"data\":{\"leaseId\":" + lease.getId() + "}}]}")
                .text()).contains("ready for the next prompt");
        entityManager.flush();
        entityManager.clear();
        assertThat(aiLeases.libraryPreviews(id, 2)).isEmpty();
        var preview = aiLeases.libraryPreviews(id, 1).get(0);
        long first = preview.cards().get(0).instanceId();
        long second = preview.cards().get(1).instanceId();
        assertThat(actionCalls.process(1, "{\"message\":\"Choose\",\"actions\":["
                + "{\"type\":\"LIBRARY_CHOICE\",\"data\":{\"leaseId\":" + lease.getId()
                + ",\"keepOnTop\":[" + second + "],\"other\":[" + first + "]}}]}")
                .text()).contains("awaits administrator review");
        long proposal = orchestrator.getAllPendingDecisions().stream().filter(DecisionView::actionProposal)
                .findFirst().orElseThrow().id();
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getDeck()).hasSize(3);
        proposals.approveActionProposal(proposal);
        entityManager.flush();
        entityManager.clear();
        PlayerGameState saved = games.findById(id).orElseThrow().getPlayerById(1);
        assertThat(saved.getDeck().get(0).getId()).isEqualTo(second);
        if (scope == AccessScope.SCRY) {
            assertThat(saved.getDeck().get(2).getId()).isEqualTo(first);
        } else {
            assertThat(saved.getGraveyard()).extracting(GameCardInstance::getId).containsExactly(first);
        }
        assertThatThrownBy(() -> proposals.approveActionProposal(proposal)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void libraryChoiceRejectsUnpreviewedCardsAndStaleOrder() {
        PlayerGameState player = player(40);
        for (int i = 0; i < 3; i++) {
            GameCardInstance card = card("Library " + i, "", "Creature", "");
            card.setOwner(player);
            player.getDeck().add(card);
        }
        GameCardInstance hand = card("Hand", "", "Creature", "");
        hand.setOwner(player);
        player.getHand().add(hand);
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SURVEIL, "Example", "Inspect cards", 2, null));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SURVEIL, 1, 2, "LIBRARY",
                        null, Duration.ofMinutes(10), 1))).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        PlayerGameState saved = games.findById(id).orElseThrow().getPlayerById(1);
        long first = saved.getDeck().get(0).getId();
        long second = saved.getDeck().get(1).getId();
        assertThatThrownBy(() -> aiLeases.validateLibraryChoice(lease.getId(), 1, List.of(first),
                List.of(saved.getHand().get(0).getId()))).isInstanceOf(ResponseStatusException.class);
        java.util.Collections.swap(saved.getDeck(), 0, 1);
        assertThatThrownBy(() -> aiLeases.validateLibraryChoice(lease.getId(), 1, List.of(first),
                List.of(second))).isInstanceOf(ResponseStatusException.class);
        assertThat(saved.getGraveyard()).isEmpty();
    }

    @Test
    void staleLibraryChoiceCannotBeApproved() {
        PlayerGameState player = player(40);
        for (int i = 0; i < 3; i++) {
            GameCardInstance card = card("Library " + i, "", "Creature", "");
            card.setOwner(player);
            player.getDeck().add(card);
        }
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SURVEIL, "Example", "Inspect cards", 2, null));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.SURVEIL, 1, 2, "LIBRARY",
                        null, Duration.ofMinutes(10), 1))).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        PlayerGameState saved = games.findById(id).orElseThrow().getPlayerById(1);
        long first = saved.getDeck().get(0).getId();
        long second = saved.getDeck().get(1).getId();
        long proposal = proposals.proposeLibraryChoice(1, lease.getId(), List.of(second), List.of(first))
                .decisionId();
        saved.getDeck().remove(0);
        entityManager.flush();
        assertThatThrownBy(() -> proposals.approveActionProposal(proposal)).isInstanceOf(ResponseStatusException.class);
        assertThat(saved.getGraveyard()).isEmpty();
    }

    @Test
    void mulliganChoiceIsPersistedAndOnlyMovesCardsAfterApproval() {
        PlayerGameState player = player(40);
        player.setMulliganCount(3);
        for (int i = 0; i < 7; i++) {
            GameCardInstance handCard = card("Hand " + i, "", "Creature", "");
            handCard.setOwner(player);
            player.getHand().add(handCard);
            GameCardInstance deckCard = card("Deck " + i, "", "Creature", "");
            deckCard.setOwner(player);
            player.getDeck().add(deckCard);
        }
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        long chosen = games.findById(id).orElseThrow().getPlayerById(1).getHand().get(0).getId();
        mulligans.bottom(1, List.of(chosen));
        entityManager.flush();
        entityManager.clear();
        assertThat(mulligans.status(1).selectedCards()).extracting(AiMulliganService.ChoiceCard::id)
                .containsExactly(chosen);
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getHand()).hasSize(7);
        mulligans.decide(1, true);
        entityManager.flush();
        entityManager.clear();
        PlayerGameState saved = games.findById(id).orElseThrow().getPlayerById(1);
        assertThat(saved.getHand()).hasSize(6);
        assertThat(saved.getDeck().get(saved.getDeck().size() - 1).getId()).isEqualTo(chosen);
        assertThatThrownBy(() -> mulligans.decide(1, true)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void approvedDrawLeasePersistsTheCardMoveAndCannotBeReplayed() {
        PlayerGameState player = player(40);
        GameCardInstance top = card("Top card", "{U}", "Instant", "");
        top.setOwner(player);
        player.getDeck().add(top);
        long id = persist(player);
        GameSession game = games.findById(id).orElseThrow();
        activeGames.activate(game);
        AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.DRAW, "Example", "Draw one", 1, null));
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.DRAW, 1, 1, "LIBRARY",
                        null, Duration.ofMinutes(10), 1))).get(0);

        String call = "{\"message\":\"Draw\",\"actions\":[{\"type\":\"USE_DRAW_LEASE\",\"data\":{\"leaseId\":"
                + lease.getId() + ",\"amount\":1}}]}";
        assertThat(actionCalls.process(1, call).text()).contains("moved 1 card(s)");
        entityManager.flush();
        entityManager.clear();
        GameSession saved = games.findById(id).orElseThrow();
        assertThat(saved.getPlayerById(1).getDeck()).isEmpty();
        assertThat(saved.getPlayerById(1).getHand()).extracting(GameCardInstance::getName).containsExactly("Top card");
        assertThatThrownBy(() -> actionCalls.process(1, call)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void approvedSpellProposalMovesCardOnceAndRecordsManualResolution() {
        PlayerGameState player = player(40);
        hand(player, "Example Instant", "{U}", "Instant");
        land(player, "Island");
        long id = persist(player);
        GameSession game = games.findById(id).orElseThrow();
        activeGames.activate(game);
        long decision = proposals.proposeCastSpell(1,
                new ProposeCastSpellRequest("Example Instant", null, "Example")).decisionId();
        assertThat(game.getPlayerById(1).getHand()).hasSize(1);
        proposals.approveActionProposal(decision);
        entityManager.flush();
        entityManager.clear();
        GameSession reloaded = games.findById(id).orElseThrow();
        assertThat(reloaded.getPlayerById(1).getHand()).isEmpty();
        assertThat(reloaded.getPlayerById(1).getLands()).allMatch(GameCardInstance::isTapped);
        assertThat(reloaded.getPlayerById(1).getGraveyard())
                .extracting(GameCardInstance::getName).containsExactly("Example Instant");
        assertThat(publicEvents.recent(id)).extracting(event -> event.description())
                .anySatisfy(text -> assertThat(text).contains("manual resolution"));
        assertThatThrownBy(() -> proposals.approveActionProposal(decision)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void approvedAttackAndPhaseChangeUpdateTheSavedGame() {
        PlayerGameState first = player(40);
        GameCardInstance attacker = card("Attacker", "{1}", "Creature", "");
        attacker.setOwner(first);
        first.getBattlefield().add(attacker);
        PlayerGameState second = player(40);
        second.setPlayerId(2);
        GameSession game = new GameSession();
        game.setSlotKey("proposal-test");
        for (PlayerGameState state : List.of(first, second)) {
            state.setGameSession(game);
            game.getPlayers().add(state);
        }
        game.setCurrentPlayer(first);
        game = games.saveAndFlush(game);
        activeGames.activate(game);
        long id = game.getId();
        long attack = proposals.proposeAttack(1,
                new ProposeAttackRequest(List.of(attacker.getId()), 2, "Attack")).decisionId();
        proposals.approveActionProposal(attack);
        long phase = proposals.proposePhaseAdvance(1, new ProposePhaseAdvanceRequest("MAIN_PHASE_2", "Continue"))
                .decisionId();
        proposals.approveActionProposal(phase);
        entityManager.flush();
        entityManager.clear();
        GameSession saved = games.findById(id).orElseThrow();
        assertThat(saved.getCurrentPhase()).isEqualTo("Main 2");
        assertThat(saved.getPlayerById(1).getBattlefield().get(0).isTapped()).isTrue();
    }

    @Test
    void tokenProposalRequiresApprovalAndPreservesDetails() {
        long id = persist(player(40));
        activeGames.activate(games.findById(id).orElseThrow());
        CreateTokenRequest token = new CreateTokenRequest(1, null, false, "Angel", "12", "13",
                List.of("White"),
                List.of("flying", "lifelink", "trample", "deathtouch", "haste"),
                List.of("Angel", "Creature"), false, 3);
        long decision = proposals.proposeTokens(1, new ProposeTokenRequest(token, "Create tokens")).decisionId();
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getBattlefield()).isEmpty();
        proposals.approveActionProposal(decision);
        entityManager.flush();
        entityManager.clear();
        List<GameCardInstance> created = games.findById(id).orElseThrow().getPlayerById(1).getBattlefield();
        assertThat(created).hasSize(3).allSatisfy(card -> {
            assertThat(card.isToken()).isTrue();
            assertThat(card.isTapped()).isFalse();
            assertThat(card.getColours()).containsExactly("White");
            assertThat(card.getName()).isEqualTo("Angel");
            assertThat(card.getPower()).isEqualTo("12");
            assertThat(card.getToughness()).isEqualTo("13");
            assertThat(card.getTypeLine()).contains("Angel", "Creature");
            assertThat(card.getText()).contains("flying", "lifelink", "trample", "deathtouch", "haste");
        });
        assertThatThrownBy(() -> proposals.approveActionProposal(decision)).isInstanceOf(ResponseStatusException.class);
        long rejected = proposals.proposeTokens(1, new ProposeTokenRequest(token, "Rejected")).decisionId();
        proposals.rejectActionProposal(rejected, "Not approved");
        assertThatThrownBy(() -> proposals.approveActionProposal(rejected)).isInstanceOf(ResponseStatusException.class);
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getBattlefield()).hasSize(3);
        CreateTokenRequest wrongSeat = new CreateTokenRequest(2, null, false, "Angel", "1", "1",
                List.of(), List.of(), List.of("Creature"), false, 1);
        assertThatThrownBy(() -> proposals.proposeTokens(1, new ProposeTokenRequest(wrongSeat, "")))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void tokenOperationsPersistPublicEventsWithoutPublishingCardDetails() {
        long id = persist(player(40));
        GameSession game = games.findById(id).orElseThrow();
        activeGames.activate(game);
        battlefield.createTokens("playable-test", new CreateTokenRequest(1, null, false,
                "Spirit", "1", "1", List.of(), List.of(), List.of("Creature"), false, 2));
        Long tokenId = game.getPlayerById(1).getBattlefield().get(0).getId();
        battlefield.actOnStack("playable-test", new StackActionRequest(tokenId, 2, "TAP",
                false, null, null, 0, null));
        entityManager.flush();
        entityManager.clear();

        assertThat(publicEvents.recent(id)).extracting(event -> event.description())
                .containsExactly("Player 1 created 2 battlefield token(s).",
                        "Battlefield token action TAP affected 2 token(s).");
    }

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
        publicEvents.addManual("playable-endpoint", "Player 2 drew a card");
        GameSession otherGame = new GameSession();
        otherGame.setSlotKey("playable-other");
        otherGame = games.saveAndFlush(otherGame);
        publicEvents.recordAutomatic(otherGame, "Another game's public event");
        assertThatThrownBy(() -> publicEvents.addManual("playable-other", "Wrong game"))
                .isInstanceOf(ResponseStatusException.class);
        String prompt = context.assembleMessage(game.getId(), 1, "Choose a card");
        assertThat(prompt).contains("Playable Cards (mana estimate, independently assessed):",
                "\"name\":\"Llanowar Elves\"", "\"mana\":{\"G\":1}", "not legal-action checks",
                "Player 2 drew a card")
                .doesNotContain("Other player's spell", "Another game's public event");
        assertThat(prompt.substring(prompt.indexOf("Playable Cards"), prompt.indexOf("These are estimates")))
                .doesNotContain("Hidden");
        String decisionPrompt = context.assembleContext(new DecisionView(1L, game.getId(), 1,
                "PLAYER_ACTION", "Choose a card", "PENDING", null, null, null));
        assertThat(decisionPrompt).contains("\"name\":\"Llanowar Elves\"", "\"mana\":{\"G\":1}")
                .doesNotContain("Other player's spell");
        mvc.perform(get("/api/ai/v1/me/playable-cards")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/ai/v1/me/playable-cards").header("X-Api-Key", "invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void viewedHandIsRememberedUntilFourTurnsHavePassed() {
        PlayerGameState viewer = player(40);
        PlayerGameState opponent = new PlayerGameState();
        Player opponentPlayer = new Player();
        opponentPlayer.setName("Opponent");
        opponent.setPlayer(opponentPlayer);
        opponent.setPlayerId(2);
        opponent.setDisplayName("Opponent");
        opponent.setLifePoints(40);
        GameCardInstance secret = card("Secret card", "{R}", "Instant", "");
        secret.setOwner(opponent);
        opponent.getHand().add(secret);
        GameSession game = new GameSession();
        game.setSlotKey("playable-test");
        viewer.setGameSession(game);
        opponent.setGameSession(game);
        game.getPlayers().add(viewer);
        game.getPlayers().add(opponent);
        long id = games.saveAndFlush(game).getId();
        entityManager.clear();
        activeGames.activate(games.findById(id).orElseThrow());

        assertThat(actionCalls.process(1, "{\"message\":\"Look\",\"actions\":[{\"type\":\"HAND_VIEW_REQUEST\","
                + "\"data\":{\"targetSeat\":2,\"amount\":1,\"sourceCardName\":\"Source\",\"reason\":\"scout\"}}]}")
                .text()).contains("awaits administrator review");
        AccessRequest request = accessRecords.listPendingRequests().get(0);
        AccessLease lease = accessRecords.approve(request.getId(), "admin", List.of(
                new AccessRecordService.GrantDefinition(AccessScope.HAND_VIEW, 2, 1, "HAND", null,
                        Duration.ofMinutes(10), 1))).get(0);
        String used = actionCalls.process(1, "{\"message\":\"Use\",\"actions\":[{\"type\":\"USE_VIEW_LEASE\","
                + "\"data\":{\"leaseId\":" + lease.getId() + "}}]}").text();
        assertThat(used).contains("Viewed 1 card(s)").doesNotContain("Secret card");
        entityManager.flush();

        assertThat(memory.getRecentRevealedInformation(id, 1)).extracting(item -> item.cardName())
                .containsExactly("Secret card");
        assertThat(memory.getRecentRevealedInformation(id, 2)).isEmpty();
        memory.markOutdated(id, 4);
        assertThat(memory.getRecentRevealedInformation(id, 1)).hasSize(1);
        memory.markOutdated(id, 5);
        assertThat(memory.getRecentRevealedInformation(id, 1)).isEmpty();
    }

    @Test
    void choiceDecisionExecutesOnlyAfterApprovalOfTheMatchingRequest() {
        PlayerGameState player = player(40);
        GameCardInstance creature = card("Counter target", "", "Creature", "");
        creature.setOwner(player);
        player.getBattlefield().add(creature);
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        long creatureId = games.findById(id).orElseThrow().getPlayerById(1).getBattlefield().get(0).getId();
        var decision = orchestrator.createChoiceDecision(new com.mtg.commander.dto.OrchestratorDtos
                .CreateChoiceDecisionRequest(1, "Pick one", List.of(
                new com.mtg.commander.dto.OrchestratorDtos.ChoiceOption("TREASURE", 2, null, null, null, null,
                        null, null, null),
                new com.mtg.commander.dto.OrchestratorDtos.ChoiceOption("COUNTERS", 3, null, null, null, null,
                        null, null, "+1/+1"))), null);
        DecisionView view = orchestrator.getAllPendingDecisions().stream()
                .filter(item -> item.id().equals(decision.decisionId())).findFirst().orElseThrow();
        assertThat(view.decisionType()).isEqualTo("CHOICE");
        assertThat(view.choiceOptions()).hasSize(2);

        actionCalls.process(1, "{\"message\":\"Counters\",\"actions\":["
                + "{\"type\":\"CHOOSE_OPTION\",\"data\":{\"optionNumber\":2,\"reasoning\":\"grow\"}},"
                + "{\"type\":\"ADD_COUNTERS\",\"data\":{\"cardInstanceId\":" + creatureId
                + ",\"counterType\":\"+1/+1\",\"amount\":3,\"reasoning\":\"grow\"}}]}", view.choiceOptions());
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getBattlefield().get(0).getCounters()).isEmpty();
        String slot = games.findById(id).orElseThrow().getSlotKey();
        var request = counters.reviews(slot).getFirst().action();
        counters.review(request.id(), new CounterActionService.Review(slot, request.version(), true, ""));
        entityManager.flush();
        entityManager.clear();
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getBattlefield().get(0).getCounters())
                .extracting(counter -> counter.getName() + ":" + counter.getAmount()).containsExactly("+1/+1:3");
    }

    @Test
    void treasureTokensAreNotCreatures() {
        PlayerGameState player = player(40);
        long id = persist(player);
        activeGames.activate(games.findById(id).orElseThrow());
        battlefield.createTokens("playable-test", new CreateTokenRequest(1, null, false, "Treasure", "0", "0",
                List.of(), List.of("Add mana"), List.of("Artifact", "Treasure"), false, 2));
        entityManager.flush();
        entityManager.clear();
        assertThat(games.findById(id).orElseThrow().getPlayerById(1).getBattlefield())
                .extracting(GameCardInstance::getTypeLine).containsExactly("Artifact Treasure", "Artifact Treasure");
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
