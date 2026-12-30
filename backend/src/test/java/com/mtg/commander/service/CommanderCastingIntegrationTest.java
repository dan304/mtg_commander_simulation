package com.mtg.commander.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.GameStateDto.CardInstanceDto;
import com.mtg.commander.dto.GameStateDto.PlayerStateDto;
import com.mtg.commander.dto.OrchestratorDtos.CreateDecisionResponse;
import com.mtg.commander.dto.OrchestratorDtos.ProposeCastSpellRequest;
import com.mtg.commander.dto.OrchestratorDtos.PlayableCardCandidate;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
    private final PublicGameEventService publicEvents = mock(PublicGameEventService.class);
    private final GameCardInstance commander = card(11L, "Leader", "{G}", "Creature", true, 2);
    private final ActionProposalService service = new ActionProposalService(active, orchestrator, decisions,
            mock(AiAdminQueueItemRepository.class), Clock.systemUTC(), new ObjectMapper(), mock(EntityManager.class),
            publicEvents, mock(BattlefieldFeatureService.class), mock(AiLeaseService.class),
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
    void commanderUsesFloatingManaForItsTaxAndAnnouncesPaymentAndRemainingPool() {
        player.setFloatingMana(Map.of("G", 1, "C", 4));
        player.getLands().addAll(List.of(land(), land(), land()));
        service.proposeCastSpell(1, new ProposeCastSpellRequest(null, null, "", 11L, "COMMAND_ZONE"));
        service.approveActionProposal(3L);
        assertThat(player.getFloatingMana()).containsExactlyEntriesOf(Map.of("C", 2));
        assertThat(player.getCommandZone()).isEmpty();
        assertThat(player.getLands()).noneMatch(GameCardInstance::isTapped);
        verify(publicEvents).recordAutomatic(game, "Player 1 played Leader; mana spent: C=2, G=1; life paid: 0; "
                + "floating mana remaining: C=2. Spell effects require manual resolution.");
        decision.setStatus(DecisionQueueItem.STATUS_RESOLVED);
        assertThatThrownBy(() -> service.approveActionProposal(3L)).isInstanceOf(ResponseStatusException.class);
        assertThat(player.getFloatingMana()).containsExactlyEntriesOf(Map.of("C", 2));
    }

    @Test
    void handCastCombinesFloatingManaWithOnlyNecessaryTappedSources() {
        GameCardInstance spell = card(12L, "Spell", "{2}{U}", "Instant", false, 0);
        GameCardInstance island = card(21L, "Island", "", "Basic Land — Island", false, 0);
        GameCardInstance forest = land();
        player.getHand().add(spell);
        player.getLands().addAll(List.of(island, forest));
        player.setFloatingMana(Map.of("C", 1, "G", 1));
        service.proposeCastSpell(1, new ProposeCastSpellRequest("Spell", null, "", 12L, "HAND"));
        service.approveActionProposal(3L);
        assertThat(player.getFloatingMana()).isEmpty();
        assertThat(island.isTapped()).isTrue();
        assertThat(forest.isTapped()).isFalse();
        assertThat(player.getGraveyard()).containsExactly(spell);
        verify(publicEvents).recordAutomatic(game, "Player 1 played Spell; mana spent: C=1, G=1, U=1; life paid: 0; "
                + "floating mana remaining: none. Spell effects require manual resolution.");
    }

    @Test
    void failedCastLeavesFloatingManaAndTheCardUntouched() {
        GameCardInstance spell = card(12L, "Spell", "{G}{G}", "Instant", false, 0);
        player.getHand().add(spell);
        player.setFloatingMana(Map.of("G", 1));
        service.proposeCastSpell(1, new ProposeCastSpellRequest("Spell", null, "", 12L, "HAND"));
        assertThatThrownBy(() -> service.approveActionProposal(3L)).isInstanceOf(ResponseStatusException.class);
        assertThat(player.getFloatingMana()).containsExactlyEntriesOf(Map.of("G", 1));
        assertThat(player.getHand()).containsExactly(spell);
        assertThat(player.getGraveyard()).isEmpty();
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
    void humanHandCastPaysManaHonoursTappedAndUsesOnlyTheShownFaceCost() {
        GameCardInstance spell = card(12L, "Spell", "{5}{G}", "Creature", false, 0);
        Card catalog = mock(Card.class);
        when(catalog.isDoubleFaced()).thenReturn(true);
        when(catalog.face(false)).thenReturn(new Card.Face("Back", "", "{G}", "Creature", "1", "1", null));
        spell.setCatalogCard(catalog);
        assertThat(spell.getManaCost(false)).isNotNull();
        spell.applyFace(false);
        player.getHand().add(spell);
        assertThatThrownBy(() -> service.proposeHumanCast(1, 12L, "HAND", true))
                .isInstanceOf(ResponseStatusException.class);
        GameCardInstance forest = land();
        player.getLands().add(forest);
        when(decisions.findByIdAndGameSessionId(3L, 1L)).thenReturn(Optional.of(decision));

        service.proposeHumanCast(1, 12L, "HAND", true);
        service.approveActionProposal(3L);

        assertThat(player.getBattlefield()).containsExactly(spell);
        assertThat(spell.isTapped()).isTrue();
        assertThat(forest.isTapped()).isTrue();
    }

    @Test
    void commanderTaxIsOnlyPaidWhenCastFromTheCommandZone() {
        player.getCommandZone().clear();
        player.getHand().add(commander);
        player.getLands().add(land());

        service.proposeHumanCast(1, 11L, "HAND", false);
        service.approveActionProposal(3L);

        assertThat(player.getBattlefield()).containsExactly(commander);
        assertThat(commander.getCommanderManaTax()).isEqualTo(2);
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
        PlayerStateDto pooled = new PlayerStateDto(1, "Human", 40, 0, true, Map.of(), leader,
                List.of(), List.of(hand), List.of(), List.of(), List.of(), List.of(), List.of(leader),
                Map.of("G", 1, "C", 2));
        PlayableCardEstimateService.PlayableHints pooledHints = PlayableCardEstimateService.getPlayableHints(
                new GameStateDto("slot", 1, "Main", 1, 0, List.of(pooled)), 1, false, true);
        assertThat(pooledHints.handIndexes()).containsExactly(0);
        assertThat(pooledHints.commanderPlayable()).isTrue();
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
    void commanderLandDropForecastsAreOptionalAndDoNotChangeZonesOrTax() {
        commander.setManaCostString("{2}{U}");
        GameCardInstance island = card(21L, "Island", "", "Basic Land — Island", false, 0);
        player.getHand().add(island);
        player.getLands().addAll(List.of(land(), land(), land(), land()));
        List<GameCardInstance> hand = List.copyOf(player.getHand());
        List<GameCardInstance> commandZone = List.copyOf(player.getCommandZone());
        List<GameCardInstance> lands = List.copyOf(player.getLands());
        assertThat(PlayableCardEstimateService.getPlayableCardsOnHand(player, false, true)).containsExactly(island);
        for (int attempt = 0; attempt < 3; attempt++) {
            assertThat(PlayableCardEstimateService.getPlayableCardsOnHand(player, true, true))
                    .containsExactly(island, commander);
            assertThat(player.getHand()).containsExactlyElementsOf(hand);
            assertThat(player.getCommandZone()).containsExactlyElementsOf(commandZone);
            assertThat(player.getLands()).containsExactlyElementsOf(lands).noneMatch(GameCardInstance::isTapped);
            assertThat(commander.getCommanderManaTax()).isEqualTo(2);
            assertThat(commander.getManaCostString()).isEqualTo("{2}{U}");
        }
        island.setTapped(true);
        assertThat(PlayableCardEstimateService.getPlayableCardsOnHand(player, true, true)).containsExactly(island);
        island.setTapped(false);
        commander.setCommander(false);
        assertThat(PlayableCardEstimateService.getPlayableCardsOnHand(player, true, true)).containsExactly(island);
        CardInstanceDto unflagged = dto(11L, "Leader", "{2}{U}", "Creature", false, 4);
        PlayerStateDto snapshot = new PlayerStateDto(1, "Human", 40, 0, true, Map.of(), unflagged,
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(unflagged),
                Map.of("U", 1, "C", 6));
        assertThat(PlayableCardEstimateService.getPlayableHints(
                new GameStateDto("slot", 1, "Main", 1, 0, List.of(snapshot)), 1, true, true)
                .commanderPlayable()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void commanderProposalAndExecutionApplyFourOrSixGenericManaWithoutChangingPrintedCost(int tax) {
        commander.setManaCostString("{2}{U}");
        commander.setCommanderManaTax(tax);
        player.setFloatingMana(Map.of("U", 1, "C", 1 + tax));
        ProposeCastSpellRequest request = new ProposeCastSpellRequest(null, null, "", 11L, "COMMAND_ZONE");
        assertThatThrownBy(() -> service.proposeCastSpell(1, request)).isInstanceOf(ResponseStatusException.class);
        assertThat(player.getFloatingMana()).containsExactlyInAnyOrderEntriesOf(Map.of("U", 1, "C", 1 + tax));
        player.setFloatingMana(Map.of("U", 1, "C", 2 + tax));
        service.proposeCastSpell(1, request);
        service.approveActionProposal(3L);
        assertThat(player.getFloatingMana()).isEmpty();
        assertThat(player.getCommandZone()).isEmpty();
        assertThat(player.getBattlefield()).containsExactly(commander);
        assertThat(commander.getManaCostString()).isEqualTo("{2}{U}");
        assertThat(commander.getCommanderManaTax()).isEqualTo(tax);
        verify(publicEvents).recordAutomatic(game, "Player 1 played Leader; mana spent: C=" + (2 + tax)
                + ", U=1; life paid: 0; floating mana remaining: none. Spell effects require manual resolution.");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 2, 4})
    void commanderEstimatesRequireExactManaAndTheCorrectColourWithoutDuplicatingCandidates(int tax) {
        commander.setManaCostString("{2}{U}");
        commander.setCommanderManaTax(tax);
        GameCardInstance spell = card(12L, "Spell", "{U}", "Instant", false, 4);
        GameCardInstance island = card(21L, "Island", "", "Basic Land — Island", false, 0);
        player.getHand().add(spell);
        player.getLands().add(island);
        for (int index = 1; index < 2 + tax; index++) {
            player.getLands().add(land());
        }
        assertThat(PlayableCardEstimateService.getPlayableCardsOnHand(player, false, true)).containsExactly(spell);
        player.getLands().add(land());
        for (int attempt = 0; attempt < 3; attempt++) {
            assertThat(PlayableCardEstimateService.getPlayableCardsOnHand(player, false, true))
                    .containsExactly(spell, commander);
            assertThat(player.getCommandZone()).containsExactly(commander);
            assertThat(player.getHand()).containsExactly(spell);
            assertThat(player.getLands()).hasSize(3 + tax).noneMatch(GameCardInstance::isTapped);
            assertThat(commander.getCommanderManaTax()).isEqualTo(tax);
            assertThat(commander.getManaCost(true).getColouredMana()).containsExactlyInAnyOrderEntriesOf(Map.of("cl", 2, "U", 1));
        }
        player.getHand().add(commander);
        assertThat(PlayableCardEstimateService.getPlayableCardsOnHand(player, false, true)).containsExactly(spell, commander);
        player.getLands().remove(island);
        player.getLands().add(land());
        assertThat(PlayableCardEstimateService.getPlayableCardsOnHand(player, false, true)).isEmpty();
        assertThat(commander.getManaCostString()).isEqualTo("{2}{U}");
    }

    @Test
    void aiCandidatesExposeExactSourceAndTaxWithoutChangingLegacyPlayableCards() {
        GameCardInstance hand = card(12L, "Leader", "{2}{U}", "Creature", false, 4);
        commander.setManaCostString("{2}{U}");
        player.getHand().add(hand);
        GameStateService gameStates = mock(GameStateService.class);
        when(gameStates.getPlayableCardsOnHand(1L, 1, false, true)).thenReturn(List.of(hand, commander));
        AiGameInformationService information = new AiGameInformationService(active, gameStates);

        List<PlayableCardCandidate> candidates = information.playableCardCandidatesForPlayer(game, 1);
        assertThat(candidates).extracting(PlayableCardCandidate::cardInstanceId).containsExactly(12L, 11L);
        assertThat(candidates).extracting(PlayableCardCandidate::sourceZone).containsExactly("HAND", "COMMAND_ZONE");
        assertThat(candidates.get(0).colouredMana()).containsExactlyInAnyOrderEntriesOf(Map.of("cl", 2, "U", 1));
        assertThat(candidates.get(1).colouredMana()).containsExactlyInAnyOrderEntriesOf(Map.of("cl", 4, "U", 1));
        assertThat(candidates.get(1).manaCost()).isEqualTo("{2}{U}");
        commander.setCommanderManaTax(4);
        List<PlayableCardCandidate> increased = information.playableCardCandidatesForPlayer(game, 1);
        assertThat(increased.get(1).colouredMana()).containsExactlyInAnyOrderEntriesOf(Map.of("cl", 6, "U", 1));
        assertThat(increased.get(1).manaCost()).isEqualTo("{2}{U}");
        assertThat(increased.get(0).colouredMana()).containsExactlyInAnyOrderEntriesOf(Map.of("cl", 2, "U", 1));
        assertThat(commander.getManaCostString()).isEqualTo("{2}{U}");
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
