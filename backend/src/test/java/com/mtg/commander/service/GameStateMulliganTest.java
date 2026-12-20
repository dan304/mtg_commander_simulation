package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.GameCardInstanceRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.PendingScryRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameStateMulliganTest {
    @Test
    void cannotAdvanceToTurnTwoWhileAPlayerMustStillBottomCards() {
        GameSession game = new GameSession();
        game.setActiveGame(true);
        PlayerGameState player = new PlayerGameState();
        player.setMulliganCount(3);
        game.getPlayers().add(player);
        PlayerService players = mock(PlayerService.class);
        when(players.ensureSlot("game")).thenReturn(game);
        GameStateService service = new GameStateService(mock(GameSessionRepository.class), mock(GameCardInstanceRepository.class),
                mock(CardRepository.class), players, mock(EntityManager.class), mock(FreshGameInitializer.class),
                mock(ActiveGameService.class), mock(AiVisibilityService.class), mock(AiMemoryService.class),
                mock(PendingScryRepository.class), mock(DecisionQueueRepository.class));

        assertThatThrownBy(() -> service.save("game", new GameStateDto("game", 2, "UPKEEP", 2, 0, null)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("finish selecting mulligan bottom cards");
        assertThat(game.getTurnNumber()).isEqualTo(1);
    }
}
