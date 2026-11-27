package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiGameInformationServiceTest {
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

    private static AiGameInformationService serviceFor(GameSession activeGame) {
        ActiveGameService activeGameService = mock(ActiveGameService.class);
        when(activeGameService.getActiveGame()).thenReturn(activeGame);
        return new AiGameInformationService(activeGameService);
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
