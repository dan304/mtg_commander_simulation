package com.mtg.commander.service;

import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PublicGameEvent;
import com.mtg.commander.repository.PublicGameEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class PublicGameEventServiceTest {
    @Test
    void manualEventsRequireValidTextAndTheActiveSave() {
        PublicGameEventRepository events = mock(PublicGameEventRepository.class);
        ActiveGameService active = mock(ActiveGameService.class);
        GameSession game = new GameSession();
        game.setId(7L);
        game.setSlotKey("active");
        when(active.getActiveGame()).thenReturn(game);
        PublicGameEventService service = new PublicGameEventService(events, active,
                Clock.fixed(Instant.EPOCH, ZoneOffset.UTC), mock(ActiveSessionEvents.class));

        assertThatThrownBy(() -> service.addManual("active", " ")).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.addManual("active", "x".repeat(1001)))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.addManual("other", "Public event"))
                .isInstanceOf(ResponseStatusException.class);
        verify(events, never()).save(any());
        service.addManual("active", " Public event ");
        org.mockito.ArgumentCaptor<PublicGameEvent> captured = org.mockito.ArgumentCaptor.forClass(PublicGameEvent.class);
        verify(events).save(captured.capture());
        assertThat(captured.getValue().getDescription()).isEqualTo("Public event");
        assertThat(captured.getValue().getGameSessionId()).isEqualTo(7L);
        assertThat(captured.getValue().getSource()).isEqualTo("ADMIN");
    }

    @Test
    void recentEventsAreBoundedToTheGameAndReturnedChronologically() {
        PublicGameEventRepository events = mock(PublicGameEventRepository.class);
        PublicGameEvent newest = event("Second");
        PublicGameEvent oldest = event("First");
        when(events.findByGameSessionIdOrderByIdDesc(7L, PageRequest.of(0, 20)))
                .thenReturn(List.of(newest, oldest));
        PublicGameEventService service = new PublicGameEventService(events, mock(ActiveGameService.class),
                Clock.systemUTC(), mock(ActiveSessionEvents.class));
        assertThat(service.recent(7L)).extracting(item -> item.description()).containsExactly("First", "Second");
    }

    private static PublicGameEvent event(String description) {
        PublicGameEvent event = new PublicGameEvent();
        event.setDescription(description);
        event.setCreatedAt(Instant.EPOCH);
        return event;
    }
}
