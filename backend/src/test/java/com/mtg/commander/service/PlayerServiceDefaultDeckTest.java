package com.mtg.commander.service;

import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameCardInstanceRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.PreparedDeckRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class PlayerServiceDefaultDeckTest {
    @Test
    void missingDeckIsReportedBeforeExistingCardsAreChanged() {
        GameSessionRepository sessions = mock(GameSessionRepository.class);
        PreparedDeckRepository decks = mock(PreparedDeckRepository.class);
        GameCardInstanceRepository cards = mock(GameCardInstanceRepository.class);
        PlayerService service = new PlayerService(sessions, decks, cards, mock(EntityManager.class));

        assertThatThrownBy(() -> service.prepareDefaultTemplate(new GameSession()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Serah & Venat");
        verifyNoInteractions(cards);
    }
}
