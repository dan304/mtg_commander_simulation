package com.mtg.commander.service;

import com.mtg.commander.dto.BattlefieldFeatureDtos.StackActionRequest;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameCardInstanceRepository;
import com.mtg.commander.repository.GameSessionRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;

class BattlefieldFeatureServiceTest {
    @Test
    void stackActionsStayWithinTheSelectedPlayerAndSeparateTemporaryTokens() {
        GameSession session = new GameSession();
        PlayerGameState player = new PlayerGameState();
        PlayerGameState opponent = new PlayerGameState();
        session.getPlayers().add(player);
        session.getPlayers().add(opponent);
        GameCardInstance source = token();
        GameCardInstance same = token();
        GameCardInstance temporary = token();
        temporary.setTemporaryToken(true);
        GameCardInstance opposing = token();
        player.getBattlefield().add(source);
        player.getBattlefield().add(same);
        player.getBattlefield().add(temporary);
        opponent.getBattlefield().add(opposing);

        GameSessionRepository sessions = mock(GameSessionRepository.class);
        GameCardInstanceRepository instances = mock(GameCardInstanceRepository.class);
        when(sessions.findBySlotKey("game")).thenReturn(Optional.of(session));
        when(instances.findById(1L)).thenReturn(Optional.of(source));
        PublicGameEventService events = mock(PublicGameEventService.class);
        BattlefieldFeatureService service = new BattlefieldFeatureService(sessions, instances,
                mock(EntityManager.class), events);

        assertThatThrownBy(() -> service.actOnStack("game", action(3)))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        verify(events, never()).recordAutomatic(any(), any());
        service.actOnStack("game", action(2));
        verify(events).recordAutomatic(session, "Battlefield token action TAP affected 2 token(s).");
        assertThat(source.isTapped()).isTrue();
        assertThat(same.isTapped()).isTrue();
        assertThat(temporary.isTapped()).isFalse();
        assertThat(opposing.isTapped()).isFalse();
    }

    private static StackActionRequest action(int quantity) {
        return new StackActionRequest(1L, quantity, "TAP", false, null, null, 0, null);
    }

    private static GameCardInstance token() {
        GameCardInstance token = new GameCardInstance();
        token.setName("Spirit");
        token.setToken(true);
        token.setText("Flying");
        return token;
    }
}
