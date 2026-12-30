package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.OrchestratorDtos.ProposeCastSpellRequest;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameMessageRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.AiActionCallService;
import com.mtg.commander.service.ActionProposalService;
import com.mtg.commander.service.ActiveSessionEvents;
import com.mtg.commander.service.OrchestratorService;
import com.mtg.commander.service.CommanderReturnService;
import com.mtg.commander.service.GameSnapshotService;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:commander_return;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@Transactional
class CommanderReturnIntegrationTest {
    @Autowired GameSessionRepository games;
    @Autowired GameMessageRepository messages;
    @Autowired CommanderReturnService commanders;
    @Autowired GameStateService states;
    @Autowired GameSnapshotService snapshots;
    @Autowired PlayerSeatService seats;
    @Autowired AiActionCallService aiActions;
    @Autowired ActionProposalService proposals;
    @Autowired OrchestratorService orchestrator;
    @Autowired CommanderReturnController controller;
    @Autowired CommanderCastController castingController;
    @Autowired EntityManager entityManager;
    @Autowired ObjectMapper mapper;

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void aiCommanderCastChecksItsTaxThroughTheRealApprovalWorkflowWithoutChargingAgain() {
        GameSession game = game("commander-cast-approval");
        seats.setHuman(1, false);
        PlayerGameState owner = game.getPlayerById(1);
        owner.setHumanPlayer(false);
        GameCardInstance commander = owner.getCommander();
        game.getPlayerById(2).getBattlefield().remove(commander);
        owner.getCommandZone().add(commander);
        commander.setCommanderManaTax(2);
        game.setTurnNumber(2);
        game.setCurrentPhase("MAIN_PHASE_1");
        game.setCurrentPlayer(owner);
        game.setMulliganClosed(true);
        for (int index = 0; index < 4; index++) {
            GameCardInstance land = new GameCardInstance();
            land.setName("Island");
            land.setTypeLine("Basic Land - Island");
            land.setOwner(owner);
            owner.getLands().add(land);
        }
        entityManager.flush();
        String cast = "{\"message\":\"Cast my commander\",\"actions\":[{\"type\":\"CAST_SPELL\","
                + "\"data\":{\"cardName\":\"Test commander\",\"cardInstanceId\":" + commander.getId()
                + ",\"sourceZone\":\"COMMAND_ZONE\",\"reasoning\":\"Develop board\"}}]}";
        assertThatThrownBy(() -> aiActions.process(1, cast)).isInstanceOf(ResponseStatusException.class);
        GameCardInstance extraLand = new GameCardInstance();
        extraLand.setName("Island");
        extraLand.setTypeLine("Basic Land - Island");
        extraLand.setOwner(owner);
        owner.getLands().add(extraLand);
        entityManager.flush();
        aiActions.process(1, cast);
        assertThat(owner.getCommandZone()).containsExactly(commander);
        proposals.approveActionProposal(orchestrator.getNextPendingDecision(1).id());
        assertThat(owner.getCommandZone()).isEmpty();
        assertThat(owner.getBattlefield()).containsExactly(commander);
        assertThat(commander.getCommanderManaTax()).isEqualTo(2);
        assertThat(commander.isSummoningSick()).isTrue();
        assertThat(owner.getLands()).allMatch(GameCardInstance::isTapped);
    }

    @Test
    void sharedDeviceCommanderCastsSpendManaAndRejectStaleState() {
        GameSession game = game("shared-commander-cast");
        PlayerGameState owner = game.getPlayerById(1);
        GameCardInstance card = owner.getCommander();
        game.getPlayerById(2).getBattlefield().remove(card);
        owner.getCommandZone().add(card);
        for (int index = 0; index < 3; index++) {
            GameCardInstance land = new GameCardInstance();
            land.setName("Island");
            land.setTypeLine("Basic Land - Island");
            land.setOwner(owner);
            owner.getLands().add(land);
        }
        entityManager.flush();
        assertThatThrownBy(() -> castingController.cast(new CommanderCastController.Cast(
                game.getSlotKey(), game.getVersion() + 1, null, 1, card.getId(), null, null), new MockHttpServletRequest()))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(owner.getLands()).noneMatch(GameCardInstance::isTapped);
        assertThat(castingController.cast(new CommanderCastController.Cast(
                game.getSlotKey(), game.getVersion(), null, 1, card.getId(), null, null), new MockHttpServletRequest()).status())
                .isEqualTo("COMPLETED");
        assertThat(owner.getLands()).allMatch(GameCardInstance::isTapped);
        assertThat(owner.getBattlefield()).containsExactly(card);
        owner.getBattlefield().remove(card);
        owner.getCommandZone().add(card);
        owner.getLands().forEach((GameCardInstance land) -> land.setTapped(false));
        seats.enablePin(1);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "player-1", null, List.of(new SimpleGrantedAuthority("ROLE_PLAYER_SEAT_1"))));
        entityManager.flush();
        assertThat(castingController.cast(new CommanderCastController.Cast(
                game.getSlotKey(), game.getVersion(), null, 1, card.getId(), "COMMAND_ZONE", false),
                new MockHttpServletRequest()).status())
                .isEqualTo("PENDING_ADMIN_REVIEW");
        assertThat(owner.getCommandZone()).containsExactly(card);
        assertThat(owner.getLands()).noneMatch(GameCardInstance::isTapped);
    }

    @Test
    void liveSnapshotsNeverActivateAnotherSaveAndRejectOldSessionKeys() {
        GameSession active = game("live-commander-board");
        assertThat(states.activeState(ActiveSessionEvents.key(active)).slotKey()).isEqualTo(active.getSlotKey());
        assertThatThrownBy(() -> states.activeState("old-session"))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(games.findByActiveGameTrue().orElseThrow().getId()).isEqualTo(active.getId());
    }

    @Test
    void pendingCommanderCastsCanBeSavedCopiedAndApprovedUsingTheCopiedInstance() {
        GameSession game = game("pending-commander-cast");
        PlayerGameState owner = game.getPlayerById(1);
        GameCardInstance card = owner.getCommander();
        game.getPlayerById(2).getBattlefield().remove(card);
        owner.getCommandZone().add(card);
        for (int index = 0; index < 3; index++) {
            GameCardInstance land = new GameCardInstance();
            land.setName("Island");
            land.setTypeLine("Basic Land - Island");
            land.setOwner(owner);
            owner.getLands().add(land);
        }
        entityManager.flush();
        proposals.proposeCastSpell(1, new ProposeCastSpellRequest(
                null, null, null, card.getId(), "COMMAND_ZONE"));
        states.save(game.getSlotKey(), states.load(game.getSlotKey()));
        GameStateDto copied = states.createSave("Copied commander cast", states.load(game.getSlotKey()));
        states.load(copied.slotKey());
        GameSession copy = games.findBySlotKey(copied.slotKey()).orElseThrow();
        proposals.approveActionProposal(orchestrator.getNextPendingDecision(1).id());
        assertThat(copy.getPlayerById(1).getCommandZone()).isEmpty();
        assertThat(copy.getPlayerById(1).getBattlefield()).hasSize(1);
        assertThat(copy.getPlayerById(1).getLands()).allMatch(GameCardInstance::isTapped);
        assertThat(owner.getCommandZone()).containsExactly(card);
    }

    @Test
    void destructionRespectsIndestructibleButSacrificeDoesNot() {
        GameSession game = game("indestructible");
        GameCardInstance card = game.getPlayerById(1).getCommander();
        card.setText("Flying, Indestructible");
        assertThatThrownBy(() -> remove(game, card, CommanderReturnService.Removal.DESTROY))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Indestructible");
        assertThat(game.getPlayerById(2).getBattlefield()).containsExactly(card);
        assertThat(commanders.pending(game.getSlotKey(), 1)).isEmpty();
        remove(game, card, CommanderReturnService.Removal.SACRIFICE);
        assertThat(game.getPlayerById(1).getGraveyard()).containsExactly(card);
    }

    @Test
    void aurasMoveToTheirOwnersGraveyardsAndEquipmentDetachesWhenCommanderIsExiled() {
        GameSession game = game("attachments");
        GameCardInstance card = game.getPlayerById(1).getCommander();
        GameCardInstance aura = new GameCardInstance();
        aura.setName("Aura");
        aura.setTypeLine("Enchantment - Aura");
        aura.setOwner(game.getPlayerById(2));
        GameCardInstance equipment = new GameCardInstance();
        equipment.setName("Equipment");
        equipment.setTypeLine("Artifact - Equipment");
        equipment.setText("Equipped creature has indestructible.");
        equipment.setOwner(game.getPlayerById(2));
        card.getAttachedCards().addAll(List.of(aura, equipment));
        game.getPlayerById(2).getBattlefield().addAll(List.of(aura, equipment));
        entityManager.flush();
        assertThatThrownBy(() -> remove(game, card, CommanderReturnService.Removal.DESTROY))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Indestructible");
        remove(game, card, CommanderReturnService.Removal.EXILE);
        assertThat(game.getPlayerById(1).getExiled()).containsExactly(card);
        assertThat(game.getPlayerById(2).getGraveyard()).containsExactly(aura);
        assertThat(game.getPlayerById(2).getBattlefield()).containsExactly(equipment);
        assertThat(card.getAttachedCards()).isEmpty();
    }

    @Test
    void unsupportedRegenerationReplacementAndWrongControllersNeverMoveCards() {
        GameSession game = game("unsupported-removal");
        GameCardInstance card = game.getPlayerById(1).getCommander();
        card.setText("As long as you control an artifact, this creature has indestructible.");
        assertThatThrownBy(() -> remove(game, card, CommanderReturnService.Removal.DESTROY))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Conditional");
        card.setText("{G}: Regenerate this creature.");
        assertThatThrownBy(() -> remove(game, card, CommanderReturnService.Removal.DESTROY))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Regeneration");
        card.setText("If this would die, exile it instead.");
        assertThatThrownBy(() -> remove(game, card, CommanderReturnService.Removal.SACRIFICE))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("replacement");
        card.setText("");
        assertThatThrownBy(() -> commanders.remove(new CommanderReturnService.Move(game.getSlotKey(),
                game.getVersion(), null, card.getId(), CommanderReturnService.Removal.REMOVE, 1)))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(game.getPlayerById(2).getBattlefield()).containsExactly(card);
        assertThat(game.getPlayerById(1).getGraveyard()).isEmpty();
    }

    @Test
    void restrictedIndestructibleGrantsAreNotTreatedAsUnconditionalProtection() {
        GameSession game = game("restricted-indestructible");
        GameCardInstance commander = game.getPlayerById(1).getCommander();
        GameCardInstance grant = new GameCardInstance();
        grant.setName("Restricted grant");
        grant.setTypeLine("Artifact");
        grant.setText("Myr creatures you control have indestructible.");
        grant.setOwner(game.getPlayerById(2));
        game.getPlayerById(2).getBattlefield().add(grant);
        assertThatThrownBy(() -> remove(game, commander, CommanderReturnService.Removal.DESTROY))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Restricted");
        assertThat(game.getPlayerById(2).getBattlefield()).containsExactly(commander, grant);
    }
    @Test
    void bothDestinationsReturnToTheOwnerAndChargeOnlyForSuccessfulYesAnswers() {
        GameSession game = game("return-cycles");
        GameCardInstance card = game.getPlayerById(1).getCommander();
        for (CommanderReturnService.Removal cause : List.of(CommanderReturnService.Removal.DESTROY,
                CommanderReturnService.Removal.EXILE)) {
            CommanderReturnService.View pending = remove(game, card, cause);
            assertThat(pending.seat()).isEqualTo(1);
            assertThat(game.getPlayerById(2).getBattlefield()).isEmpty();
            assertThat(card.getCommanderManaTax()).isEqualTo(cause == CommanderReturnService.Removal.DESTROY ? 0 : 2);
            CommanderReturnService.View resolved = commanders.choose(game.getSlotKey(), 1, pending.id(),
                    new CommanderReturnService.Choice(pending.version(), true, null));
            assertThat(resolved.state()).isEqualTo(GameAction.State.COMPLETED);
            assertThat(game.getPlayerById(1).getCommandZone()).containsExactly(card);
            assertThat(card.isCommander()).isTrue();
            assertThatThrownBy(() -> commanders.choose(game.getSlotKey(), 1, pending.id(),
                    new CommanderReturnService.Choice(pending.version(), true, null)))
                    .isInstanceOf(ResponseStatusException.class);
            game.getPlayerById(1).getCommandZone().remove(card);
            game.getPlayerById(2).getBattlefield().add(card);
            entityManager.flush();
        }
        assertThat(card.getCommanderManaTax()).isEqualTo(4);
    }

    @Test
    void noLeavesTheCardInItsDestinationAndRejectsWrongOwnersAndVersions() {
        GameSession game = game("return-no");
        GameCardInstance card = game.getPlayerById(1).getCommander();
        CommanderReturnService.View pending = remove(game, card, CommanderReturnService.Removal.SACRIFICE);
        assertThatThrownBy(() -> commanders.choose(game.getSlotKey(), 2, pending.id(),
                new CommanderReturnService.Choice(pending.version(), true, null)))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> commanders.choose(game.getSlotKey(), 1, pending.id(),
                new CommanderReturnService.Choice(pending.version() + 1, true, null)))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> commanders.choose(game.getSlotKey(), 1, pending.id(),
                new CommanderReturnService.Choice(pending.version(), true, "obsolete-key")))
                .isInstanceOf(ResponseStatusException.class);
        commanders.choose(game.getSlotKey(), 1, pending.id(),
                new CommanderReturnService.Choice(pending.version(), false, null));
        assertThat(game.getPlayerById(1).getGraveyard()).containsExactly(card);
        assertThat(card.getCommanderManaTax()).isZero();
        assertThat(commanders.pending(game.getSlotKey(), 1)).isEmpty();
        GameMessage response = messages.findByGameSessionIdOrderByIdAsc(game.getId()).stream()
                .filter((GameMessage message) -> message.getSender() == GameMessage.Participant.player(1))
                .findFirst().orElseThrow();
        assertThat(response.getParentId()).isEqualTo(pending.messageId());
    }

    @Test
    void pendingActionsAndThreadsSurviveOrdinaryNamedLatestAndSnapshotSavesIndependently() {
        GameSession source = game("return-copy");
        CommanderReturnService.View original = remove(source, source.getPlayerById(1).getCommander(),
                CommanderReturnService.Removal.EXILE);
        GameStateDto saved = states.save(source.getSlotKey(), states.load(source.getSlotKey()));
        assertThat(commanders.pending(source.getSlotKey(), 1)).hasSize(1);
        GameStateDto latest = states.saveLatest(saved);
        GameStateDto snapshot = snapshots.createSnapshot(source.getSlotKey(), "return-snapshot");
        GameStateDto named = states.createSave("Commander choice", states.load(source.getSlotKey()));
        for (GameStateDto copy : List.of(named, latest, snapshot)) {
            states.load(copy.slotKey());
            CommanderReturnService.View pending = commanders.pending(copy.slotKey(), 1).get(0);
            assertThat(pending.commanderId()).isNotEqualTo(original.commanderId());
            assertThat(pending.messageId()).isNotEqualTo(original.messageId());
            commanders.choose(copy.slotKey(), 1, pending.id(),
                    new CommanderReturnService.Choice(pending.version(), true, null));
            assertThat(games.findBySlotKey(copy.slotKey()).orElseThrow().getPlayerById(1)
                    .getCommander().getCommanderManaTax()).isEqualTo(2);
        }
        assertThatThrownBy(() -> commanders.choose(source.getSlotKey(), 1, original.id(),
                new CommanderReturnService.Choice(original.version(), true, null)))
                .isInstanceOf(ResponseStatusException.class);
        states.load(source.getSlotKey());
        assertThat(commanders.pending(source.getSlotKey(), 1)).hasSize(1);
        assertThat(source.getPlayerById(1).getCommander().getCommanderManaTax()).isZero();
    }

    @Test
    void manualSavedMovementCreatesOneChoiceAndDoesNotTrustClientTaxOrIdentity() throws Exception {
        GameSession game = game("return-manual");
        GameCardInstance card = game.getPlayerById(1).getCommander();
        GameStateDto loaded = states.load(game.getSlotKey());
        ObjectNode json = mapper.valueToTree(loaded);
        ObjectNode owner = (ObjectNode) json.path("players").get(0);
        ObjectNode controllerState = (ObjectNode) json.path("players").get(1);
        ObjectNode moved = (ObjectNode) controllerState.withArray("battlefield").remove(0);
        moved.put("commanderManaTax", 88);
        moved.put("isCommander", false);
        controllerState.withArray("graveyard").add(moved);
        ((ObjectNode) owner.path("commander")).put("commanderManaTax", 88);
        states.save(game.getSlotKey(), mapper.treeToValue(json, GameStateDto.class));
        CommanderReturnService.View pending = commanders.pending(game.getSlotKey(), 1).get(0);
        assertThat(card.getOwner().getPlayerId()).isEqualTo(1);
        assertThat(card.isCommander()).isTrue();
        assertThat(card.getCommanderManaTax()).isZero();
        assertThat(card.isInGraveyard()).isTrue();
        states.save(game.getSlotKey(), states.load(game.getSlotKey()));
        assertThat(commanders.pending(game.getSlotKey(), 1)).hasSize(1);
        commanders.choose(game.getSlotKey(), 1, pending.id(),
                new CommanderReturnService.Choice(pending.version(), true, null));
        assertThat(game.getPlayerById(1).getCommandZone()).containsExactly(card);
    }

    @Test
    void aiAnswersUseTheSameResolverAndObsoleteMovesCannotBeAnswered() {
        GameSession game = game("return-ai");
        seats.setHuman(1, false);
        game.getPlayerById(1).setHumanPlayer(false);
        GameCardInstance card = game.getPlayerById(1).getCommander();
        CommanderReturnService.View pending = remove(game, card, CommanderReturnService.Removal.REMOVE);
        aiActions.process(1, "{\"message\":\"Return it\",\"actions\":[{\"type\":\"COMMANDER_RETURN\","
                + "\"data\":{\"actionId\":" + pending.id() + ",\"version\":" + pending.version()
                + ",\"returnToCommandZone\":true}}]}");
        assertThat(card.getCommanderManaTax()).isEqualTo(2);
        game.getPlayerById(1).getCommandZone().remove(card);
        game.getPlayerById(2).getBattlefield().add(card);
        entityManager.flush();
        CommanderReturnService.View obsolete = remove(game, card, CommanderReturnService.Removal.EXILE);
        Map<Long, String> previous = commanders.locations(game);
        game.getPlayerById(1).getExiled().remove(card);
        game.getPlayerById(1).getHand().add(card);
        commanders.observeSavedMoves(game, previous, "Another zone movement");
        assertThat(commanders.pending(game.getSlotKey(), 1)).isEmpty();
        assertThatThrownBy(() -> commanders.choose(game.getSlotKey(), 1, obsolete.id(),
                new CommanderReturnService.Choice(obsolete.version(), true, null)))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(card.getCommanderManaTax()).isEqualTo(2);
    }

    @Test
    void ordinaryCardsAndUnauthorizedInputCannotStartOrAnswerCommanderChoices() {
        GameSession game = game("return-guards");
        GameCardInstance card = game.getPlayerById(1).getCommander();
        card.setCommander(false);
        assertThatThrownBy(() -> remove(game, card, CommanderReturnService.Removal.REMOVE))
                .isInstanceOf(ResponseStatusException.class);
        seats.enablePin(1);
        assertThatThrownBy(() -> controller.pending(game.getSlotKey(), 1))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Log in");
        assertThatThrownBy(() -> controller.aiPending(game.getSlotKey(), "invalid"))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("API key");
        card.setCommander(true);
        card.setCommanderManaTax(Integer.MAX_VALUE);
        CommanderReturnService.View pending = remove(game, card, CommanderReturnService.Removal.DESTROY);
        assertThatThrownBy(() -> commanders.choose(game.getSlotKey(), 1, pending.id(),
                new CommanderReturnService.Choice(pending.version(), true, null)))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("safely");
        assertThat(card.getCommanderManaTax()).isEqualTo(Integer.MAX_VALUE);
        assertThat(game.getPlayerById(1).getGraveyard()).containsExactly(card);
    }

    private CommanderReturnService.View remove(GameSession game, GameCardInstance card,
            CommanderReturnService.Removal cause) {
        entityManager.flush();
        return commanders.remove(new CommanderReturnService.Move(game.getSlotKey(), game.getVersion(), null,
                card.getId(), cause));
    }

    private GameSession game(String slot) {
        GameSession game = new GameSession();
        game.setSlotKey(slot);
        game.setActiveGame(true);
        for (int seat = 1; seat <= 4; seat++) {
            seats.setHuman(seat, true);
            Player player = new Player();
            player.setName("Commander owner " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName(player.getName());
            state.setHumanPlayer(true);
            game.getPlayers().add(state);
        }
        GameCardInstance commander = new GameCardInstance();
        commander.setOwner(game.getPlayerById(1));
        commander.setCommander(true);
        commander.setName("Test commander");
        commander.setManaCostString("{2}{U}");
        commander.setTypeLine("Legendary Creature");
        game.getPlayerById(1).setCommander(commander);
        game.getPlayerById(2).getBattlefield().add(commander);
        return games.saveAndFlush(game);
    }
}
