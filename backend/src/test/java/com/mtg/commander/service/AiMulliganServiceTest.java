package com.mtg.commander.service;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiMulliganServiceTest {
    private GameSession game;
    private PlayerGameState player;
    private AiMulliganService service;

    @BeforeEach
    void setUp() {
        game = new GameSession();
        game.setId(1L);
        game.setActiveGame(true);
        player = new PlayerGameState();
        player.setPlayerId(2);
        for (long id = 1; id <= 14; id++) {
            GameCardInstance card = new GameCardInstance();
            ReflectionTestUtils.setField(card, "id", id);
            card.setName("Card " + id);
            (id <= 7 ? player.getHand() : player.getDeck()).add(card);
        }
        game.getPlayers().add(player);
        ActiveGameService active = mock(ActiveGameService.class);
        when(active.getActiveGame()).thenReturn(game);
        service = new AiMulliganService(active, mock(EntityManager.class));
    }

    @Test
    void approvalIsRequiredAndEachMulliganDrawsSevenWithoutLosingCards() {
        List<GameCardInstance> original = new ArrayList<>(player.getHand());
        AiMulliganService.Result pending = service.requestOrDraw(2);
        assertThat(pending.request().status()).isEqualTo("PENDING");
        assertThat(pending.cards()).isEmpty();
        assertThat(player.getHand()).containsExactlyElementsOf(original);
        assertThat(service.requestOrDraw(2).request().status()).isEqualTo("PENDING");

        service.decide(2, true);
        AiMulliganService.Result drawn = service.requestOrDraw(2);
        assertThat(drawn.cards()).hasSize(7);
        assertThat(drawn.request().mulliganCount()).isEqualTo(1);
        assertThat(drawn.request().cardsToBottom()).isZero();
        assertThat(player.getHand().size() + player.getDeck().size()).isEqualTo(14);

        service.requestOrDraw(2);
        service.decide(2, true);
        assertThat(service.requestOrDraw(2).request().cardsToBottom()).isEqualTo(1);
    }

    @Test
    void bottomSelectionMustBeExactUniqueAndInHandAndCannotBeReplayed() {
        player.setMulliganCount(3);
        Long first = player.getHand().get(0).getId();
        Long second = player.getHand().get(1).getId();
        assertThatThrownBy(() -> service.bottom(2, List.of(first, first))).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.bottom(2, List.of(first, 14L))).isInstanceOf(ResponseStatusException.class);
        assertThat(player.getHand()).hasSize(7);
        AiMulliganService.Result result = service.bottom(2, List.of(second, first));
        assertThat(result.cards()).hasSize(5);
        assertThat(player.getDeck().subList(7, 9)).extracting(GameCardInstance::getId).containsExactly(second, first);
        assertThatThrownBy(() -> service.bottom(2, List.of(second, first))).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.requestOrDraw(2)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void denialDoesNotRevealOrChangeCardsAndPreviousHandCanStillBeKept() {
        player.setMulliganCount(2);
        service.requestOrDraw(2);
        service.decide(2, false);
        assertThat(service.status(2).status()).isEqualTo("DENIED");
        assertThat(service.bottom(2, List.of(player.getHand().get(0).getId())).cards()).hasSize(6);
    }

    @Test
    void turnTwoClosesRequestsDecisionsAndBottoming() {
        player.setMulliganCount(2);
        player.setMulliganStatus("PENDING");
        game.setTurnNumber(2);
        assertThat(service.status(2).status()).isEqualTo("CLOSED");
        assertThatThrownBy(() -> service.requestOrDraw(2)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.decide(2, true)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.bottom(2, List.of(1L))).isInstanceOf(ResponseStatusException.class);
        assertThat(player.getHand()).hasSize(7);
    }

    @Test
    void aClosedGameDoesNotReopenIfTheTurnNumberIsMovedBack() {
        game.setMulliganClosed(true);
        assertThat(service.status(2).status()).isEqualTo("CLOSED");
        assertThatThrownBy(() -> service.requestOrDraw(2)).isInstanceOf(ResponseStatusException.class);
    }
}
