package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameCardCounter;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiGameInformationServiceTest {
    @Test
    void battlefieldTokenStacksPreservePublicCharacteristicsAndPlayerBoundaries() {
        GameSession game = gameWithPlayer();
        PlayerGameState player = game.getPlayers().get(0);
        for (int i = 0; i < 3; i++) {
            GameCardInstance token = card("Knight", "Vigilance");
            token.setToken(true);
            token.setTypeLine("Creature Knight");
            token.setColours(List.of("White"));
            token.setPower("2");
            token.setToughness("2");
            token.getCounters().add(new GameCardCounter(token, "PLUS_ONE_PLUS_ONE", "+1/+1", 2));
            player.getBattlefield().add(token);
        }
        GameCardInstance temporary = card("Knight", "Vigilance");
        temporary.setToken(true);
        temporary.setTemporaryToken(true);
        temporary.setTapped(true);
        player.getBattlefield().add(temporary);
        GameCardInstance hidden = card("Secret", "Secret");
        hidden.setToken(true);
        hidden.setFaceDown(true);
        player.getBattlefield().add(hidden);
        PlayerGameState opponent = new PlayerGameState();
        opponent.setPlayerId(2);
        game.getPlayers().add(opponent);

        List<AiGameDtos.PlayerTokenStacks> result = serviceFor(game).getBattlefieldTokenStacks();
        assertThat(result.get(0).stacks()).hasSize(2);
        AiGameDtos.TokenStack knights = result.get(0).stacks().get(0);
        assertThat(knights.quantity()).isEqualTo(3);
        assertThat(knights.card().colours()).containsExactly("White");
        assertThat(knights.card().counters().get(0).amount()).isEqualTo(2);
        assertThat(result.get(0).stacks().get(1).temporary()).isTrue();
        assertThat(result.get(0).stacks().get(1).card().tapped()).isTrue();
        assertThat(result.get(1).stacks()).isEmpty();
    }

    @Test
    void publicExileHidesFaceDownCardIdentity() {
        GameSession activeGame = gameWithPlayer();
        GameCardInstance hiddenCard = card("Secret card", "Secret oracle text");
        hiddenCard.setFaceDown(true);
        activeGame.getPlayers().get(0).getExiled().add(hiddenCard);
        GameCardInstance publicCard = card("Public card", "Public oracle text");
        activeGame.getPlayers().get(0).getExiled().add(publicCard);

        AiGameInformationService service = serviceFor(activeGame);

        List<AiGameDtos.Card> cards = service.getPublicExile().get(0).cards();
        assertThat(cards).extracting(AiGameDtos.Card::name)
                .containsExactly("Face-down card", "Public card");
        assertThat(cards.get(0).text()).isNull();
        assertThat(cards.get(0).faceDown()).isTrue();
    }

    @Test
    void privateForetoldCardsOnlyReturnsOwnedForetoldCards() {
        GameSession activeGame = gameWithPlayer();
        PlayerGameState player = activeGame.getPlayers().get(0);
        GameCardInstance foretold = card("Foretold card", "Foretold oracle text");
        foretold.setForetold(true);
        player.getExiled().add(foretold);
        GameCardInstance faceDownForAnotherReason = card("Other hidden card", "Other oracle text");
        faceDownForAnotherReason.setFaceDown(true);
        player.getExiled().add(faceDownForAnotherReason);
        GameCardInstance opponentForetold = card("Opponent foretold card", "Opponent oracle text");
        opponentForetold.setForetold(true);
        PlayerGameState opponent = new PlayerGameState();
        opponent.setPlayerId(2);
        opponent.getExiled().add(opponentForetold);
        activeGame.getPlayers().add(opponent);

        AiGameInformationService service = serviceFor(activeGame);

        AiGameDtos.PrivateCards result = service.getForetoldCards(1);
        assertThat(result.cards()).extracting(AiGameDtos.PrivateCard::name)
                .containsExactly("Foretold card");
    }

    @Test
    void publicProjectionsLabelForetoldPlaceholdersAndLeakNoHiddenData() throws Exception {
        GameSession activeGame = gameWithPlayer();
        PlayerGameState player = activeGame.getPlayers().get(0);
        GameCardInstance foretold = card("Secret foretold name", "Secret foretold text");
        foretold.setForetold(true);
        player.getExiled().add(foretold);
        GameCardInstance handCard = card("Secret hand card", "Secret hand text");
        player.getHand().add(handCard);
        GameCardInstance deckCard = card("Secret deck card", "Secret deck text");
        player.getDeck().add(deckCard);

        AiGameInformationService service = serviceFor(activeGame);
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        String json = mapper.writeValueAsString(List.of(
                service.getPublicExile(), service.getPlayers(), service.getBattlefield(),
                service.getGraveyards(), service.getCommandZones(), service.getLands(),
                service.getGameState()));

        assertThat(service.getPublicExile().get(0).cards()).extracting(AiGameDtos.Card::name)
                .containsExactly("Foretold");
        assertThat(json).doesNotContain("Secret").doesNotContain("instanceId");
        assertThat(service.getPlayers().get(0).handSize()).isEqualTo(1);
        assertThat(service.getPlayers().get(0).deckSize()).isEqualTo(1);
    }

    @Test
    void insightsAreExplicitlyHeuristicAndUseOnlyPublicBattlefieldData() {
        GameSession activeGame = gameWithPlayer();
        PlayerGameState player = activeGame.getPlayers().get(0);
        player.getHand().add(card("Secret hand card", "Private text"));
        GameCardInstance creature = card("Public creature", "Public text");
        creature.setTypeLine("Creature");
        creature.setPower("3");
        player.getBattlefield().add(creature);

        AiGameDtos.Insights insights = serviceFor(activeGame).getInsights();

        assertThat(insights.classification()).isEqualTo("HEURISTIC_SUGGESTION_NOT_A_RULES_RULING");
        assertThat(insights.seats().get(0).permanentCount()).isEqualTo(1);
        assertThat(insights.seats().get(0).strongestCreatureName()).isEqualTo("Public creature");
    }

    private static AiGameInformationService serviceFor(GameSession activeGame) {
        ActiveGameService activeGameService = mock(ActiveGameService.class);
        when(activeGameService.getActiveGame()).thenReturn(activeGame);
        return new AiGameInformationService(activeGameService, mock(GameStateService.class));
    }

    private static GameSession gameWithPlayer() {
        GameSession game = new GameSession();
        PlayerGameState player = new PlayerGameState();
        player.setPlayerId(1);
        game.getPlayers().add(player);
        return game;
    }

    private static GameCardInstance card(String name, String text) {
        GameCardInstance card = new GameCardInstance();
        card.setName(name);
        card.setText(text);
        return card;
    }
}
