package com.mtg.commander.service;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.GameActionRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DrawActionServiceTest {
    private GameSession game;
    private PlayerGameState player;
    private ActiveGameService activeGames;
    private GameActionRepository actions;
    private GameMessageService messages;
    private ApplicationEventPublisher events;
    private DrawActionService service;

    @BeforeEach
    void setUp() {
        game = new GameSession();
        game.setId(7L);
        game.setSlotKey("active");
        game.setActiveGame(true);
        player = new PlayerGameState();
        player.setPlayerId(1);
        player.getDeck().add(card(101L, "Top card"));
        player.getDeck().add(card(102L, "Second card"));
        player.getDeck().add(card(103L, "Third card"));
        game.setPlayers(List.of(player));

        activeGames = mock(ActiveGameService.class);
        when(activeGames.activeGameForUpdate()).thenReturn(Optional.of(game));
        actions = mock(GameActionRepository.class);
        when(actions.saveAndFlush(any(GameAction.class))).thenAnswer(invocation -> {
            GameAction action = invocation.getArgument(0);
            action.setId(77L);
            return action;
        });
        messages = mock(GameMessageService.class);
        GameMessage message = new GameMessage();
        message.setId(55L);
        when(messages.send(any(), any(), any(), any(), any())).thenReturn(message);
        when(messages.replyToAdminPrompt(any(), anyInt(), any(), anyLong())).thenReturn(message);
        when(messages.information(any(), anyInt(), any())).thenReturn(message);
        events = mock(ApplicationEventPublisher.class);
        service = new DrawActionService(activeGames, actions, messages, mock(AccessRecordService.class),
                mock(AccessLeaseRepository.class), mock(PlayerSeatService.class), mock(EntityManager.class),
                Clock.systemUTC(), events);
    }

    @Test
    void drawsExactlyTheRequestedTopCardsAndPersistsTheResult() {
        DrawActionService.View result = service.start(new DrawActionService.Start("active", 0L, 1, 2, false));

        assertThat(player.getDeck()).extracting(GameCardInstance::getName).containsExactly("Third card");
        assertThat(player.getHand()).extracting(GameCardInstance::getName)
                .containsExactly("Top card", "Second card");
        assertThat(result.state()).isEqualTo(GameAction.State.COMPLETED.name());
        assertThat(result.drawnCards()).extracting(DrawActionService.Card::name)
                .containsExactly("Top card", "Second card");
    }

    @Test
    void insufficientLibraryDoesNotPartiallyDraw() {
        assertThatThrownBy(() -> service.start(new DrawActionService.Start("active", 0L, 1, 4, false)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("no cards were drawn");

        assertThat(player.getDeck()).hasSize(3);
        assertThat(player.getHand()).isEmpty();
    }

    @Test
    void aiReceivesASpoilerMarkedOneWayDrawNotification() {
        player.setHumanPlayer(false);

        service.start(new DrawActionService.Start("active", 0L, 1, 1, false));

        verify(messages).information(eq(game), eq(1), org.mockito.ArgumentMatchers.contains("||Top card||"));
        verify(events).publishEvent(new DrawActionService.AiDeliveryRequested("active", 55L));
    }

    @Test
    void acceptedAdminOfferDrawsOnlyAfterThePlayerChooses() {
        DrawActionService.View offer = service.start(new DrawActionService.Start("active", 0L, 1, 1, true));
        when(actions.findByIdAndGameSessionIdAndPlayerSeatAndTypeAndStateIn(
                anyLong(), anyLong(), anyInt(), any(), any())).thenReturn(Optional.of(
                        actionFor(offer)));

        DrawActionService.View result = service.chooseForHuman(
                new DrawActionService.Choice("active", 1, offer.version(), true), offer.id());

        assertThat(offer.state()).isEqualTo(GameAction.State.LEASED.name());
        assertThat(result.state()).isEqualTo(GameAction.State.COMPLETED.name());
        assertThat(player.getDeck()).extracting(GameCardInstance::getName)
                .containsExactly("Second card", "Third card");
        assertThat(player.getHand()).extracting(GameCardInstance::getName).containsExactly("Top card");
    }

    @Test
    void staleOfferIsRejectedAndDecliningMovesNoCards() {
        DrawActionService.View offer = service.start(new DrawActionService.Start("active", 0L, 1, 1, true));
        GameAction action = actionFor(offer);
        when(actions.findByIdAndGameSessionIdAndPlayerSeatAndTypeAndStateIn(
                anyLong(), anyLong(), anyInt(), any(), any())).thenReturn(Optional.of(action));

        assertThatThrownBy(() -> service.chooseForHuman(
                new DrawActionService.Choice("active", 1, offer.version() + 1, true), offer.id()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("no longer available");
        DrawActionService.View declined = service.chooseForHuman(
                new DrawActionService.Choice("active", 1, offer.version(), false), offer.id());

        assertThat(declined.state()).isEqualTo(GameAction.State.DISMISSED.name());
        assertThat(player.getDeck()).hasSize(3);
        assertThat(player.getHand()).isEmpty();
    }

    private static GameAction actionFor(DrawActionService.View offer) {
        GameAction action = new GameAction();
        action.setId(offer.id());
        action.setGameSessionId(7L);
        action.setPlayerSeat(offer.seat());
        action.setAmount(offer.amount());
        action.setVersion(offer.version());
        action.setDrawMayBeDeclined(offer.mayDraw());
        action.setState(GameAction.State.valueOf(offer.state()));
        action.setGameMessageId(offer.gameMessageId());
        action.setPreviewIds("101");
        return action;
    }

    private static GameCardInstance card(long id, String name) {
        GameCardInstance card = mock(GameCardInstance.class);
        when(card.getId()).thenReturn(id);
        when(card.getName()).thenReturn(name);
        return card;
    }
}
