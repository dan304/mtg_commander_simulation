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
    void foretoldCardsUseSeatResolvedFromApiKeyAndRejectInvalidKey() {
        AiGameInformationService gameInformation = mock(AiGameInformationService.class);
        PlayerSeatService playerSeats = mock(PlayerSeatService.class);
        AiGameDtos.PrivateCards cards = new AiGameDtos.PrivateCards(2, List.of());
        when(playerSeats.findSeatByApiKey("seat-2")).thenReturn(Optional.of(2));
        when(playerSeats.findSeatByApiKey("bad")).thenReturn(Optional.empty());
        when(gameInformation.getForetoldCards(2)).thenReturn(cards);
        AiGameController controller = new AiGameController(gameInformation, playerSeats);

        assertThat(controller.getForetoldCards("seat-2")).isSameAs(cards);
        assertThatThrownBy(() -> controller.getForetoldCards("bad"))
                .isInstanceOf(ResponseStatusException.class);
        verify(gameInformation, org.mockito.Mockito.never()).getForetoldCards(1);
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

    @Test
    void playableCardsUseOnlyTheAuthenticatedSeat() {
        AiGameInformationService gameInformation = mock(AiGameInformationService.class);
        PlayerSeatService playerSeats = mock(PlayerSeatService.class);
        when(playerSeats.findSeatByApiKey("seat-key")).thenReturn(Optional.of(3));
        List<AiGameDtos.PlayableCard> cards = List.of();
        when(gameInformation.getPlayableCards(3)).thenReturn(cards);
        AiGameController controller = new AiGameController(gameInformation, playerSeats);

        assertThat(controller.getPlayableCards("seat-key")).isSameAs(cards);
        assertThatThrownBy(() -> controller.getPlayableCards(null))
                .isInstanceOf(ResponseStatusException.class);
        verify(gameInformation).getPlayableCards(3);
    }
}
