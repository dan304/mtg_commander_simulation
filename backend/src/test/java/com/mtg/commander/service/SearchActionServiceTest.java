package com.mtg.commander.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.CardTypeRepository;
import com.mtg.commander.repository.GameActionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SearchActionServiceTest {
    private GameSession game;
    private PlayerGameState player;
    private GameActionRepository actions;
    private GameMessageService messages;
    private EntityManager entityManager;
    private SearchActionService service;

    @BeforeEach
    void setUp() {
        game = new GameSession();
        game.setId(7L);
        game.setSlotKey("active");
        game.setActiveGame(true);
        player = new PlayerGameState();
        player.setPlayerId(1);
        player.setHumanPlayer(true);
        player.getDeck().add(card(101L, "Draw spell", "Instant", "Draw a card."));
        player.getDeck().add(card(102L, "Creature", "Creature", ""));
        player.getDeck().add(card(103L, "Land", "Basic Land — Forest", ""));
        game.setPlayers(List.of(player));

        ActiveGameService activeGames = mock(ActiveGameService.class);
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
        entityManager = mock(EntityManager.class);
        service = new SearchActionService(activeGames, actions, messages, entityManager, Clock.systemUTC(),
                new LibrarySearchService(new ObjectMapper(), mock(CardTypeRepository.class)),
                mock(AccessLeaseRepository.class), mock(AccessRecordService.class),
                mock(PublicGameEventService.class), mock(ApplicationEventPublisher.class),
                mock(PlayerSeatService.class));
    }

    @Test
    void enforcesFallbackLimitBeforePersistingSelection() {
        SearchActionService.View started = service.start(startRequest(2));
        GameAction action = actionFor(started);
        when(actions.findById(started.id())).thenReturn(Optional.of(action));

        assertThat(started.primary()).extracting(SearchActionService.CardView::id).containsExactly(101L);
        assertThat(started.fallback()).extracting(SearchActionService.CardView::id).containsExactly(102L, 103L);
        assertThat(started.fallbackLimit()).isEqualTo(1);
        assertThatThrownBy(() -> service.updateSelection("active", 1, started.id(),
                new SearchActionService.Selection(started.version(), List.of(102L, 103L))))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("fallback limit");
    }

    @Test
    void requiresSeparateSelectionApprovalBeforeMovingCards() {
        SearchActionService.View started = service.start(startRequest(2));
        GameAction action = actionFor(started);
        when(actions.findById(started.id())).thenReturn(Optional.of(action));
        SearchActionService.View updated = service.updateSelection("active", 1, started.id(),
                new SearchActionService.Selection(started.version(), List.of(101L, 102L)));

        SearchActionService.View submitted = service.complete("active", 1, started.id(), updated.version());
        assertThat(submitted.state()).isEqualTo("RESPONDED");
        assertThat(player.getHand()).isEmpty();
        assertThat(player.getDeck()).hasSize(3);
        SearchActionService.Completion result = service.review(started.id(), new SearchActionService.Review(
                "active", submitted.version(), "APPROVE", "", null, null, List.of(), List.of()));

        assertThat(result.seat()).isEqualTo(1);
        assertThat(player.getHand()).extracting(GameCardInstance::getName)
                .containsExactly("Draw spell", "Creature");
        assertThat(player.getDeck()).extracting(GameCardInstance::getName).containsExactly("Land");
        assertThat(result.handIds()).containsExactly(101L, 102L);
        assertThat(result.libraryIds()).containsExactly(103L);
        org.mockito.Mockito.verify(entityManager).lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
    }

    @Test
    void rejectsSelectionAfterTheLibrarySnapshotChanges() {
        SearchActionService.View started = service.start(startRequest(2));
        GameAction action = actionFor(started);
        when(actions.findById(started.id())).thenReturn(Optional.of(action));
        player.getDeck().remove(2);
        player.getDeck().add(card(104L, "New card", "Creature", ""));

        assertThatThrownBy(() -> service.updateSelection("active", 1, started.id(),
                new SearchActionService.Selection(started.version(), List.of(101L))))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("library changed");
    }

    private SearchActionService.Start startRequest(int amount) {
        LibrarySearchService.Spec options = new LibrarySearchService.Spec(
                "FILTERED", "draw", List.of(), true, "HAND", false, false, false);
        return new SearchActionService.Start("active", 0L, 1, amount, options, List.of(101L, 102L, 103L));
    }

    private static GameAction actionFor(SearchActionService.View view) {
        GameAction action = new GameAction();
        action.setId(view.id());
        action.setGameSessionId(7L);
        action.setPlayerSeat(view.seat());
        action.setType(GameAction.Type.SEARCH_IN_DECK);
        action.setAmount(view.amount());
        action.setVersion(view.version());
        action.setState(GameAction.State.LEASED);
        action.setPreviewIds("101,102,103");
        action.setSearchSpec(new ObjectMapper().valueToTree(view.options()).toString());
        action.setSearchPrimaryIds("101");
        action.setSearchFallbackIds("102,103");
        action.setSearchFallbackLimit(1);
        action.setGameMessageId(55L);
        return action;
    }

    private static GameCardInstance card(long id, String name, String typeLine, String text) {
        GameCardInstance card = new GameCardInstance();
        ReflectionTestUtils.setField(card, "id", id);
        card.setName(name);
        card.setTypeLine(typeLine);
        card.setText(text);
        return card;
    }
}
