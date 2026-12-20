package com.mtg.commander.webapp;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.service.HumanScryService;
import com.mtg.commander.service.PlayerSeatService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

class HumanScryControllerTest {
    private final HumanScryService scries = mock(HumanScryService.class);
    private final SeatAccessService access = mock(SeatAccessService.class);
    private final PlayerSeatService seats = mock(PlayerSeatService.class);
    private final HumanScryController controller = new HumanScryController(scries, access, seats);

    @Test
    void onlyTheAuthenticatedSeatOrAdministratorCanReadAScry() {
        when(seats.listSeats()).thenReturn(List.of(
                new PlayerSeatDto(1, true, null, true),
                new PlayerSeatDto(2, true, null, true)));
        assertForbidden(() -> controller.pending("slot", 1));
        verifyNoInteractions(scries);
        when(access.authenticatedPlayerSeat()).thenReturn(1);
        controller.pending("slot", 1);
        verify(scries).pending("slot", 1);
        assertForbidden(() -> controller.pending("slot", 2));
        when(access.authenticatedAsHumanAdmin()).thenReturn(true);
        controller.pending("slot", 2);
        verify(scries).pending("slot", 2);
    }

    @Test
    void administratorCanCheckAnAiConfiguredSeatWithoutChangingItsScry() {
        when(access.authenticatedAsHumanAdmin()).thenReturn(true);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, false, null, false)));
        when(scries.pending("slot", 2)).thenReturn(List.of());

        assertThat(controller.pending("slot", 2)).isEmpty();
        HumanScryService.Layout layout = new HumanScryService.Layout(0, List.of(), List.of(), List.of());
        assertForbidden(() -> controller.update(1, "slot", 2, layout));
        verify(scries, never()).update("slot", 2, 1, layout);
    }

    private static void assertForbidden(Runnable action) {
        assertThatThrownBy(action::run).isInstanceOfSatisfying(ResponseStatusException.class,
                error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
    }
}
