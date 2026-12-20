package com.mtg.commander.webapp;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.repository.GameCardInstanceRepository;
import com.mtg.commander.service.PlayerSeatService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SeatAccessInteractionTest {
    private final PlayerSeatService seats = mock(PlayerSeatService.class);
    private final SeatAccessService access = new SeatAccessService(seats, mock(GameCardInstanceRepository.class));

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void pinPlayerCannotActForAnotherSeat() {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "player", null, List.of(new SimpleGrantedAuthority("ROLE_PLAYER_SEAT_1"))));
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(1, true, null, true)));
        access.authorizeSeat(1, "interact");
        assertThatThrownBy(() -> access.authorizeSeat(2, "interact"))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void unauthenticatedAdminAuthorityDoesNotGrantAdminAccess() {
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                "admin", null, List.of(new SimpleGrantedAuthority("ROLE_HUMAN")));
        authentication.setAuthenticated(false);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThat(access.authenticatedAsHumanAdmin()).isFalse();
    }

    @Test
    void anonymousSharedDeviceRemainsAvailableOnlyWithoutProtectedSeats() {
        access.authorizeSeat(1, "interact");
        when(seats.hasProtectedSeats()).thenReturn(true);
        assertThatThrownBy(() -> access.authorizeSeat(1, "interact"))
                .isInstanceOf(ResponseStatusException.class);
    }
}
