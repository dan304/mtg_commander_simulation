package com.mtg.commander.service;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameSessionRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GameSnapshotServiceTest {
    private final GameSessionRepository sessions = mock(GameSessionRepository.class);
    private final PlayerService players = mock(PlayerService.class);
    private final GameStateService states = mock(GameStateService.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final FreshGameInitializer initializer = mock(FreshGameInitializer.class);
    private final GameSnapshotService service = new GameSnapshotService(
            sessions, players, states, entityManager, initializer, mock(GameActionCopyService.class));

    @Test
    void preservesRulesAndCardFlagsInSnapshot() {
        GameSession source = new GameSession();
        source.setSlotKey("source");
        source.setGameMode("CUSTOM");
        source.setPlayerCount(2);
        source.setStartingLife(30);
        source.setManaRule("HEARTSTONE");
        source.setPeaceTimeTurns(3);

        PlayerGameState player = new PlayerGameState();
        ReflectionTestUtils.setField(player, "id", 1L);
        player.setPlayerId(1);
        player.setGameSession(source);
        source.getPlayers().add(player);

        GameCardInstance token = new GameCardInstance();
        ReflectionTestUtils.setField(token, "id", 2L);
        token.setOwner(player);
        token.setName("Legendary token");
        token.setToken(true);
        token.setLegendary(true);
        token.setTemporaryToken(true);
        player.getBattlefield().add(token);
        when(players.ensureSlot("source")).thenReturn(source);

        service.createSnapshot("source", "snapshot");

        ArgumentCaptor<GameSession> targetCaptor = ArgumentCaptor.forClass(GameSession.class);
        verify(sessions).saveAndFlush(targetCaptor.capture());
        GameSession target = targetCaptor.getValue();
        assertThat(target.getGameMode()).isEqualTo("CUSTOM");
        assertThat(target.getPlayerCount()).isEqualTo(2);
        assertThat(target.getStartingLife()).isEqualTo(30);
        assertThat(target.getManaRule()).isEqualTo("HEARTSTONE");
        assertThat(target.getPeaceTimeTurns()).isEqualTo(3);
        GameCardInstance copiedToken = target.getPlayers().get(0).getBattlefield().get(0);
        assertThat(copiedToken).isNotSameAs(token);
        assertThat(copiedToken.isToken()).isTrue();
        assertThat(copiedToken.isLegendary()).isTrue();
        assertThat(copiedToken.isTemporaryToken()).isTrue();
    }
}
