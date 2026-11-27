package com.mtg.commander.webapp;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.service.AiGameInformationService;
import com.mtg.commander.service.PlayerSeatService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiGameControllerTest {
    @Test
    void privateHandUsesSeatResolvedFromApiKey() {
        AiGameInformationService gameInformation = mock(AiGameInformationService.class);
        PlayerSeatService playerSeats = mock(PlayerSeatService.class);
        AiGameDtos.PrivateCards hand = new AiGameDtos.PrivateCards(3, List.of());
        when(playerSeats.findSeatByApiKey("seat-key")).thenReturn(Optional.of(3));
        when(gameInformation.getHand(3)).thenReturn(hand);

        AiGameController controller = new AiGameController(gameInformation, playerSeats);

        assertThat(controller.getHand("seat-key")).isSameAs(hand);
        verify(gameInformation).getHand(3);
    }

    @Test
    void privateHandRejectsMissingApiKey() {
        AiGameController controller = new AiGameController(
                mock(AiGameInformationService.class), mock(PlayerSeatService.class));

        assertThatThrownBy(() -> controller.getHand(null))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode().value())
                .isEqualTo(401);
    }
}
