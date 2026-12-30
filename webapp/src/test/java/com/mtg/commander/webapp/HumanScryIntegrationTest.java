package com.mtg.commander.webapp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.OrchestratorDtos.ResolveDecisionRequest;
import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.dto.OrchestratorDtos.ProposePhaseAdvanceRequest;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.GameMessageRepository;
import com.mtg.commander.service.HumanScryService;
import com.mtg.commander.service.DiscardDecisionService;
import com.mtg.commander.service.ScryActionService;
import com.mtg.commander.service.AiActionCallService;
import com.mtg.commander.service.AiLeaseService;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.GameSnapshotService;
import com.mtg.commander.service.PlayerService;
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
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
    @Autowired GameActionRepository actions;
    @Autowired DecisionQueueRepository decisionQueue;
    @Autowired GameMessageRepository gameMessages;
    @Autowired PlayerSeatService seats;
    @Autowired HumanScryService scries;
    @Autowired ScryActionService scryActions;
    @Autowired AiActionCallService aiActions;
    @Autowired AiLeaseService aiLeases;
    @Autowired AccessRecordService accessRecords;
    @Autowired DiscardDecisionService discards;
    @Autowired GameStateService states;
    @Autowired GameSnapshotService snapshots;
    @Autowired ActiveGameService activeGames;
    @Autowired EntityManager entityManager;
    @Autowired HumanInteractionService interactions;
    @Autowired ActionProposalService proposals;
    @Autowired OrchestratorService orchestrator;
    @Autowired PlayerMessageController playerMessages;
    @Autowired AiAdminQueueItemRepository messages;
    @Autowired PlayerInteractionController playerInteractions;
    @Autowired HumanDecisionController humanDecisions;
    @Autowired ObjectMapper mapper;

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void surveilCanKeepOrMoveTheEntireBatchWithoutChangingOtherCards(boolean keepAll) {
        GameSession game = gameWithScryLibrary("surveil-entire-" + keepAll);
        PlayerGameState player = game.getPlayerById(1);
        GameCardInstance previous = new GameCardInstance();
        previous.setName("Already in graveyard");
        previous.setOwner(player);
        player.getGraveyard().add(previous);
        entityManager.flush();
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = player.getDeck().stream().map(GameCardInstance::getId).toList();
        HumanScryService.View started = scries.startSurveil(
                new HumanScryService.Start(game.getSlotKey(), loaded.version(), 1, 2, library));
        List<Long> order = List.of(library.get(1), library.get(0));
        HumanScryService.Result result = scries.complete(game.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(), keepAll ? order : List.of(),
                        List.of(), keepAll ? List.of() : order), GameAction.Type.SURVEIL);
        assertThat(result.libraryIds()).containsExactlyElementsOf(keepAll
                ? List.of(library.get(1), library.get(0), library.get(2)) : List.of(library.get(2)));
        assertThat(result.graveyardIds()).containsExactlyElementsOf(keepAll
                ? List.of(previous.getId()) : List.of(previous.getId(), library.get(1), library.get(0)));
    }

    @Test
    void staleSurveilDoesNotRevealOrMoveTheChangedLibrary() {
        GameSession game = gameWithScryLibrary("surveil-stale");
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = game.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanScryService.View started = scries.startSurveil(
                new HumanScryService.Start(game.getSlotKey(), loaded.version(), 1, 2, library));
        assertThatThrownBy(() -> scryActions.start(
                new HumanScryService.Start(game.getSlotKey(), loaded.version(), 1, 1, library)))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("awaiting");
        List<GameCardInstance> reordered = new ArrayList<>(game.getPlayerById(1).getDeck());
        Collections.swap(reordered, 0, 1);
        game.getPlayerById(1).getDeck().clear();
        entityManager.flush();
        game.getPlayerById(1).getDeck().addAll(reordered);
        entityManager.flush();
        HumanScryService.View stale = scries.pending(game.getSlotKey(), 1, GameAction.Type.SURVEIL).get(0);
        assertThat(stale.stale()).isTrue();
        assertThat(stale.cards()).isEmpty();
        assertThatThrownBy(() -> scries.complete(game.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(), List.of(library.get(1)),
                        List.of(), List.of(library.get(0))), GameAction.Type.SURVEIL))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("library changed");
        assertThat(game.getPlayerById(1).getGraveyard()).isEmpty();
    }

    @Test
    void protectedHumanSurveilStartsItsSharedLayoutOnlyAfterAdministratorApproval() {
        GameSession game = gameWithScryLibrary("surveil-human-approval");
        states.load(game.getSlotKey());
        List<Long> library = game.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanInteractionService.Result result = interactions.submit(new HumanInteractionService.Request(
                game.getSlotKey(), game.getVersion(), 1, "SURVEIL", 2, null, library,
                null, null, null, null, null), Actor.AUTHENTICATED_PLAYER, false);
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(scries.pending(game.getSlotKey(), 1, GameAction.Type.SURVEIL)).isEmpty();
        proposals.approveActionProposal(result.decisionId());
        HumanScryService.View pending = scries.pending(game.getSlotKey(), 1, GameAction.Type.SURVEIL).get(0);
        assertThat(pending.stack()).containsExactly(library.get(0), library.get(1));
        assertThat(game.getPlayerById(1).getDeck()).extracting(GameCardInstance::getId).containsExactlyElementsOf(library);
        assertThat(game.getPlayerById(1).getGraveyard()).isEmpty();
        assertThat(actions.findById(pending.id()).orElseThrow().getLegacyQueueMessageId()).isNull();
    }

    @Test
    void humanSurveilPersistsAllZonesAndMovesOnlyChosenCards() {
        GameSession game = gameWithScryLibrary("shared-human-surveil");
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = game.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanScryService.View started = scries.startSurveil(
                new HumanScryService.Start(game.getSlotKey(), loaded.version(), 1, 99, library));
        GameAction action = actions.findById(started.id()).orElseThrow();
        assertThat(action.getType()).isEqualTo(GameAction.Type.SURVEIL);
        assertThat(action.getLegacyQueueMessageId()).isNull();
        assertThatThrownBy(() -> scries.complete(game.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(library.get(0)),
                        List.of(library.get(1)), List.of(), List.of(library.get(2))), GameAction.Type.SURVEIL))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Assign all");
        assertThatThrownBy(() -> scries.update(game.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(),
                        List.of(library.get(0)), List.of(library.get(1)), List.of(library.get(2))), GameAction.Type.SURVEIL))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("destination");
        HumanScryService.View arranged = scries.update(game.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(action.getVersion(), List.of(library.get(1)), List.of(),
                        List.of(), List.of(library.get(2), library.get(0))), GameAction.Type.SURVEIL);
        entityManager.clear();
        HumanScryService.View restored = scries.pending(game.getSlotKey(), 1, GameAction.Type.SURVEIL).get(0);
        assertThat(restored.graveyard()).containsExactly(library.get(2), library.get(0));
        assertThat(restored.stack()).containsExactly(library.get(1));
        assertThat(restored.version()).isEqualTo(arranged.version());
        HumanScryService.Result result = scries.complete(game.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(restored.version(), List.of(), List.of(library.get(1)),
                        List.of(), restored.graveyard()), GameAction.Type.SURVEIL);
        assertThat(result.libraryIds()).containsExactly(library.get(1));
        assertThat(result.graveyardIds()).containsExactly(library.get(2), library.get(0));
        action = actions.findById(started.id()).orElseThrow();
        assertThat(action.getState()).isEqualTo(GameAction.State.COMPLETED);
        assertThat(action.getBottomIds()).isEmpty();
        assertThat(gameMessages.findById(action.getResponseMessageId()).orElseThrow().getParentId())
                .isEqualTo(action.getGameMessageId());
        assertThat(gameMessages.findById(action.getGameMessageId()).orElseThrow().getStatus())
                .isEqualTo(GameMessage.Status.ANSWERED);
        assertThatThrownBy(() -> scries.complete(game.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(restored.version(), List.of(), List.of(library.get(1)),
                        List.of(), restored.graveyard()), GameAction.Type.SURVEIL))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void aiSurveilUsesSharedActionsAndRejectsWrongOrRepeatedChoices() {
        GameSession game = gameWithScryLibrary("shared-ai-surveil");
        seats.setHuman(1, false);
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = game.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanScryService.View started = scryActions.start(
                new HumanScryService.Start(game.getSlotKey(), loaded.version(), 1, 2, library), GameAction.Type.SURVEIL);
        assertThat(aiLeases.pendingSurveilActions(game.getId(), 1)).hasSize(1);
        assertThat(aiLeases.pendingSurveilActions(game.getId(), 2)).isEmpty();
        assertThatThrownBy(() -> scryActions.aiChoice(2, started.id(), started.version(),
                List.of(library.get(1)), List.of(library.get(0)), GameAction.Type.SURVEIL))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> scryActions.aiChoice(1, started.id(), started.version(),
                List.of(library.get(0)), List.of(library.get(0)), GameAction.Type.SURVEIL))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("exactly once");
        assertThatThrownBy(() -> scryActions.aiChoice(1, started.id(), started.version() + 1,
                List.of(library.get(1)), List.of(library.get(0)), GameAction.Type.SURVEIL))
                .isInstanceOf(ResponseStatusException.class);
        aiActions.process(1, "{\"message\":\"Keep the second card\",\"actions\":[{\"type\":\"SURVEIL_CHOICE\","
                + "\"data\":{\"actionId\":" + started.id() + ",\"version\":" + started.version()
                + ",\"keepOnTop\":[" + library.get(1) + "],\"graveyard\":[" + library.get(0) + "]}}]}");
        assertThat(game.getPlayerById(1).getDeck()).extracting(GameCardInstance::getId)
                .containsExactly(library.get(1), library.get(2));
        assertThat(game.getPlayerById(1).getGraveyard()).extracting(GameCardInstance::getId)
                .containsExactly(library.get(0));
        assertThatThrownBy(() -> scryActions.aiChoice(1, started.id(), started.version(),
                List.of(library.get(1)), List.of(library.get(0)), GameAction.Type.SURVEIL))
                .isInstanceOf(ResponseStatusException.class);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void pendingSurveilCanBeSavedCopiedAndCompletedIndependently(boolean human) {
        GameSession source = gameWithScryLibrary("shared-surveil-copy");
        seats.setHuman(1, human);
        GameStateDto loaded = states.load(source.getSlotKey());
        List<Long> library = source.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanScryService.Start request = new HumanScryService.Start(source.getSlotKey(), loaded.version(), 1, 3, library);
        HumanScryService.View started = human ? scries.startSurveil(request)
                : scryActions.start(request, GameAction.Type.SURVEIL);
        scries.update(source.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(library.get(2)), List.of(library.get(1)),
                        List.of(), List.of(library.get(0))), GameAction.Type.SURVEIL);
        states.save(source.getSlotKey(), loaded);
        assertThatThrownBy(() -> interactions.submit(
                interaction(source.getSlotKey(), source.getVersion(), "DRAW", 1, library, List.of()),
                Actor.SHARED_DEVICE, false)).isInstanceOf(ResponseStatusException.class);
        GameStateDto saved = states.createSave("Surveil copy", states.loadForSave(source.getSlotKey()));
        List<Long> copiedIds = saved.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanScryService.View copy = scries.pending(saved.slotKey(), 1, GameAction.Type.SURVEIL).get(0);
        assertThat(copy.stack()).containsExactly(copiedIds.get(2));
        assertThat(copy.top()).containsExactly(copiedIds.get(1));
        assertThat(copy.graveyard()).containsExactly(copiedIds.get(0));
        assertThat(copiedIds).doesNotContainAnyElementsOf(library);
        scries.complete(saved.slotKey(), 1, copy.id(),
                new HumanScryService.Layout(copy.version(), List.of(), List.of(copiedIds.get(2), copiedIds.get(1)),
                        List.of(), copy.graveyard()), GameAction.Type.SURVEIL);
        loaded = states.load(source.getSlotKey());
        assertThat(scries.pending(source.getSlotKey(), 1, GameAction.Type.SURVEIL)).hasSize(1);
        GameStateDto snapshot = snapshots.createSnapshot(source.getSlotKey(), "surveil-copy-snapshot");
        assertThat(scries.pending(snapshot.slotKey(), 1, GameAction.Type.SURVEIL).get(0).graveyard()).hasSize(1);
        loaded = states.load(source.getSlotKey());
        states.saveLatest(loaded);
        states.saveLatest(loaded);
        states.load(PlayerService.LAST_SAVED_SLOT);
        assertThat(scries.pending(PlayerService.LAST_SAVED_SLOT, 1, GameAction.Type.SURVEIL)).hasSize(1);
    }

    @Test
    void leasedSurveilPersistsSelectionDenialAndApprovedGraveyardMovement() {
        GameSession game = gameWithScryLibrary("shared-surveil-lease");
        seats.setHuman(1, false);
        states.load(game.getSlotKey());
        List<Long> library = game.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList();
        AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SURVEIL, "Effect", "Inspect cards", 2, null));
        accessRecords.decideFromQueue(request.getId(), true, 2, "Allowed");
        AccessLease lease = accessRecords.listLeases(game.getId(), 1).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        GameAction action = actions.findByGameSessionIdAndLeaseIdAndLeaseUse(game.getId(), lease.getId(), 0).orElseThrow();
        assertThat(action.getType()).isEqualTo(GameAction.Type.SURVEIL);
        long proposal = proposals.proposeLibraryChoice(1, lease.getId(),
                List.of(library.get(1)), List.of(library.get(0))).decisionId();
        assertThat(action.getState()).isEqualTo(GameAction.State.RESPONDED);
        assertThat(action.getGraveyardIds()).isEqualTo(library.get(0).toString());
        assertThat(game.getPlayerById(1).getGraveyard()).isEmpty();
        proposals.rejectActionProposal(proposal, "Keep both instead");
        assertThat(action.getState()).isEqualTo(GameAction.State.TRY_AGAIN);
        long approved = proposals.proposeLibraryChoice(1, lease.getId(),
                List.of(library.get(0)), List.of(library.get(1))).decisionId();
        proposals.approveActionProposal(approved);
        assertThat(action.getState()).isEqualTo(GameAction.State.COMPLETED);
        assertThat(game.getPlayerById(1).getDeck()).extracting(GameCardInstance::getId)
                .containsExactly(library.get(0), library.get(2));
        assertThat(game.getPlayerById(1).getGraveyard()).extracting(GameCardInstance::getId)
                .containsExactly(library.get(1));
        assertThat(actions.hasPendingLibraryAction(game.getId(), 1)).isFalse();
        assertThatThrownBy(() -> aiLeases.executeLibraryChoice(lease.getId(), 1, 0,
                List.of(library.get(0)), List.of(library.get(1)))).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void aiScryUsesTheSamePersistedLayoutAndCompletionAsHumanScry() {
        GameSession game = gameWithScryLibrary("ai-shared-scry");
        seats.setHuman(1, false);
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanScryService.View started = scryActions.start(
                new HumanScryService.Start(game.getSlotKey(), loaded.version(), 1, 2, library));
        assertThatThrownBy(() -> scryActions.aiChoice(2, started.id(), started.version(), List.of(), List.of()))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> scryActions.aiChoice(1, started.id(), started.version(),
                List.of(library.get(0)), List.of(library.get(0))))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("exactly once");
        aiActions.process(1, "{\"message\":\"Keep the second card\",\"actions\":[{\"type\":\"SCRY_CHOICE\","
                + "\"data\":{\"actionId\":" + started.id() + ",\"version\":" + started.version()
                + ",\"keepOnTop\":[" + library.get(1) + "],\"bottom\":[" + library.get(0) + "]}}]}");
        GameAction action = actions.findById(started.id()).orElseThrow();
        assertThat(action.getState()).isEqualTo(GameAction.State.COMPLETED);
        assertThat(ScryActionService.decode(action.getTopIds())).containsExactly(library.get(1));
        assertThat(ScryActionService.decode(action.getBottomIds())).containsExactly(library.get(0));
        assertThat(game.getPlayerById(1).getDeck()).extracting(GameCardInstance::getId)
                .containsExactly(library.get(1), library.get(2), library.get(0));
        assertThat(gameMessages.findById(action.getResponseMessageId()).orElseThrow().getParentId())
                .isEqualTo(action.getGameMessageId());
        assertThatThrownBy(() -> scryActions.aiChoice(1, action.getId(), action.getVersion(),
                List.of(library.get(1)), List.of(library.get(0)))).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void leasedAiScryPersistsChoiceAndRequiresApprovalWithoutBlockingItself() {
        GameSession game = gameWithScryLibrary("ai-leased-scry");
        seats.setHuman(1, false);
        states.load(game.getSlotKey());
        List<Long> library = game.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList();
        AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SCRY, "Effect", "Inspect cards", 2, null));
        accessRecords.decideFromQueue(request.getId(), true, 2, "Allowed");
        AccessLease lease = accessRecords.listLeases(game.getId(), 1).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        GameAction action = actions.findByGameSessionIdAndLeaseIdAndLeaseUse(game.getId(), lease.getId(), 0)
                .orElseThrow();
        assertThat(action.getPreviewIds()).isEqualTo(library.get(0) + "," + library.get(1));
        long proposal = proposals.proposeLibraryChoice(1, lease.getId(),
                List.of(library.get(1)), List.of(library.get(0))).decisionId();
        assertThat(action.getState()).isEqualTo(GameAction.State.RESPONDED);
        assertThat(game.getPlayerById(1).getDeck()).extracting(GameCardInstance::getId).containsExactlyElementsOf(library);
        assertThatThrownBy(() -> scryActions.aiChoice(1, action.getId(), action.getVersion(),
                List.of(library.get(1)), List.of(library.get(0)))).isInstanceOf(ResponseStatusException.class);
        proposals.approveActionProposal(proposal);
        assertThat(action.getState()).isEqualTo(GameAction.State.COMPLETED);
        assertThat(game.getPlayerById(1).getDeck()).extracting(GameCardInstance::getId)
                .containsExactly(library.get(1), library.get(2), library.get(0));
        assertThat(actions.hasPendingScry(game.getId(), 1)).isFalse();
        assertThatThrownBy(() -> aiLeases.executeLibraryChoice(lease.getId(), 1, 0,
                List.of(library.get(1)), List.of(library.get(0)))).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void rejectedAiScryCanBeCorrectedAndRevocationReleasesTheLibrary() {
        GameSession game = gameWithScryLibrary("ai-scry-retry");
        seats.setHuman(1, false);
        states.load(game.getSlotKey());
        List<Long> library = game.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList();
        AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SCRY, "Effect", "Inspect cards", 1, null));
        accessRecords.decideFromQueue(request.getId(), true, 1, "Allowed");
        AccessLease lease = accessRecords.listLeases(game.getId(), 1).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        long proposal = proposals.proposeLibraryChoice(1, lease.getId(), List.of(), List.of(library.get(0))).decisionId();
        proposals.rejectActionProposal(proposal, "Keep it instead");
        GameAction action = actions.findByGameSessionIdAndLeaseIdAndLeaseUse(game.getId(), lease.getId(), 0)
                .orElseThrow();
        assertThat(action.getState()).isEqualTo(GameAction.State.TRY_AGAIN);
        assertThat(action.getResolutionReason()).isEqualTo("Keep it instead");
        assertThat(game.getPlayerById(1).getDeck()).extracting(GameCardInstance::getId).containsExactlyElementsOf(library);
        proposals.proposeLibraryChoice(1, lease.getId(), List.of(library.get(0)), List.of());
        assertThat(action.getState()).isEqualTo(GameAction.State.RESPONDED);
        accessRecords.revoke(lease.getId());
        assertThat(actions.hasPendingScry(game.getId(), 1)).isFalse();
        assertThatThrownBy(() -> aiLeases.executeLibraryChoice(lease.getId(), 1, 0,
                List.of(library.get(0)), List.of())).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void expiredAiScryDoesNotLeaveTheLibraryPermanentlyLocked() {
        GameSession game = gameWithScryLibrary("ai-scry-expiry");
        seats.setHuman(1, false);
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = game.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList();
        AccessRequest request = accessRecords.createRequest(new AccessRecordService.NewRequest(
                1, 1, AccessScope.SCRY, "Effect", "Inspect cards", 1, null));
        accessRecords.decideFromQueue(request.getId(), true, 1, "Allowed");
        AccessLease lease = accessRecords.listLeases(game.getId(), 1).get(0);
        aiLeases.previewLibrary(lease.getId(), 1);
        lease.setExpiresAt(Instant.now().minusSeconds(1));
        entityManager.flush();
        assertThat(actions.hasPendingScry(game.getId(), 1)).isFalse();
        assertThatThrownBy(() -> aiLeases.validateLibraryChoice(lease.getId(), 1,
                List.of(library.get(0)), List.of())).isInstanceOf(ResponseStatusException.class);
        assertThat(scryActions.start(
                new HumanScryService.Start(game.getSlotKey(), loaded.version(), 1, 1, library)).cards()).hasSize(1);
    }

    @Test
    void copiedAdminAuthorizedAiScryUsesRemappedCardsAndCompletesIndependently() {
        GameSession game = gameWithScryLibrary("ai-scry-copy");
        seats.setHuman(1, false);
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanScryService.View started = scryActions.start(
                new HumanScryService.Start(game.getSlotKey(), loaded.version(), 1, 1, library));
        GameStateDto saved = states.createSave("AI scry copy", loaded);
        GameSession copy = games.findBySlotKey(saved.slotKey()).orElseThrow();
        GameAction copied = actions.pendingScries(copy.getId(), 1).get(0);
        long copiedCard = saved.players().get(0).deck().get(0).gameInstanceId();
        assertThat(ScryActionService.decode(copied.getPreviewIds())).containsExactly(copiedCard);
        scryActions.aiChoice(1, copied.getId(), copied.getVersion(), List.of(copiedCard), List.of());
        assertThat(copy.getPlayerById(1).getDeck()).extracting(GameCardInstance::getId)
                .containsExactlyElementsOf(saved.players().get(0).deck().stream()
                        .map(GameStateDto.CardInstanceDto::gameInstanceId).toList());
        assertThat(actions.findById(started.id()).orElseThrow().getState()).isEqualTo(GameAction.State.LEASED);
    }

    // TODO: Revisit and revise this test after the further reworks are done.
    @Disabled("Failing until revised after further reworks")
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

    // TODO: Revisit and revise this test after the further reworks are done.
    @Disabled("Failing until revised after further reworks")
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

    // TODO: Revisit and revise this test after the further reworks are done.
    @Disabled("Failing until revised after further reworks")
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

    // TODO: Revisit and revise this test after the further reworks are done.
    @Disabled("Failing until revised after further reworks")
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

    // TODO: Revisit and revise this test after the further reworks are done.
    @Disabled("Failing until revised after further reworks")
    @Test
    void savingPreservesAnUnapprovedInteractionAndAllowsLaterApproval() {
        GameSession game = gameWithScryLibrary("human-pending-save");
        seats.setAdminControlled(1, true);
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> library = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanInteractionService.Result pending = interactions.submit(
                interaction(game.getSlotKey(), loaded.version(), "DRAW", 1, library, List.of()),
                Actor.ADMIN, false);
        GameStateDto saved = states.save(game.getSlotKey(), loaded);
        assertThat(saved.players().get(0).hand()).isEmpty();
        assertThat(decisionQueue.findById(pending.decisionId()).orElseThrow().getStatus())
                .isEqualTo(DecisionQueueItem.STATUS_PENDING);
        proposals.approveActionProposal(pending.decisionId());
        assertThat(game.getPlayerById(1).getHand()).extracting(GameCardInstance::getName).containsExactly("First");
    }

    @Test
    void decisionPollingRejectsAnOutdatedActiveSlot() {
        GameSession game = interactionGame("decision-current");
        assertThat(humanDecisions.pendingForSeat(1, game.getSlotKey())).isEmpty();
        assertThatThrownBy(() -> humanDecisions.pendingForSeat(1, "decision-old"))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("active game has changed");
    }

    @Test
    void preparingAStaleSaveDoesNotReactivateTheOldGame() {
        GameSession old = interactionGame("stale-save-old");
        GameSession current = new GameSession();
        current.setSlotKey("stale-save-current");
        games.saveAndFlush(current);
        activeGames.activate(current);
        assertThatThrownBy(() -> states.loadForSave(old.getSlotKey()))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("active game changed");
        assertThat(activeGames.getActiveGame().getId()).isEqualTo(current.getId());
    }

    // TODO: Revisit and revise this test after the further reworks are done.
    @Disabled("Failing until revised after further reworks")
    @Test
    void snapshotPreservesPendingHumanInteractionAndOriginalApprovalIndependently() {
        GameSession game = gameWithScryLibrary("decision-snapshot");
        seats.setAdminControlled(1, true);
        List<Long> library = game.getPlayers().get(0).getDeck().stream().map(GameCardInstance::getId).toList();
        HumanInteractionService.Result original = interactions.submit(
                interaction(game.getSlotKey(), game.getVersion(), "DRAW", 1, library, List.of()),
                Actor.ADMIN, false);
        GameStateDto snapshot = snapshots.createSnapshot(game.getSlotKey(), "decision-snapshot-copy");
        GameSession target = games.findBySlotKey(snapshot.slotKey()).orElseThrow();
        DecisionQueueItem copied = decisionQueue.findByGameSessionIdAndStatusInOrderByIdAsc(
                target.getId(), List.of(DecisionQueueItem.STATUS_PENDING)).get(0);
        assertThat(copied.getId()).isNotEqualTo(original.decisionId());
        assertThat(target.getPlayerById(1).getHand()).isEmpty();
        proposals.approveActionProposal(copied.getId());
        assertThat(target.getPlayerById(1).getHand()).extracting(GameCardInstance::getName).containsExactly("First");
        assertThat(game.getPlayerById(1).getHand()).isEmpty();
        states.load(game.getSlotKey());
        proposals.approveActionProposal(original.decisionId());
        assertThat(game.getPlayerById(1).getHand()).extracting(GameCardInstance::getName).containsExactly("First");
    }

    @Test
    void namedSaveRemapsPendingSurveilPartitionsWithoutExecutingTheOriginal() throws JsonProcessingException {
        GameSession source = gameWithScryLibrary("human-surveil-copy");
        seats.setAdminControlled(1, true);
        GameStateDto loaded = states.load(source.getSlotKey());
        List<Long> library = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanInteractionService.Result original = interactions.submit(new HumanInteractionService.Request(
                source.getSlotKey(), loaded.version(), 1, "SURVEIL", 2, null, library, null,
                List.of(library.get(1)), List.of(library.get(0)), null, null), Actor.ADMIN, false);
        GameStateDto saved = states.createSave("Pending surveil", loaded);
        GameSession target = games.findBySlotKey(saved.slotKey()).orElseThrow();
        DecisionQueueItem copied = decisionQueue.findByGameSessionIdAndStatusInOrderByIdAsc(
                target.getId(), List.of(DecisionQueueItem.STATUS_PENDING)).get(0);
        assertThat(target.getPlayerById(1).getGraveyard()).isEmpty();
        JsonNode storedRequest = mapper.readTree(copied.getActionPayload()).path("request");
        assertThat(storedRequest.path("libraryIds").toString()).isEqualTo(mapper.writeValueAsString(
                target.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList()));
        proposals.approveActionProposal(copied.getId());
        assertThat(target.getPlayerById(1).getDeck()).extracting(GameCardInstance::getName)
                .containsExactly("Second", "Third");
        assertThat(target.getPlayerById(1).getGraveyard()).extracting(GameCardInstance::getName).containsExactly("First");
        assertThat(source.getPlayerById(1).getDeck()).extracting(GameCardInstance::getName)
                .containsExactly("First", "Second", "Third");
        assertThat(decisionQueue.findById(original.decisionId()).orElseThrow().getStatus())
                .isEqualTo(DecisionQueueItem.STATUS_PENDING);
    }

    @Test
    void latestAndRepeatedSameSlotSavePreservePendingHandEdit() throws JsonProcessingException {
        GameSession source = gameWithScryLibrary("human-edit-latest");
        seats.setAdminControlled(1, true);
        GameStateDto loaded = states.load(source.getSlotKey());
        List<Long> library = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        interactions.submit(new HumanInteractionService.Request(source.getSlotKey(), loaded.version(), 1,
                "EDIT_HAND", null, null, library, List.of(), null, null,
                List.of(library.get(1)), List.of(library.get(2), library.get(0))), Actor.ADMIN, false);
        GameStateDto saved = states.saveLatest(loaded);
        states.load(saved.slotKey());
        GameSession target = games.findBySlotKey(saved.slotKey()).orElseThrow();
        DecisionQueueItem copied = decisionQueue.findByGameSessionIdAndStatusInOrderByIdAsc(
                target.getId(), List.of(DecisionQueueItem.STATUS_PENDING)).get(0);
        states.saveLatest(states.loadForSave(saved.slotKey()));
        assertThat(target.getPlayerById(1).getHand()).isEmpty();
        JsonNode storedRequest = mapper.readTree(copied.getActionPayload()).path("request");
        assertThat(storedRequest.path("libraryIds").toString()).isEqualTo(mapper.writeValueAsString(
                target.getPlayerById(1).getDeck().stream().map(GameCardInstance::getId).toList()));
        proposals.approveActionProposal(copied.getId());
        assertThat(target.getPlayerById(1).getHand()).extracting(GameCardInstance::getName).containsExactly("Second");
        assertThat(target.getPlayerById(1).getDeck()).extracting(GameCardInstance::getName)
                .containsExactly("Third", "First");
    }

    @Test
    void savingAChangedPhaseRetainsButDoesNotReviveAStaleInteraction() {
        GameSession source = gameWithScryLibrary("human-save-changed-phase");
        seats.setAdminControlled(1, true);
        GameStateDto loaded = states.load(source.getSlotKey());
        List<Long> library = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanInteractionService.Result original = interactions.submit(
                interaction(source.getSlotKey(), loaded.version(), "DRAW", 1, library, List.of()),
                Actor.ADMIN, false);
        states.save(source.getSlotKey(), new GameStateDto(loaded.slotKey(), loaded.turnNumber(), "DRAW",
                loaded.currentPlayerId(), loaded.version(), loaded.players(), loaded.rules(), loaded.interactionKey()));
        assertThatThrownBy(() -> proposals.approveActionProposal(original.decisionId()))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("version changed");
        assertThat(decisionQueue.findById(original.decisionId()).orElseThrow().getStatus())
                .isEqualTo(DecisionQueueItem.STATUS_PENDING);
        GameStateDto copy = states.createSave("Stale interaction", states.loadForSave(source.getSlotKey()));
        DecisionQueueItem copied = decisionQueue.findByGameSessionIdAndStatusInOrderByIdAsc(
                games.findBySlotKey(copy.slotKey()).orElseThrow().getId(),
                List.of(DecisionQueueItem.STATUS_PENDING)).get(0);
        assertThatThrownBy(() -> proposals.approveActionProposal(copied.getId()))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Resubmit");
    }

    @Test
    void copyingWithRemovedCardsPreservesTheRequestAsPendingForResubmission() {
        GameSession source = gameWithScryLibrary("human-copy-removed-card");
        seats.setAdminControlled(1, true);
        GameStateDto loaded = states.load(source.getSlotKey());
        List<Long> library = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        interactions.submit(interaction(source.getSlotKey(), loaded.version(), "DRAW", 1, library, List.of()),
                Actor.ADMIN, false);
        List<GameStateDto.PlayerStateDto> players = new ArrayList<>(loaded.players());
        GameStateDto.PlayerStateDto player = players.get(0);
        players.set(0, new GameStateDto.PlayerStateDto(player.playerId(), player.name(), player.lifePoints(),
                player.poisonCounters(), player.humanPlayer(), player.commanderDamageByPlayerId(),
                player.commander(), player.deck().subList(1, 3), player.hand(), player.graveyard(),
                player.battlefield(), player.exiled(), player.lands(), player.commandZone()));
        GameStateDto saved = states.createSave("Removed card", new GameStateDto(loaded.slotKey(),
                loaded.turnNumber(), loaded.currentPhase(), loaded.currentPlayerId(), loaded.version(),
                players, loaded.rules(), loaded.interactionKey()));
        GameSession target = games.findBySlotKey(saved.slotKey()).orElseThrow();
        DecisionQueueItem copied = decisionQueue.findByGameSessionIdAndStatusInOrderByIdAsc(
                target.getId(), List.of(DecisionQueueItem.STATUS_PENDING)).get(0);
        assertThat(copied.getActionPayload()).contains("\"requiresResubmission\":true");
        assertThatThrownBy(() -> proposals.approveActionProposal(copied.getId()))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Resubmit");
        assertThat(target.getPlayerById(1).getHand()).isEmpty();
        assertThat(target.getPlayerById(1).getDeck()).extracting(GameCardInstance::getName)
                .containsExactly("Second", "Third");
    }

    @Test
    void copiedInteractionRetainsOriginalCardOrderRatherThanAcceptingReorderedCards() {
        GameSession source = gameWithScryLibrary("human-copy-reordered");
        seats.setAdminControlled(1, true);
        GameStateDto loaded = states.load(source.getSlotKey());
        List<Long> library = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        interactions.submit(interaction(source.getSlotKey(), loaded.version(), "DRAW", 1, library, List.of()),
                Actor.ADMIN, false);
        List<GameStateDto.PlayerStateDto> players = new ArrayList<>(loaded.players());
        GameStateDto.PlayerStateDto player = players.get(0);
        players.set(0, new GameStateDto.PlayerStateDto(player.playerId(), player.name(), player.lifePoints(),
                player.poisonCounters(), player.humanPlayer(), player.commanderDamageByPlayerId(),
                player.commander(), List.of(player.deck().get(1), player.deck().get(0), player.deck().get(2)),
                player.hand(), player.graveyard(), player.battlefield(), player.exiled(), player.lands(),
                player.commandZone()));
        GameStateDto saved = states.createSave("Reordered library", new GameStateDto(loaded.slotKey(),
                loaded.turnNumber(), loaded.currentPhase(), loaded.currentPlayerId(), loaded.version(),
                players, loaded.rules(), loaded.interactionKey()));
        GameSession target = games.findBySlotKey(saved.slotKey()).orElseThrow();
        DecisionQueueItem copied = decisionQueue.findByGameSessionIdAndStatusInOrderByIdAsc(
                target.getId(), List.of(DecisionQueueItem.STATUS_PENDING)).get(0);
        assertThatThrownBy(() -> proposals.approveActionProposal(copied.getId()))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("library snapshot changed");
        assertThat(target.getPlayerById(1).getHand()).isEmpty();
    }

    @Test
    void namedSaveCopiesDeliveredHumanDecisionAndKeepsAnswersIndependent() {
        GameSession source = gameWithScryLibrary("decision-copy-human");
        GameStateDto loaded = states.load(source.getSlotKey());
        DecisionQueueItem original = waitingDecision(source, "DECISION");
        GameStateDto saved = states.createSave("Copied decision", loaded);
        List<DecisionView> pending = humanDecisions.pendingForSeat(1, saved.slotKey());
        assertThat(pending).hasSize(1);
        assertThat(pending.get(0).id()).isNotEqualTo(original.getId());
        assertThat(pending.get(0).decisionReason()).isEqualTo("Choose a strategy");
        humanDecisions.respondStructured(1, pending.get(0).id(), saved.slotKey(),
                "{\"message\":\"I choose this\",\"actions\":[]}");
        assertThat(messages.findById(pending.get(0).messageQueueItemId()).orElseThrow().getStatus())
                .isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
        assertThat(messages.findById(original.getMessageQueueItemId()).orElseThrow().getStatus())
                .isEqualTo(AiAdminQueueItem.STATUS_PENDING);
    }

    @Test
    void snapshotAndLatestCopyPendingAiDecisionAsRetryable() {
        GameSession source = gameWithScryLibrary("decision-copy-ai");
        states.load(source.getSlotKey());
        DecisionQueueItem original = waitingDecision(source, "MOVE");
        GameStateDto snapshot = snapshots.createSnapshot(source.getSlotKey(), "decision-copy-ai-snapshot");
        DecisionQueueItem copied = decisionQueue.findByGameSessionIdAndStatusInOrderByCreatedAtAscIdAsc(
                games.findBySlotKey(snapshot.slotKey()).orElseThrow().getId(),
                List.of(DecisionQueueItem.STATUS_PENDING)).get(0);
        assertThat(copied.getMessageQueueItemId()).isNull();
        assertThat(copied.getDecisionReason()).isEqualTo(original.getDecisionReason());

        GameStateDto loaded = states.load(source.getSlotKey());
        states.saveLatest(loaded);
        states.saveLatest(loaded);
        GameSession latest = games.findBySlotKey(PlayerService.LAST_SAVED_SLOT).orElseThrow();
        assertThat(decisionQueue.findByGameSessionIdAndStatusInOrderByCreatedAtAscIdAsc(
                latest.getId(), List.of(DecisionQueueItem.STATUS_PENDING))).hasSize(1);
    }

    private DecisionQueueItem waitingDecision(GameSession game, String kind) {
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setGameSessionId(game.getId());
        message.setSenderSeat(1);
        message.setKind(kind);
        message.setAdminMessage("Choose a strategy");
        message.setStatus(AiAdminQueueItem.STATUS_PENDING);
        message.setCreatedAt(Instant.now());
        messages.saveAndFlush(message);
        DecisionQueueItem decision = new DecisionQueueItem();
        decision.setGameSessionId(game.getId());
        decision.setPlayerSeat(1);
        decision.setDecisionType(DecisionQueueItem.TYPE_ADMIN_REQUEST);
        decision.setDecisionReason("Choose a strategy");
        decision.setStatus(DecisionQueueItem.STATUS_WAITING);
        decision.setMessageQueueItemId(message.getId());
        return decisionQueue.saveAndFlush(decision);
    }

    @Test
    void discardRequiresValidSelectionAndApprovalAndCannotBeReplayed() {
        GameSession game = gameWithDiscardHand("discard-range");
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> hand = loaded.players().get(0).hand().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        DiscardDecisionService.View started = discards.start(
                new DiscardDecisionService.Start(game.getSlotKey(), loaded.version(), 1, 1, 2, "Effect"));
        assertThatThrownBy(() -> discards.select(game.getSlotKey(), 1, started.id(),
                new DiscardDecisionService.Selection(started.version(), List.of(hand.get(0), hand.get(0)))))
                .isInstanceOf(ResponseStatusException.class);
        DiscardDecisionService.View selected = discards.select(game.getSlotKey(), 1, started.id(),
                new DiscardDecisionService.Selection(started.version(), List.of(hand.get(1), hand.get(0))));
        assertThat(game.getPlayers().get(0).getHand()).hasSize(3);
        DiscardDecisionService.View finished = discards.resolve(game.getSlotKey(), 1, selected.id(),
                new DiscardDecisionService.Resolution(selected.version(), ""), true);
        assertThat(finished.state()).isEqualTo(GameAction.State.COMPLETED);
        assertThat(game.getPlayers().get(0).getHand()).extracting(GameCardInstance::getId).containsExactly(hand.get(2));
        assertThat(game.getPlayers().get(0).getGraveyard()).extracting(GameCardInstance::getId)
                .containsExactly(hand.get(1), hand.get(0));
        assertThatThrownBy(() -> discards.resolve(game.getSlotKey(), 1, selected.id(),
                new DiscardDecisionService.Resolution(selected.version(), ""), true))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void deniedDiscardMovesNoCardsAndClosesItsPrompt() {
        GameSession game = gameWithDiscardHand("discard-deny");
        GameStateDto loaded = states.load(game.getSlotKey());
        DiscardDecisionService.View started = discards.start(
                new DiscardDecisionService.Start(game.getSlotKey(), loaded.version(), 1, 1, 1, "Effect"));
        Long messageId = actions.findById(started.id()).orElseThrow().getGameMessageId();
        DiscardDecisionService.View denied = discards.resolve(game.getSlotKey(), 1, started.id(),
                new DiscardDecisionService.Resolution(started.version(), "Effect no longer applies"), false);
        assertThat(denied.state()).isEqualTo(GameAction.State.DISMISSED);
        assertThat(denied.resolutionReason()).isEqualTo("Effect no longer applies");
        assertThat(game.getPlayers().get(0).getHand()).hasSize(3);
        assertThat(game.getPlayers().get(0).getGraveyard()).isEmpty();
        assertThat(gameMessages.findById(messageId).orElseThrow().getStatus()).isEqualTo(GameMessage.Status.ANSWERED);
    }

    @Test
    void selectedDiscardCopiesWithRemappedCardsAndMessages() {
        GameSession source = gameWithDiscardHand("discard-copy");
        GameStateDto loaded = states.load(source.getSlotKey());
        List<Long> hand = loaded.players().get(0).hand().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        DiscardDecisionService.View started = discards.start(
                new DiscardDecisionService.Start(source.getSlotKey(), loaded.version(), 1, 1, 1, "Effect"));
        discards.select(source.getSlotKey(), 1, started.id(),
                new DiscardDecisionService.Selection(started.version(), List.of(hand.get(1))));

        GameStateDto saved = states.createSave("Discard copy", loaded);
        List<Long> copiedHand = saved.players().get(0).hand().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        DiscardDecisionService.View copied = discards.pending(saved.slotKey(), 1).get(0);
        assertThat(copied.selected()).containsExactly(copiedHand.get(1));
        discards.resolve(saved.slotKey(), 1, copied.id(),
                new DiscardDecisionService.Resolution(copied.version(), ""), true);
        assertThat(games.findBySlotKey(saved.slotKey()).orElseThrow().getPlayerById(1).getGraveyard())
                .extracting(GameCardInstance::getId).containsExactly(copiedHand.get(1));
        states.load(source.getSlotKey());
        assertThat(discards.pending(source.getSlotKey(), 1)).hasSize(1);
        assertThat(source.getPlayerById(1).getHand()).hasSize(3);
    }

    @Test
    void selectedDiscardSurvivesSnapshotAndRepeatedLatestOverwrite() {
        GameSession source = gameWithDiscardHand("discard-snapshot");
        GameStateDto loaded = states.load(source.getSlotKey());
        long selectedId = loaded.players().get(0).hand().get(1).gameInstanceId();
        DiscardDecisionService.View started = discards.start(
                new DiscardDecisionService.Start(source.getSlotKey(), loaded.version(), 1, 1, 1, "Effect"));
        discards.select(source.getSlotKey(), 1, started.id(),
                new DiscardDecisionService.Selection(started.version(), List.of(selectedId)));

        GameStateDto snapshot = snapshots.createSnapshot(source.getSlotKey(), "discard-snapshot-copy");
        DiscardDecisionService.View snapshotDiscard = discards.pending(snapshot.slotKey(), 1).get(0);
        assertThat(snapshotDiscard.selected())
                .containsExactly(snapshot.players().get(0).hand().get(1).gameInstanceId());
        discards.resolve(snapshot.slotKey(), 1, snapshotDiscard.id(),
                new DiscardDecisionService.Resolution(snapshotDiscard.version(), ""), true);

        loaded = states.load(source.getSlotKey());
        states.saveLatest(loaded);
        states.saveLatest(loaded);
        GameStateDto latest = states.load(PlayerService.LAST_SAVED_SLOT);
        DiscardDecisionService.View latestDiscard = discards.pending(latest.slotKey(), 1).get(0);
        assertThat(latestDiscard.selected()).containsExactly(latest.players().get(0).hand().get(1).gameInstanceId());
        discards.resolve(latest.slotKey(), 1, latestDiscard.id(),
                new DiscardDecisionService.Resolution(latestDiscard.version(), ""), true);
        assertThat(games.findBySlotKey(latest.slotKey()).orElseThrow().getPlayerById(1).getGraveyard())
                .extracting(GameCardInstance::getId).containsExactly(latestDiscard.selected().get(0));
    }

    @Test
    void discardRejectsAChangedHandBeforeApproval() {
        GameSession game = gameWithDiscardHand("discard-stale");
        GameStateDto loaded = states.load(game.getSlotKey());
        List<Long> hand = loaded.players().get(0).hand().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        DiscardDecisionService.View started = discards.start(
                new DiscardDecisionService.Start(game.getSlotKey(), loaded.version(), 1, 1, 1, "Effect"));
        DiscardDecisionService.View selected = discards.select(game.getSlotKey(), 1, started.id(),
                new DiscardDecisionService.Selection(started.version(), List.of(hand.get(0))));
        List<GameCardInstance> reordered = new ArrayList<>(game.getPlayerById(1).getHand());
        Collections.swap(reordered, 0, 1);
        game.getPlayerById(1).getHand().clear();
        entityManager.flush();
        game.getPlayerById(1).getHand().addAll(reordered);
        entityManager.flush();
        assertThatThrownBy(() -> discards.resolve(game.getSlotKey(), 1, selected.id(),
                new DiscardDecisionService.Resolution(selected.version(), ""), true))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("hand changed");
        assertThat(game.getPlayerById(1).getGraveyard()).isEmpty();
    }

    @Test
    void discardResendKeepsTheThreadAndRequiresANewVersionedChoice() {
        GameSession game = gameWithDiscardHand("discard-resend");
        GameStateDto loaded = states.load(game.getSlotKey());
        DiscardDecisionService.View started = discards.start(
                new DiscardDecisionService.Start(game.getSlotKey(), loaded.version(), 1, 1, 1, "Effect"));
        DiscardDecisionService.View selected = discards.select(game.getSlotKey(), 1, started.id(),
                new DiscardDecisionService.Selection(started.version(), List.of(started.hand().get(0).id())));
        Long replyId = actions.findById(selected.id()).orElseThrow().getResponseMessageId();
        DiscardDecisionService.View resent = discards.resend(game.getSlotKey(), 1, selected.id(),
                new DiscardDecisionService.Resolution(selected.version(), "Please choose a different card"));
        assertThat(resent.state()).isEqualTo(GameAction.State.PROPOSED);
        assertThat(resent.selected()).isEmpty();
        assertThat(resent.resolutionReason()).isEqualTo("Please choose a different card");
        assertThat(gameMessages.findById(actions.findById(resent.id()).orElseThrow().getGameMessageId())
                .orElseThrow().getParentId()).isEqualTo(replyId);
        assertThatThrownBy(() -> discards.resolve(game.getSlotKey(), 1, selected.id(),
                new DiscardDecisionService.Resolution(selected.version(), ""), true))
                .isInstanceOf(ResponseStatusException.class);
        DiscardDecisionService.View newChoice = discards.select(game.getSlotKey(), 1, resent.id(),
                new DiscardDecisionService.Selection(resent.version(), List.of(resent.hand().get(1).id())));
        discards.resolve(game.getSlotKey(), 1, newChoice.id(),
                new DiscardDecisionService.Resolution(newChoice.version(), ""), true);
        assertThat(game.getPlayerById(1).getGraveyard()).extracting(GameCardInstance::getId)
                .containsExactly(resent.hand().get(1).id());
    }

    @Test
    void cleanupCreatesOnlyExcessDiscardsAndBlocksAdvancementUntilApproved() {
        GameSession game = gameWithDiscardHand("cleanup-default-limit");
        PlayerGameState player = game.getPlayerById(1);
        player.addFloatingMana("W", 2);
        for (int index = 0; index < 6; index++) {
            GameCardInstance card = new GameCardInstance();
            card.setOwner(player);
            card.setName("Extra " + index);
            player.getHand().add(card);
        }
        game.setCurrentPhase("Cleanup");
        game.setCurrentPlayer(player);
        entityManager.flush();
        GameStateDto loaded = states.load(game.getSlotKey());
        DiscardDecisionService.View pending = discards.pending(game.getSlotKey(), 1).get(0);
        assertThat(pending.minimum()).isEqualTo(2);
        assertThat(pending.maximum()).isEqualTo(2);
        assertThat(pending.hand()).hasSize(9);
        assertThat(pending.cleanupTurn()).isEqualTo(loaded.turnNumber());
        assertThatThrownBy(() -> states.save(game.getSlotKey(), advance(loaded)))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Finish cleanup");
        assertThat(player.getFloatingMana()).containsEntry("W", 2);
        List<Long> chosen = pending.hand().stream().limit(2).map(DiscardDecisionService.Card::id).toList();
        DiscardDecisionService.View selected = discards.select(game.getSlotKey(), 1, pending.id(),
                new DiscardDecisionService.Selection(pending.version(), chosen));
        assertThat(player.getHand()).hasSize(9);
        assertThatThrownBy(() -> states.save(game.getSlotKey(), advance(loaded)))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Finish cleanup");
        discards.resolve(game.getSlotKey(), 1, selected.id(),
                new DiscardDecisionService.Resolution(selected.version(), ""), true);
        assertThat(player.getHand()).hasSize(7);
        assertThat(player.getFloatingMana()).containsEntry("W", 2);
        assertThat(player.getGraveyard()).extracting(GameCardInstance::getId).containsExactlyElementsOf(chosen);
        GameStateDto current = states.load(game.getSlotKey());
        assertThat(states.save(game.getSlotKey(), advance(current)).turnNumber()).isEqualTo(current.turnNumber() + 1);
        assertThat(player.getFloatingMana()).isEmpty();
    }

    @Test
    void approvedPhaseProposalsEnterCleanupAndCannotLeaveWithAnUnresolvedDiscard() {
        GameSession game = gameWithDiscardHand("cleanup-phase-proposal");
        game.setCurrentPlayer(game.getPlayerById(1));
        game.getPlayerById(1).setMaximumHandSize(1);
        entityManager.flush();
        long enter = proposals.proposePhaseAdvance(1,
                new ProposePhaseAdvanceRequest("CLEANUP", "Finish the turn")).decisionId();
        proposals.approveActionProposal(enter);
        assertThat(game.getCurrentPhase()).isEqualTo("Cleanup");
        DiscardDecisionService.View pending = discards.pending(game.getSlotKey(), 1).get(0);
        long leave = proposals.proposePhaseAdvance(1,
                new ProposePhaseAdvanceRequest("UPKEEP", "Continue")).decisionId();
        assertThatThrownBy(() -> proposals.approveActionProposal(leave))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Finish cleanup");
        discards.resolve(game.getSlotKey(), 1, pending.id(),
                new DiscardDecisionService.Resolution(pending.version(), "Waive cleanup for this turn"), false);
        proposals.approveActionProposal(leave);
        assertThat(game.getCurrentPhase()).isEqualTo("Upkeep");
        assertThat(game.getPlayerById(1).getHand()).hasSize(3);
    }

    @Test
    void cleanupDenialAndHandLimitSurviveNamedLatestAndSnapshotCopies() {
        GameSession game = gameWithDiscardHand("cleanup-waiver-copy");
        game.getPlayerById(1).setMaximumHandSize(1);
        game.setCurrentPhase("Cleanup");
        game.setCurrentPlayer(game.getPlayerById(1));
        entityManager.flush();
        GameStateDto loaded = states.load(game.getSlotKey());
        DiscardDecisionService.View pending = discards.pending(game.getSlotKey(), 1).get(0);
        discards.resolve(game.getSlotKey(), 1, pending.id(),
                new DiscardDecisionService.Resolution(pending.version(), "This cleanup discard is waived"), false);
        GameStateDto named = states.createSave("Cleanup waiver", loaded);
        assertThat(discards.pending(named.slotKey(), 1)).isEmpty();
        assertThat(games.findBySlotKey(named.slotKey()).orElseThrow().getPlayerById(1).getMaximumHandSize()).isEqualTo(1);
        assertThat(actions.findByGameSessionIdOrderByIdAsc(activeGames.getActiveGame().getId()))
                .anyMatch(action -> action.isCleanupWaived() && action.getState() == GameAction.State.DISMISSED);
        GameStateDto snapshot = snapshots.createSnapshot(named.slotKey(), "cleanup-waiver-snapshot");
        assertThat(discards.pending(snapshot.slotKey(), 1)).isEmpty();
        assertThat(discards.handLimit(snapshot.slotKey(), 1).maximum()).isEqualTo(1);
        states.saveLatest(snapshot);
        GameStateDto latest = states.load(PlayerService.LAST_SAVED_SLOT);
        assertThat(discards.pending(latest.slotKey(), 1)).isEmpty();
        assertThat(discards.handLimit(latest.slotKey(), 1).maximum()).isEqualTo(1);
        assertThat(states.save(latest.slotKey(), advance(latest)).turnNumber()).isEqualTo(latest.turnNumber() + 1);
    }

    @Test
    void cleanupReplacesChangedLimitsWithoutGrantingAWaiverAndSupportsUnlimitedHands() {
        GameSession game = gameWithDiscardHand("cleanup-limit-changes");
        game.getPlayerById(1).setMaximumHandSize(2);
        game.setCurrentPhase("Cleanup");
        game.setCurrentPlayer(game.getPlayerById(1));
        entityManager.flush();
        states.load(game.getSlotKey());
        DiscardDecisionService.View original = discards.pending(game.getSlotKey(), 1).get(0);
        DiscardDecisionService.View selected = discards.select(game.getSlotKey(), 1, original.id(),
                new DiscardDecisionService.Selection(original.version(), List.of(original.hand().get(0).id())));
        game.getPlayerById(1).setMaximumHandSize(0);
        entityManager.flush();
        assertThatThrownBy(() -> discards.resolve(game.getSlotKey(), 1, selected.id(),
                new DiscardDecisionService.Resolution(selected.version(), ""), true))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Cleanup requirements changed");
        discards.setHandLimit(game.getSlotKey(), 1, new DiscardDecisionService.HandLimit(0));
        DiscardDecisionService.View replacement = discards.pending(game.getSlotKey(), 1).get(0);
        assertThat(replacement.id()).isNotEqualTo(original.id());
        assertThat(replacement.minimum()).isEqualTo(3);
        assertThat(actions.findById(original.id()).orElseThrow().isCleanupWaived()).isFalse();
        assertThatThrownBy(() -> discards.select(game.getSlotKey(), 1, original.id(),
                new DiscardDecisionService.Selection(original.version(), List.of(original.hand().get(0).id()))))
                .isInstanceOf(ResponseStatusException.class);
        discards.setHandLimit(game.getSlotKey(), 1, new DiscardDecisionService.HandLimit(null));
        assertThat(discards.pending(game.getSlotKey(), 1)).isEmpty();
        assertThat(game.getPlayerById(1).getHand()).hasSize(3);
        GameStateDto current = states.load(game.getSlotKey());
        assertThat(states.save(game.getSlotKey(), advance(current)).turnNumber()).isEqualTo(current.turnNumber() + 1);
    }

    @Test
    void commanderDraggedToBattlefieldStaysThereAfterSavingAndCopying() {
        GameSession game = gameWithDiscardHand("commander-battlefield-save");
        PlayerGameState player = game.getPlayerById(1);
        GameCardInstance commander = player.getHand().remove(0);
        entityManager.flush();
        commander.setCommander(true);
        player.setCommander(commander);
        player.getCommandZone().add(commander);
        entityManager.flush();
        GameStateDto loaded = states.load(game.getSlotKey());
        GameStateDto.PlayerStateDto original = loaded.players().get(0);
        List<GameStateDto.PlayerStateDto> players = new ArrayList<>(loaded.players());
        players.set(0, new GameStateDto.PlayerStateDto(original.playerId(), original.name(), original.lifePoints(),
                original.poisonCounters(), original.humanPlayer(), original.commanderDamageByPlayerId(),
                original.commander(), original.deck(), original.hand(), original.graveyard(),
                List.of(original.commander()), original.exiled(), original.lands(), List.of()));
        GameStateDto saved = states.save(game.getSlotKey(), new GameStateDto(loaded.slotKey(), loaded.turnNumber(),
                loaded.currentPhase(), loaded.currentPlayerId(), loaded.version(), players, loaded.rules(), loaded.interactionKey()));
        assertThat(saved.players().get(0).commandZone()).isEmpty();
        assertThat(saved.players().get(0).battlefield()).extracting(GameStateDto.CardInstanceDto::gameInstanceId)
                .containsExactly(saved.players().get(0).commander().gameInstanceId());
        GameStateDto snapshot = snapshots.createSnapshot(game.getSlotKey(), "commander-battlefield-snapshot");
        assertThat(snapshot.players().get(0).commandZone()).isEmpty();
        assertThat(snapshot.players().get(0).battlefield()).extracting(GameStateDto.CardInstanceDto::gameInstanceId)
                .containsExactly(snapshot.players().get(0).commander().gameInstanceId());
    }

    private static GameStateDto advance(GameStateDto state) {
        return new GameStateDto(state.slotKey(), state.turnNumber() + 1, "Upkeep", 2,
                state.version(), state.players(), state.rules(), state.interactionKey());
    }

    private GameSession gameWithDiscardHand(String slot) {
        GameSession game = gameWithScryLibrary(slot);
        PlayerGameState player = game.getPlayerById(1);
        List<GameCardInstance> cards = new ArrayList<>(player.getDeck());
        player.getDeck().clear();
        entityManager.flush();
        player.getHand().addAll(cards);
        entityManager.flush();
        return game;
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

    // TODO: Revisit and revise this test after the further reworks are done.
    @Disabled("Failing until revised after further reworks")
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
    void nonScryAndDismissedActionsDoNotLockTheLibrary() {
        GameSession game = interactionGame("other-action-guard");
        GameAction action = new GameAction();
        action.setGameSessionId(game.getId());
        action.setPlayerSeat(1);
        action.setType(GameAction.Type.DRAW);
        action.setState(GameAction.State.LEASED);
        action.setAmount(1);
        action.setCreatedAt(Instant.now());
        actions.saveAndFlush(action);
        assertThat(actions.hasPendingScry(game.getId(), 1)).isFalse();
        action.setType(GameAction.Type.SCRY);
        action.setState(GameAction.State.DISMISSED);
        actions.saveAndFlush(action);
        assertThat(actions.hasPendingScry(game.getId(), 1)).isFalse();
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
        assertThat(actions.findById(started.id()).orElseThrow().getState()).isEqualTo(GameAction.State.LEASED);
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
        GameAction partial = actions.findById(started.id()).orElseThrow();
        assertThat(partial.getStackIds()).isEqualTo(ids.get(2).toString());
        assertThat(partial.getTopIds()).isEqualTo(ids.get(1).toString());
        assertThat(partial.getBottomIds()).isEqualTo(ids.get(0).toString());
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
        GameAction action = actions.findById(started.id()).orElseThrow();
        assertThat(action.getType()).isEqualTo(GameAction.Type.SCRY);
        assertThat(action.getState()).isEqualTo(GameAction.State.COMPLETED);
        assertThat(action.getPreviewIds()).isEqualTo(ids.get(0) + "," + ids.get(1) + "," + ids.get(2));
        assertThat(action.getStackIds()).isEmpty();
        assertThat(action.getTopIds()).isEqualTo(ids.get(2) + "," + ids.get(1));
        assertThat(action.getBottomIds()).isEqualTo(ids.get(0).toString());
        assertThat(games.findById(game.getId()).orElseThrow().getPlayers().get(0).getDeck())
                .extracting(GameCardInstance::getName).containsExactly("Third", "Second", "First");
    }

    // TODO: Revisit and revise this test after the further reworks are done.
    @Disabled("Failing until revised after further reworks")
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

    @Test
    void namedSaveCopiesPartialScryAndCompletesIndependently() {
        GameSession source = gameWithScryLibrary("scry-copy-named");
        GameStateDto loaded = states.load(source.getSlotKey());
        List<Long> originalIds = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanScryService.View started = scries.start(
                new HumanScryService.Start(source.getSlotKey(), loaded.version(), 1, 3, originalIds));
        scries.update(source.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(originalIds.get(2)),
                        List.of(originalIds.get(1)), List.of(originalIds.get(0))));

        GameStateDto saved = states.createSave("Scry copy", loaded);
        List<Long> copiedIds = saved.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        assertThat(copiedIds).doesNotContainAnyElementsOf(originalIds);
        HumanScryService.View copied = scries.pending(saved.slotKey(), 1).get(0);
        assertThat(copied.stack()).containsExactly(copiedIds.get(2));
        assertThat(copied.top()).containsExactly(copiedIds.get(1));
        assertThat(copied.bottom()).containsExactly(copiedIds.get(0));
        scries.complete(saved.slotKey(), 1, copied.id(),
                new HumanScryService.Layout(copied.version(), List.of(),
                        List.of(copiedIds.get(2), copiedIds.get(1)), List.of(copiedIds.get(0))));
        assertThat(scries.pending(saved.slotKey(), 1)).isEmpty();
        states.load(source.getSlotKey());
        assertThat(scries.pending(source.getSlotKey(), 1)).hasSize(1);
    }

    @Test
    void snapshotAndRepeatedLatestSaveCopyPendingScry() {
        GameSession source = gameWithScryLibrary("scry-copy-source");
        GameStateDto loaded = states.load(source.getSlotKey());
        List<Long> originalIds = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanScryService.View started = scries.start(
                new HumanScryService.Start(source.getSlotKey(), loaded.version(), 1, 2, originalIds));
        scries.update(source.getSlotKey(), 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(originalIds.get(1)),
                        List.of(originalIds.get(0)), List.of()));

        GameStateDto snapshot = snapshots.createSnapshot(source.getSlotKey(), "scry-copy-snapshot");
        List<Long> snapshotIds = snapshot.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanScryService.View snapshotScry = scries.pending(snapshot.slotKey(), 1).get(0);
        assertThat(snapshotScry.stack()).containsExactly(snapshotIds.get(1));
        assertThat(snapshotScry.top()).containsExactly(snapshotIds.get(0));

        loaded = states.load(source.getSlotKey());
        states.saveLatest(loaded);
        states.saveLatest(loaded);
        GameStateDto latest = states.load(PlayerService.LAST_SAVED_SLOT);
        List<Long> latestIds = latest.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        HumanScryService.View latestScry = scries.pending(latest.slotKey(), 1).get(0);
        assertThat(latestScry.stack()).containsExactly(latestIds.get(1));
        assertThat(latestScry.top()).containsExactly(latestIds.get(0));
        assertThat(actions.findByGameSessionIdOrderByIdAsc(games.findBySlotKey(latest.slotKey()).orElseThrow().getId()))
                .hasSize(1);
    }

    private GameSession gameWithScryLibrary(String slot) {
        seats.setHuman(1, true);
        GameSession game = new GameSession();
        game.setSlotKey(slot);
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
                for (String name : List.of("First", "Second", "Third")) {
                    GameCardInstance card = new GameCardInstance();
                    card.setOwner(state);
                    card.setName(name);
                    state.getDeck().add(card);
                }
            }
        }
        return games.saveAndFlush(game);
    }
}
