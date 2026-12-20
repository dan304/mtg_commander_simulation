package com.mtg.commander.webapp;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.OrchestratorDtos.ResolveDecisionRequest;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.HumanScryService;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.HumanInteractionService;
import com.mtg.commander.service.HumanInteractionService.Actor;
import com.mtg.commander.service.ActionProposalService;
import com.mtg.commander.service.OrchestratorService;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.model.AiAdminQueueItem;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.mock.web.MockHttpServletRequest;
import java.time.Instant;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:human_scry;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@Transactional
class HumanScryIntegrationTest {
    @Autowired GameSessionRepository games;
    @Autowired PlayerSeatService seats;
    @Autowired HumanScryService scries;
    @Autowired GameStateService states;
    @Autowired ActiveGameService activeGames;
    @Autowired EntityManager entityManager;
    @Autowired HumanInteractionService interactions;
    @Autowired ActionProposalService proposals;
    @Autowired OrchestratorService orchestrator;
    @Autowired PlayerMessageController playerMessages;
    @Autowired AiAdminQueueItemRepository messages;
    @Autowired PlayerInteractionController playerInteractions;

    @Test
    void humanDrawWaitsForApprovalAndScryDeliversOnlyAfterApproval() {
        GameSession game = interactionGame("human-approval");
        seats.setAdminControlled(1, true);
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanInteractionService.Request draw = interaction("human-approval", game.getVersion(), "DRAW", 1,
                library, List.of());
        HumanInteractionService.Result pending = interactions.submit(draw, Actor.ADMIN, false);
        assertThat(pending.status()).isEqualTo("PENDING");
        assertThat(game.getPlayers().get(0).getDeck()).hasSize(3);
        assertThat(game.getPlayers().get(0).getHand()).isEmpty();
        assertThat(orchestrator.getAllPendingDecisions("human-approval")).hasSize(1);
        proposals.approveActionProposal(pending.decisionId());
        entityManager.flush();
        assertThat(game.getPlayers().get(0).getHand()).extracting(GameCardInstance::getId)
                .containsExactly(library.get(0));
        long version = game.getVersion();
        List<Long> remaining = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanInteractionService.Result scry = interactions.submit(
                interaction("human-approval", version, "SCRY", 1, remaining, null), Actor.ADMIN, false);
        assertThat(scries.pending("human-approval", 1)).isEmpty();
        proposals.approveActionProposal(scry.decisionId());
        assertThat(scries.pending("human-approval", 1)).hasSize(1);
    }

    @Test
    void pinPlayerDrawWaitsForApprovalEvenWithOldAdminSkipSessionFlag() {
        GameSession game = interactionGame("human-pin-approval");
        seats.enablePin(1);
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "player-seat-1", null, List.of(new SimpleGrantedAuthority("ROLE_PLAYER_SEAT_1"))));
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        servletRequest.getSession(true).setAttribute(AdminControlController.SKIP_APPROVAL, true);
        try {
            HumanInteractionService.Result result = playerInteractions.submit(
                    interaction("human-pin-approval", game.getVersion(), "DRAW", 1, library, List.of()), servletRequest);
            assertThat(result.status()).isEqualTo("PENDING");
            assertThat(result.playerState()).isNull();
            assertThat(game.getPlayers().get(0).getDeck()).extracting(GameCardInstance::getId)
                    .containsExactlyElementsOf(library);
            assertThat(game.getPlayers().get(0).getHand()).isEmpty();
            assertThat(orchestrator.getAllPendingDecisions("human-pin-approval"))
                    .extracting(item -> item.id()).contains(result.decisionId());
            assertThat(playerMessages.list(1)).isEmpty();
            proposals.approveActionProposal(result.decisionId());
            assertThat(game.getPlayers().get(0).getHand()).extracting(GameCardInstance::getId)
                    .containsExactly(library.get(0));
            assertThat(playerMessages.list(1)).extracting(PlayerMessageController.Message::message)
                    .singleElement().asString().contains("approved", "Reload the game");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void rejectedPinInteractionNotifiesPlayerWithoutChangingCards() {
        GameSession game = interactionGame("human-pin-rejected");
        seats.enablePin(1);
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "player-seat-1", null, List.of(new SimpleGrantedAuthority("ROLE_PLAYER_SEAT_1"))));
        try {
            HumanInteractionService.Result result = playerInteractions.submit(
                    interaction("human-pin-rejected", game.getVersion(), "DRAW", 1, library, List.of()),
                    new MockHttpServletRequest());
            assertThat(playerMessages.list(1)).isEmpty();
            proposals.rejectActionProposal(result.decisionId(), "Not yet");
            assertThat(game.getPlayers().get(0).getDeck()).extracting(GameCardInstance::getId)
                    .containsExactlyElementsOf(library);
            assertThat(game.getPlayers().get(0).getHand()).isEmpty();
            assertThat(playerMessages.list(1)).extracting(PlayerMessageController.Message::message)
                    .singleElement().asString().contains("rejected", "Not yet", "Reload the game");
            long messageId = playerMessages.list(1).get(0).id();
            playerMessages.acknowledge(messageId,
                    new PlayerMessageController.Acknowledgement(1, "human-pin-rejected"));
            entityManager.flush();
            assertThat(playerMessages.list(1)).isEmpty();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void orchestratorRejectionNotifiesControlledAdminSeat() {
        GameSession game = interactionGame("human-admin-rejected");
        seats.setAdminControlled(1, true);
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "admin", null, List.of(new SimpleGrantedAuthority("ROLE_HUMAN"))));
        try {
            HumanInteractionService.Result result = playerInteractions.submit(
                    interaction("human-admin-rejected", game.getVersion(), "DRAW", 1, library, List.of()),
                    new MockHttpServletRequest());
            orchestrator.resolveDecision(result.decisionId(), new ResolveDecisionRequest("REJECTED", "No", null));
            assertThat(playerMessages.list(1)).extracting(PlayerMessageController.Message::message)
                    .singleElement().asString().contains("rejected", "Reload the game");
            assertThat(game.getPlayers().get(0).getHand()).isEmpty();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void staleApprovalDoesNotNotifyOrRemovePendingDecision() {
        GameSession game = interactionGame("human-stale-approval");
        seats.enablePin(1);
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "player-seat-1", null, List.of(new SimpleGrantedAuthority("ROLE_PLAYER_SEAT_1"))));
        try {
            HumanInteractionService.Result result = playerInteractions.submit(
                    interaction("human-stale-approval", game.getVersion(), "DRAW", 1, library, List.of()),
                    new MockHttpServletRequest());
            game.setTurnNumber(game.getTurnNumber() + 1);
            entityManager.flush();
            assertThatThrownBy(() -> proposals.approveActionProposal(result.decisionId()))
                    .isInstanceOf(ResponseStatusException.class).hasMessageContaining("version changed");
            assertThat(playerMessages.list(1)).isEmpty();
            assertThat(orchestrator.getAllPendingDecisions("human-stale-approval")).hasSize(1);
            assertThat(game.getPlayers().get(0).getHand()).isEmpty();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void pinPlayerCannotUseSkipModeInService() {
        assertThatThrownBy(() -> interactions.submit(null, Actor.AUTHENTICATED_PLAYER, true))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("administrator control");
    }

    @Test
    void skipDrawReturnsAuthoritativeStateAndSeatMustBeControlled() {
        GameSession game = interactionGame("human-skip");
        seats.setAdminControlled(1, true);
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        long previous = game.getVersion();
        HumanInteractionService.Result result = interactions.submit(
                interaction("human-skip", previous, "DRAW", 2, library, List.of()), Actor.ADMIN, true);
        assertThat(result.status()).isEqualTo("COMPLETED");
        assertThat(result.gameVersion()).isGreaterThan(previous);
        assertThat(result.playerState().handIds()).containsExactly(library.get(0), library.get(1));
        assertThat(result.playerState().libraryIds()).containsExactly(library.get(2));
        assertThat(orchestrator.getAllPendingDecisions("human-skip")).isEmpty();
    }

    @Test
    void anonymousSharedDeviceInteractionRemainsDirect() {
        GameSession game = interactionGame("human-ordinary");
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanInteractionService.Result result = interactions.submit(
                interaction("human-ordinary", game.getVersion(), "DRAW", 1, library, List.of()), Actor.SHARED_DEVICE, false);
        assertThat(result.status()).isEqualTo("COMPLETED");
        assertThat(result.playerState().handIds()).containsExactly(library.get(0));
        assertThat(orchestrator.getPlayerDecisionHistory(1, 10).get(0).result()).isEqualTo("COMPLETED");
    }

    @Test
    void surveilAndHandEditPreserveExactCardPartitions() {
        GameSession game = interactionGame("human-partitions");
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanInteractionService.Request surveil = new HumanInteractionService.Request("human-partitions",
                game.getVersion(), 1, "SURVEIL", 2, null, library, null,
                List.of(library.get(1)), List.of(library.get(0)), null, null);
        HumanInteractionService.Result first = interactions.submit(surveil, Actor.SHARED_DEVICE, false);
        assertThat(first.playerState().libraryIds()).containsExactly(library.get(1), library.get(2));
        assertThat(first.playerState().graveyardIds()).containsExactly(library.get(0));
        HumanInteractionService.Request edit = new HumanInteractionService.Request("human-partitions",
                first.gameVersion(), 1, "EDIT_HAND", null, null, first.playerState().libraryIds(), List.of(),
                null, null, List.of(library.get(2)), List.of(library.get(1)));
        HumanInteractionService.Result second = interactions.submit(edit, Actor.SHARED_DEVICE, false);
        assertThat(second.playerState().handIds()).containsExactly(library.get(2));
        assertThat(second.playerState().libraryIds()).containsExactly(library.get(1));
        assertThat(second.playerState().graveyardIds()).containsExactly(library.get(0));
    }

    @Test
    void controlSelectionRejectsAiAndClearsWhenSeatChanges() {
        seats.setHuman(1, true);
        seats.setAdminControlled(1, true);
        assertThat(seats.adminControlledSeats()).contains(1);
        seats.setHuman(1, false);
        assertThat(seats.adminControlledSeats()).doesNotContain(1);
        assertThatThrownBy(() -> seats.setAdminControlled(1, true))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void pendingInteractionBlocksSavingUnapprovedChanges() {
        GameSession game = interactionGame("human-pending-save");
        seats.setAdminControlled(1, true);
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        interactions.submit(interaction("human-pending-save", game.getVersion(), "DRAW", 1, library, List.of()),
                Actor.ADMIN, false);
        assertThatThrownBy(() -> states.save("human-pending-save",
                new GameStateDto("human-pending-save", 1, "UPKEEP", 1, game.getVersion(), null)))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("pending human interactions");
    }

    @Test
    void skipRejectsSeatNotSelectedForAdminControl() {
        GameSession game = interactionGame("human-not-selected");
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        assertThatThrownBy(() -> interactions.submit(
                interaction("human-not-selected", game.getVersion(), "DRAW", 1, library, List.of()), Actor.ADMIN, true))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void drawRejectsStaleLibrarySnapshot() {
        GameSession game = interactionGame("human-stale-library");
        assertThatThrownBy(() -> interactions.submit(
                interaction("human-stale-library", game.getVersion(), "DRAW", 1, List.of(999L), List.of()),
                Actor.SHARED_DEVICE, false)).isInstanceOf(ResponseStatusException.class).hasMessageContaining("snapshot changed");
    }

    @Test
    void pendingScryBlocksLibraryInteractions() {
        GameSession game = interactionGame("human-scry-guard");
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        scries.start(new HumanScryService.Start("human-scry-guard", game.getVersion(), 1, 1, library));
        assertThatThrownBy(() -> interactions.submit(
                interaction("human-scry-guard", game.getVersion(), "DRAW", 1, library, List.of()),
                Actor.SHARED_DEVICE, false)).isInstanceOf(ResponseStatusException.class).hasMessageContaining("pending scry");
    }

    @Test
    void humanMessagesExcludeUnrelatedItemsAndAcknowledgeOnlyTheirOwnDelivery() {
        GameSession game = interactionGame("human-messages");
        seats.setAdminControlled(1, true);
        AiAdminQueueItem direct = message(game, true, "Hello");
        AiAdminQueueItem unrelated = message(game, false, "Scry 2");
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "admin", null, List.of(new SimpleGrantedAuthority("ROLE_HUMAN"))));
        try {
            assertThat(playerMessages.list(1)).extracting(PlayerMessageController.Message::message)
                    .containsExactly("Hello");
            playerMessages.acknowledge(direct.getId(), new PlayerMessageController.Acknowledgement(1, "human-messages"));
            entityManager.flush();
            assertThat(playerMessages.list(1)).isEmpty();
            assertThatThrownBy(() -> playerMessages.acknowledge(unrelated.getId(),
                    new PlayerMessageController.Acknowledgement(1, "human-messages")))
                    .isInstanceOf(ResponseStatusException.class);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private AiAdminQueueItem message(GameSession game, boolean direct, String text) {
        AiAdminQueueItem item = new AiAdminQueueItem();
        item.setGameSessionId(game.getId());
        item.setSenderSeat(1);
        item.setKind("MOVE");
        item.setAdminMessage(text);
        item.setHumanDirectMessage(direct);
        item.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
        item.setCreatedAt(Instant.now());
        return messages.saveAndFlush(item);
    }

    private GameSession interactionGame(String slot) {
        seats.setHuman(1, true);
        GameSession game = new GameSession();
        game.setSlotKey(slot);
        game.setActiveGame(true);
        Player player = new Player();
        player.setName("Human");
        PlayerGameState state = new PlayerGameState();
        state.setGameSession(game);
        state.setPlayer(player);
        state.setPlayerId(1);
        state.setDisplayName("Human");
        game.getPlayers().add(state);
        for (String name : List.of("First", "Second", "Third")) {
            GameCardInstance card = new GameCardInstance();
            card.setOwner(state);
            card.setName(name);
            state.getDeck().add(card);
        }
        games.saveAndFlush(game);
        return game;
    }

    private HumanInteractionService.Request interaction(String slot, long version, String action, int amount,
                                                          List<Long> library, List<Long> hand) {
        return new HumanInteractionService.Request(slot, version, 1, action, amount, null,
                library, hand, null, null, null, null);
    }

    @Test
    void persistsArrangementValidatesCardsAndExecutesOnlyTheSelectedScry() {
        seats.setHuman(1, true);
        GameSession game = new GameSession();
        game.setSlotKey("scry-test");
        game.setActiveGame(true);
        Player player = new Player();
        player.setName("Human");
        PlayerGameState state = new PlayerGameState();
        state.setGameSession(game);
        state.setPlayer(player);
        state.setPlayerId(1);
        state.setDisplayName("Human");
        game.getPlayers().add(state);
        for (String name : List.of("First", "Second", "Third")) {
            GameCardInstance card = new GameCardInstance();
            card.setOwner(state);
            card.setName(name);
            state.getDeck().add(card);
        }
        games.saveAndFlush(game);
        List<Long> ids = state.getDeck().stream().map(GameCardInstance::getId).toList();

        HumanScryService.View started = scries.start(
                new HumanScryService.Start("scry-test", game.getVersion(), 1, 5, ids));
        assertThat(started.amount()).isEqualTo(5);
        assertThat(started.cards()).extracting(HumanScryService.CardView::name)
                .containsExactly("First", "Second", "Third");
        assertThatThrownBy(() -> scries.update("scry-test", 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(ids.get(0)), List.of(ids.get(1)),
                        List.of(999L)))).isInstanceOf(ResponseStatusException.class);

        scries.update("scry-test", 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(ids.get(2)),
                        List.of(ids.get(1)), List.of(ids.get(0))));
        GameSession other = new GameSession();
        other.setSlotKey("scry-other");
        games.saveAndFlush(other);
        activeGames.activate(other);
        assertThatThrownBy(() -> scries.pending("scry-test", 1))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("active game has changed");
        activeGames.activate(game);
        entityManager.flush();
        entityManager.clear();
        HumanScryService.View restored = scries.pending("scry-test", 1).get(0);
        assertThat(restored.stack()).containsExactly(ids.get(2));
        assertThat(restored.top()).containsExactly(ids.get(1));
        assertThat(restored.bottom()).containsExactly(ids.get(0));
        assertThatThrownBy(() -> scries.complete("scry-test", 1, started.id(),
                new HumanScryService.Layout(restored.version(), restored.stack(), restored.top(), restored.bottom())))
                .isInstanceOf(ResponseStatusException.class);
        HumanScryService.Result result = scries.complete("scry-test", 1, started.id(),
                new HumanScryService.Layout(restored.version(), List.of(),
                        List.of(ids.get(2), ids.get(1)), List.of(ids.get(0))));
        assertThat(result.libraryIds()).containsExactly(ids.get(2), ids.get(1), ids.get(0));
        assertThat(result.gameVersion()).isGreaterThan(result.previousGameVersion());
        entityManager.flush();
        entityManager.clear();
        assertThat(scries.pending("scry-test", 1)).isEmpty();
        assertThat(games.findById(game.getId()).orElseThrow().getPlayers().get(0).getDeck())
                .extracting(GameCardInstance::getName).containsExactly("Third", "Second", "First");
    }

    @Test
    void savingIsAllowedButCannotChangeTheLibraryDuringScry() {
        seats.setHuman(1, true);
        GameSession game = new GameSession();
        game.setSlotKey("scry-save");
        game.setActiveGame(true);
        for (int seat = 1; seat <= 4; seat++) {
            Player player = new Player();
            player.setName("Player " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName(player.getName());
            game.getPlayers().add(state);
            if (seat == 1) {
                for (String name : List.of("First", "Second")) {
                    GameCardInstance card = new GameCardInstance();
                    card.setOwner(state);
                    card.setName(name);
                    state.getDeck().add(card);
                }
            }
        }
        games.saveAndFlush(game);
        GameStateDto loaded = states.load("scry-save");
        List<Long> ids = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        scries.start(new HumanScryService.Start("scry-save", loaded.version(), 1, 2, ids));

        GameStateDto saved = states.save("scry-save", loaded);
        assertThat(scries.pending("scry-save", 1)).hasSize(1);
        List<GameStateDto.PlayerStateDto> players = new ArrayList<>(saved.players());
        GameStateDto.PlayerStateDto first = players.get(0);
        List<GameStateDto.CardInstanceDto> reordered = new ArrayList<>(first.deck());
        Collections.reverse(reordered);
        players.set(0, new GameStateDto.PlayerStateDto(first.playerId(), first.name(), first.lifePoints(),
                first.poisonCounters(), first.humanPlayer(), first.commanderDamageByPlayerId(), first.commander(),
                reordered, first.hand(), first.graveyard(), first.battlefield(), first.exiled(), first.lands(),
                first.commandZone()));
        GameStateDto modified = new GameStateDto(saved.slotKey(), saved.turnNumber(), saved.currentPhase(),
                saved.currentPlayerId(), saved.version(), players, saved.rules());
        assertThatThrownBy(() -> states.save("scry-save", modified))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("pending scry");
    }
}
