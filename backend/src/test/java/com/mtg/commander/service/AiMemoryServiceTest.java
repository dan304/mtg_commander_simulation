package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.AiRevealedObservation;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiPrivateNoteRepository;
import com.mtg.commander.repository.AiRevealedObservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.PageRequest;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiMemoryServiceTest {
    private GameSession game;
    private AiPrivateNoteRepository notes;
    private AiRevealedObservationRepository observations;
    private AiMemoryService service;

    @BeforeEach
    void setUp() {
        game = new GameSession();
        game.setId(42L);
        ActiveGameService active = mock(ActiveGameService.class);
        when(active.getActiveGame()).thenReturn(game);
        notes = mock(AiPrivateNoteRepository.class);
        observations = mock(AiRevealedObservationRepository.class);
        Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);
        service = new AiMemoryService(active, notes, observations, clock);
    }

    @Test
    void noteIsScopedToCurrentGameAndAuthenticatedSeat() {
        com.mtg.commander.model.AiPrivateNote note = mock(com.mtg.commander.model.AiPrivateNote.class);
        when(note.getGameSessionId()).thenReturn(42L);
        when(note.getSeat()).thenReturn(2);
        when(note.getContent()).thenReturn("Keep the reveal private.");
        when(note.getUpdatedAt()).thenReturn(Instant.parse("2026-01-02T03:04:05Z"));
        when(notes.findByGameSessionIdAndSeat(42L, 2)).thenReturn(Optional.of(note));

        assertThat(service.getNote(2).content()).isEqualTo("Keep the reveal private.");
        verify(notes).findByGameSessionIdAndSeat(42L, 2);
    }

    @Test
    void rejectsNotesThatExceedTheBound() {
        assertThatThrownBy(() -> service.putNote(1, "x".repeat(AiMemoryService.MAX_NOTE_LENGTH + 1)))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void storesObservedCardsOnlyForTheReceivingSeat() {
        AiGameDtos.PrivateCard card = new AiGameDtos.PrivateCard(7L, "Observed card", "Private text",
                "{1}{U}", "Instant", false, false);

        service.recordObservation(game, 1, 3, "Source", "HAND", List.of(card));

        org.mockito.ArgumentCaptor<List<AiRevealedObservation>> captor =
                org.mockito.ArgumentCaptor.forClass(List.class);
        verify(observations).saveAll(captor.capture());
        AiRevealedObservation saved = captor.getValue().get(0);
        assertThat(saved.getGameSessionId()).isEqualTo(42L);
        assertThat(saved.getRecipientSeat()).isEqualTo(1);
        assertThat(saved.getTargetSeat()).isEqualTo(3);
        assertThat(saved.getSourceCardName()).isEqualTo("Source");
        assertThat(saved.getZone()).isEqualTo("HAND");
        assertThat(saved.getCardName()).isEqualTo("Observed card");
    }

    @Test
    void revealedHistoryQueryIsRestrictedToTheRecipientSeat() {
        when(observations.findByGameSessionIdAndRecipientSeatOrderByObservedAtAsc(42L, 2))
                .thenReturn(new ArrayList<>());

        assertThat(service.getRevealedInformation(2)).isEmpty();
        verify(observations).findByGameSessionIdAndRecipientSeatOrderByObservedAtAsc(42L, 2);
    }

    @Test
    void promptObservationsAreBoundedAndScopedToGameAndRecipient() {
        when(observations.findByGameSessionIdAndRecipientSeatAndOutdatedFalseOrderByObservedAtDescIdDesc(42L, 2,
                PageRequest.of(0, 20))).thenReturn(List.of());
        assertThat(service.getRecentRevealedInformation(42L, 2)).isEmpty();
        verify(observations).findByGameSessionIdAndRecipientSeatAndOutdatedFalseOrderByObservedAtDescIdDesc(42L, 2,
                PageRequest.of(0, 20));
    }

    @Test
    void memoriesBecomeOutdatedFourTurnsAfterTheyWereRecorded() {
        when(observations.markOutdated(42L, 3)).thenReturn(2);

        assertThat(service.markOutdated(42L, 7)).isEqualTo(2);
        verify(observations).markOutdated(42L, 3);
    }

    @Test
    void currentMemoriesExcludeOutdatedUnlessRequested() {
        when(observations.findByGameSessionIdAndRecipientSeatAndOutdatedFalseOrderByObservedAtAsc(42L, 2))
                .thenReturn(new ArrayList<>());
        assertThat(service.getRevealedInformation(2, false)).isEmpty();
        verify(observations).findByGameSessionIdAndRecipientSeatAndOutdatedFalseOrderByObservedAtAsc(42L, 2);
    }
}
