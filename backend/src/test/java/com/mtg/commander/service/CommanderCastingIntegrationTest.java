package com.mtg.commander.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.GameStateDto.CardInstanceDto;
import com.mtg.commander.dto.GameStateDto.PlayerStateDto;
import com.mtg.commander.dto.OrchestratorDtos.CreateDecisionResponse;
import com.mtg.commander.dto.OrchestratorDtos.ProposeCastSpellRequest;
import com.mtg.commander.dto.OrchestratorDtos.PlayableCardCandidate;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommanderCastingIntegrationTest {
    private final ActiveGameService active = mock(ActiveGameService.class);
    private final OrchestratorService orchestrator = mock(OrchestratorService.class);
    private final DecisionQueueRepository decisions = mock(DecisionQueueRepository.class);
    private final GameSession game = new GameSession();
    private final PlayerGameState player = new PlayerGameState();
    private final DecisionQueueItem decision = new DecisionQueueItem();
    private final GameCardInstance commander = card(11L, "Leader", "{G}", "Creature", true, 2);
    private final ActionProposalService service = new ActionProposalService(active, orchestrator, decisions,
            mock(AiAdminQueueItemRepository.class), Clock.systemUTC(), new ObjectMapper(), mock(EntityManager.class),
            mock(PublicGameEventService.class), mock(BattlefieldFeatureService.class), mock(AiLeaseService.class),
            mock(HumanInteractionService.class), mock(DiscardDecisionService.class));

    @BeforeEach
    void setUp() {
        game.setId(1L);
        player.setPlayerId(1);
        player.setLifePoints(40);
        player.setCommander(commander);
        player.getCommandZone().add(commander);
        game.getPlayers().add(player);
        decision.setPlayerSeat(1);
        when(active.getActiveGame()).thenReturn(game);
        when(decisions.findByIdAndGameSessionId(3L, 1L)).thenReturn(Optional.of(decision));
        when(orchestrator.createDecision(any())).thenReturn(new CreateDecisionResponse(3L, "PENDING", Instant.now()));
    }

    @Test
    void commandZoneCastUsesExactInstanceAndRevalidatesBeforeMoving() {
        player.getHand().add(card(12L, "Leader", "{G}", "Creature", false, 0));
        player.getLands().addAll(List.of(land(), land(), land()));
        service.proposeCastSpell(1, new ProposeCastSpellRequest(null, null, "", 11L, "COMMAND_ZONE"));
        assertThat(decision.getActionPayload()).contains("\"cardInstanceId\":11", "\"sourceZone\":\"COMMAND_ZONE\"");
        player.getLands().get(0).setTapped(true);
        assertThatThrownBy(() -> service.approveActionProposal(3L)).isInstanceOf(ResponseStatusException.class);
        assertThat(player.getCommandZone()).containsExactly(commander);
        player.getLands().get(0).setTapped(false);
        service.approveActionProposal(3L);
        assertThat(player.getCommandZone()).isEmpty();
        assertThat(player.getBattlefield()).containsExactly(commander);
        assertThat(commander.isSummoningSick()).isTrue();
        assertThat(commander.getCommanderManaTax()).isEqualTo(2);
        assertThat(player.getHand()).hasSize(1);
        assertThat(player.getLands()).allMatch(GameCardInstance::isTapped);
        decision.setStatus(DecisionQueueItem.STATUS_RESOLVED);
        assertThatThrownBy(() -> service.approveActionProposal(3L)).isInstanceOf(ResponseStatusException.class);
        assertThat(player.getLifePoints()).isEqualTo(40);
        verify(orchestrator).resolveExecutedAction(3L);
    }

    @Test
    void handCastingUsesTheSameConcreteManaPayment() {
        GameCardInstance spell = card(12L, "Spell", "{G}", "Creature", false, 0);
        player.getHand().add(spell);
        player.getLands().addAll(List.of(land(), land()));
        service.proposeCastSpell(1, new ProposeCastSpellRequest("Spell", null, "", 12L, "HAND"));
        service.approveActionProposal(3L);
        assertThat(player.getHand()).isEmpty();
        assertThat(player.getBattlefield()).containsExactly(spell);
        assertThat(player.getLands().stream().filter(GameCardInstance::isTapped).count()).isEqualTo(1);
    }
    @Test
    void commandZoneRequiresFlagIdMembershipAndAffordableCost() {
        ProposeCastSpellRequest request = new ProposeCastSpellRequest(null, null, null, 11L, "COMMAND_ZONE");
        assertThatThrownBy(() -> service.proposeCastSpell(1, request)).isInstanceOf(ResponseStatusException.class);
        player.getLands().addAll(List.of(land(), land(), land()));
        commander.setCommander(false);
        assertThatThrownBy(() -> service.proposeCastSpell(1, request)).isInstanceOf(ResponseStatusException.class);
        commander.setCommander(true);
        assertThatThrownBy(() -> service.proposeCastSpell(1,
                new ProposeCastSpellRequest("Leader", null, null, null, "COMMAND_ZONE")))
                .isInstanceOf(ResponseStatusException.class);
        player.getCommandZone().clear();
        player.getBattlefield().add(commander);
        assertThatThrownBy(() -> service.proposeCastSpell(1, request)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void estimatesOnlyFlaggedCommandZoneCardsAndUsesUnsavedManaSources() {
        CardInstanceDto leader = dto(11L, "Leader", "{G}", "Creature", true, 2);
        CardInstanceDto greenLand = dto(21L, "Forest", "", "Basic Land — Forest", false, 0);
        CardInstanceDto hand = dto(12L, "Spell", "{G}", "Instant", false, 0);
        PlayerStateDto playerDto = new PlayerStateDto(1, "Human", 40, 0, true, Map.of(), leader,
                List.of(), List.of(hand), List.of(), List.of(), List.of(), List.of(greenLand), List.of(leader));
        GameStateDto state = new GameStateDto("slot", 1, "Main", 1, 0, List.of(playerDto));
        PlayableCardEstimateService.PlayableHints hints = PlayableCardEstimateService.getPlayableHints(
                state, 1, false, true);
        assertThat(hints.handIndexes()).containsExactly(0);
        assertThat(hints.commanderPlayable()).isFalse();
        PlayerStateDto rich = new PlayerStateDto(1, "Human", 40, 0, true, Map.of(), leader,
                List.of(), List.of(hand), List.of(), List.of(), List.of(),
                List.of(greenLand, dto(22L, "Forest", "", "Basic Land — Forest", false, 0),
                        dto(23L, "Forest", "", "Basic Land — Forest", false, 0)), List.of(leader));
        hints = PlayableCardEstimateService.getPlayableHints(
                new GameStateDto("slot", 1, "Main", 1, 0, List.of(rich)), 1, false, true);
        assertThat(hints.commanderPlayable()).isTrue();
        assertThat(hints.commanderInstanceId()).isEqualTo(11L);
        assertThat(hints.commanderSourceZone()).isEqualTo("COMMAND_ZONE");
        PlayerStateDto absent = new PlayerStateDto(1, "Human", 40, 0, true, Map.of(), leader,
                List.of(), List.of(hand), List.of(), List.of(), List.of(),
                List.of(greenLand, dto(22L, "Forest", "", "Basic Land — Forest", false, 0),
                        dto(23L, "Forest", "", "Basic Land — Forest", false, 0)), List.of());
        assertThat(PlayableCardEstimateService.getPlayableHints(
                new GameStateDto("slot", 1, "Main", 1, 0, List.of(absent)), 1, false, true)
                .commanderPlayable()).isFalse();
    }

    @Test
    void aiCandidatesExposeExactSourceAndTaxWithoutChangingLegacyPlayableCards() {
        GameCardInstance hand = card(12L, "Leader", "{G}", "Creature", false, 0);
        player.getHand().add(hand);
        GameStateService gameStates = mock(GameStateService.class);
        when(gameStates.getPlayableCardsOnHand(1L, 1, false, true)).thenReturn(List.of(hand, commander));
        AiGameInformationService information = new AiGameInformationService(active, gameStates);

        List<PlayableCardCandidate> candidates = information.playableCardCandidatesForPlayer(game, 1);
        assertThat(candidates).extracting(PlayableCardCandidate::cardInstanceId).containsExactly(12L, 11L);
        assertThat(candidates).extracting(PlayableCardCandidate::sourceZone).containsExactly("HAND", "COMMAND_ZONE");
        assertThat(candidates.get(1).colouredMana()).containsEntry("G", 1).containsEntry("cl", 2);
        assertThat(information.playableCardsForPlayer(game, 1)).extracting((AiGameDtos.PlayableCard card) -> card.name())
                .containsExactly("Leader", "Leader");
        player.getCommandZone().clear();
        assertThat(information.playableCardCandidatesForPlayer(game, 1))
                .extracting(PlayableCardCandidate::cardInstanceId).containsExactly(12L);
    }

    private static GameCardInstance card(Long id, String name, String cost, String type, boolean commander, int tax) {
        GameCardInstance card = new GameCardInstance();
        ReflectionTestUtils.setField(card, "id", id);
        card.setName(name);
        card.setManaCostString(cost);
        card.setTypeLine(type);
        card.setCommander(commander);
        card.setCommanderManaTax(tax);
        return card;
    }

    private static GameCardInstance land() {
        return card(null, "Forest", "", "Basic Land — Forest", false, 0);
    }

    private static CardInstanceDto dto(Long id, String name, String cost, String type, boolean commander, int tax) {
        return new CardInstanceDto(id, null, null, null, name, "", cost, cost, type,
                List.of(), List.of(), null, null, false, false, false, false, false,
                commander, tax, 0, 0, 0, false, false, false, false, false, false, false,
                List.of(), List.of(), null);
    }
}
