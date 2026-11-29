package com.mtg.commander.service;

import com.mtg.commander.model.AiVisibilityGrant;
import com.mtg.commander.model.AiVisibilityGrantStatus;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AiVisibilityGrantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiVisibilityServiceTest {
    private GameSession game;
    private PlayerGameState viewer;
    private PlayerGameState target;
    private AiVisibilityGrantRepository grants;
    private AiMemoryService memory;
    private AiVisibilityService service;

    @BeforeEach
    void setUp() {
        game = new GameSession();
        game.setId(8L);
        viewer = player(1);
        target = player(2);
        game.getPlayers().addAll(List.of(viewer, target));
        ActiveGameService active = mock(ActiveGameService.class);
        when(active.getActiveGame()).thenReturn(game);
        grants = mock(AiVisibilityGrantRepository.class);
        memory = mock(AiMemoryService.class);
        service = new AiVisibilityService(active, grants,
                Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC), memory);
    }

    @Test
    void onlyShowsGrantedTopCardsWhileTheSourcePermanentRemainsInPlay() {
        GameCardInstance source = card(90, "Future Sight");
        viewer.getBattlefield().add(source);
        target.getDeck().add(card(1, "Top card"));
        target.getDeck().add(card(2, "Second card"));
        AiVisibilityGrant grant = grant(source);
        when(grants.findByGameSessionIdAndViewerSeatAndStatusOrderByCreatedAtAsc(
                8L, 1, AiVisibilityGrantStatus.ACTIVE)).thenReturn(List.of(grant));

        List<AiVisibilityService.VisibleLibrary> result = service.getVisibleLibraries(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).cards()).extracting(card -> card.name()).containsExactly("Top card");
        org.mockito.ArgumentCaptor<List<com.mtg.commander.dto.AiGameDtos.PrivateCard>> captured =
                org.mockito.ArgumentCaptor.forClass(List.class);
        verify(memory).recordObservation(org.mockito.ArgumentMatchers.same(game), org.mockito.ArgumentMatchers.eq(1),
                org.mockito.ArgumentMatchers.eq(2), org.mockito.ArgumentMatchers.eq("Future Sight"),
                org.mockito.ArgumentMatchers.eq("LIBRARY"), captured.capture());
        assertThat(captured.getValue()).extracting(card -> card.name()).containsExactly("Top card");
        verify(grants).findByGameSessionIdAndViewerSeatAndStatusOrderByCreatedAtAsc(
                8L, 1, AiVisibilityGrantStatus.ACTIVE);
    }

    @Test
    void sourceLeavingBattlefieldImmediatelyRemovesVisibility() {
        AiVisibilityGrant grant = grant(card(90, "Future Sight"));
        viewer.getBattlefield().clear();
        when(grants.findByGameSessionIdAndViewerSeatAndStatusOrderByCreatedAtAsc(
                8L, 1, AiVisibilityGrantStatus.ACTIVE)).thenReturn(List.of(grant));

        assertThat(service.getVisibleLibraries(1)).isEmpty();
        assertThat(grant.getStatus()).isEqualTo(AiVisibilityGrantStatus.SOURCE_LEFT_PLAY);
    }

    @Test
    void refusesGrantForPermanentNotOnViewerBattlefield() {
        assertThatThrownBy(() -> service.create(new AiVisibilityService.GrantDefinition(1, 2, 90, 1)))
                .isInstanceOf(ResponseStatusException.class);
    }

    private AiVisibilityGrant grant(GameCardInstance source) {
        viewer.getBattlefield().add(source);
        AiVisibilityGrant grant = new AiVisibilityGrant();
        grant.setId(5L);
        grant.setGameSessionId(8L);
        grant.setViewerSeat(1);
        grant.setTargetSeat(2);
        grant.setSourcePermanentInstanceId(source.getId());
        grant.setMaxTopCards(1);
        grant.setStatus(AiVisibilityGrantStatus.ACTIVE);
        return grant;
    }

    private static PlayerGameState player(int seat) {
        PlayerGameState player = new PlayerGameState();
        player.setPlayerId(seat);
        return player;
    }

    private static GameCardInstance card(long id, String name) {
        GameCardInstance card = new GameCardInstance();
        ReflectionTestUtils.setField(card, "id", id);
        card.setName(name);
        return card;
    }
}
