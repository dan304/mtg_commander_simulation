package com.mtg.commander.service;

import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.PlayerGameState;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.GameActionRepository;

import java.util.List;
import java.util.Optional;
import java.time.Instant;
import java.time.Clock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiLeaseServiceTest {
    private AccessRecordService records;
    private AccessLeaseRepository leases;
    private EntityManager entityManager;
    private GameActionRepository pendingScries;
    private PlayerGameState target;
    private AiLeaseService service;

    @BeforeEach
    void setUp() {
        GameSession game = new GameSession();
        game.setId(7L);
        game.setActiveGame(true);
        target = new PlayerGameState();
        target.setPlayerId(2);
        for (long id = 1; id <= 5; id++) {
            target.getDeck().add(card(id, "Library " + id, id == 4 ? "Forest" : "Spell"));
        }
        target.getHand().add(card(10, "Hand card", "Instant"));
        target.getHand().add(card(11, "Other hand card", "Land"));
        game.getPlayers().add(target);
        ActiveGameService active = mock(ActiveGameService.class);
        when(active.getActiveGame()).thenReturn(game);
        when(active.activeGameForUpdate()).thenReturn(Optional.of(game));
        records = mock(AccessRecordService.class);
        leases = mock(AccessLeaseRepository.class);
        entityManager = mock(EntityManager.class);
        pendingScries = mock(GameActionRepository.class);
        GameMessageService messages = mock(GameMessageService.class);
        GameMessage message = new GameMessage();
        message.setId(1L);
        when(messages.send(any(), any(), any(), any(), any())).thenReturn(message);
        when(messages.replyToAdminPrompt(any(), anyInt(), any(), anyLong())).thenReturn(message);
        when(messages.information(any(), anyInt(), any())).thenReturn(message);
        when(pendingScries.saveAndFlush(any(GameAction.class))).thenAnswer(invocation -> {
            GameAction action = invocation.getArgument(0);
            action.setId(100L);
            when(pendingScries.findByGameSessionIdAndLeaseIdAndLeaseUse(anyLong(), anyLong(), anyInt()))
                    .thenReturn(Optional.of(action));
            return action;
        });
        ScryActionService libraryActions = new ScryActionService(active, pendingScries, messages, entityManager,
                Clock.systemUTC());
        DrawActionService drawActions = new DrawActionService(active, pendingScries, messages, records, leases,
                mock(PlayerSeatService.class), entityManager, Clock.systemUTC(),
                mock(org.springframework.context.ApplicationEventPublisher.class));
        service = new AiLeaseService(active, records, leases, entityManager, mock(AiMemoryService.class),
                Clock.systemUTC(), mock(LibrarySearchService.class), mock(PublicGameEventService.class),
                pendingScries, libraryActions, drawActions, mock(SearchActionService.class));
    }

    @Test
    void handViewReturnsHandAndSpendsTheLeaseOnce() {
        lease(1, 1, AccessScope.HAND_VIEW, 1, null);

        AiLeaseService.HiddenPayload payload = service.consumeRead(1, 1);

        assertThat(payload.cards()).extracting(card -> card.name()).containsExactly("Hand card", "Other hand card");
        verify(records).consume(1, 1);
    }

    @Test
    void libraryTopNIsLimitedToTheGrantedAmount() {
        lease(1, 1, AccessScope.LIBRARY_TOP_N, 2, null);

        assertThat(service.consumeRead(1, 1).cards()).extracting(card -> card.name())
                .containsExactly("Library 1", "Library 2");
    }

    @Test
    void librarySearchOnlyReturnsMatchingCandidates() {
        lease(1, 1, AccessScope.LIBRARY_SEARCH, 5, "forest");

        assertThat(service.consumeRead(1, 1).cards()).extracting(card -> card.name()).containsExactly("Library 4");
    }

    @Test
    void anotherSeatCannotUseTheLeaseAndNothingIsSpent() {
        lease(1, 1, AccessScope.HAND_VIEW, 1, null);

        assertThat(statusOf(() -> service.consumeRead(1, 3))).isEqualTo(403);
        assertThat(statusOf(() -> service.resolve(1, 3, null))).isEqualTo(403);
        verify(records, never()).consume(anyLong(), anyInt());
    }

    @Test
    void failedAtomicSpendBlocksReplayAndPayload() {
        lease(1, 1, AccessScope.HAND_VIEW, 1, null);
        when(records.consume(1, 1)).thenThrow(new ResponseStatusException(
                org.springframework.http.HttpStatus.FORBIDDEN, "The lease cannot be used."));

        assertThat(statusOf(() -> service.consumeRead(1, 1))).isEqualTo(403);
    }

    @Test
    void actionLeasesCannotBeReadAndReadLeasesCannotResolve() {
        lease(1, 1, AccessScope.DRAW, 1, null);
        lease(2, 1, AccessScope.HAND_VIEW, 1, null);

        assertThat(statusOf(() -> service.consumeRead(1, 1))).isEqualTo(400);
        assertThat(statusOf(() -> service.resolve(2, 1, null))).isEqualTo(400);
    }

    @Test
    void drawMovesTopCardsToHandAndBumpsTheGameVersion() {
        lease(1, 1, AccessScope.DRAW, 2, null);

        AiLeaseService.ResolutionResult result = service.resolve(1, 1,
                new AiLeaseService.Resolution(2, null, null, null, null));

        assertThat(result.cardsMoved()).isEqualTo(2);
        assertThat(result.drawnCardNames()).isEmpty();
        assertThat(target.getHand()).hasSize(4);
        assertThat(target.getDeck()).hasSize(3);
        verify(entityManager, atLeastOnce()).flush();
    }

    @Test
    void drawBeyondTheGrantChangesNothing() {
        lease(1, 1, AccessScope.DRAW, 1, null);

        assertThat(statusOf(() -> service.resolve(1, 1,
                new AiLeaseService.Resolution(2, null, null, null, null)))).isEqualTo(400);
        assertThat(target.getDeck()).hasSize(5);
        verify(records, never()).consume(anyLong(), anyInt());
    }

    @Test
    void drawCannotModifyALibraryWithPendingHumanScry() {
        lease(1, 1, AccessScope.DRAW, 1, null);
        when(pendingScries.hasPendingLibraryAction(7L, 2)).thenReturn(true);
        assertThat(statusOf(() -> service.resolveDraw(1, 1, 1))).isEqualTo(409);
        assertThat(target.getDeck()).hasSize(5);
        verify(records, never()).consume(anyLong(), anyInt());
    }

    @Test
    void drawActionCannotSpendAnotherScope() {
        lease(1, 1, AccessScope.SCRY, 1, null);
        assertThat(statusOf(() -> service.resolveDraw(1, 1, 1))).isEqualTo(403);
        verify(records, never()).consume(anyLong(), anyInt());
    }

    @Test
    void discardRejectsCardsOutsideTheApprovedZoneWithoutPartialEffect() {
        lease(1, 1, AccessScope.DISCARD, 2, null);

        assertThat(statusOf(() -> service.resolve(1, 1,
                new AiLeaseService.Resolution(null, List.of(10L, 1L), null, null, null)))).isEqualTo(400);
        assertThat(target.getHand()).hasSize(2);
        assertThat(target.getGraveyard()).isEmpty();
    }

    @Test
    void discardMovesApprovedHandCardToGraveyard() {
        lease(1, 1, AccessScope.DISCARD, 1, null);

        service.resolve(1, 1, new AiLeaseService.Resolution(null, List.of(11L), null, null, null));

        assertThat(target.getGraveyard()).extracting(GameCardInstance::getName).containsExactly("Other hand card");
        assertThat(target.getHand()).hasSize(1);
    }

    @Test
    void scryCannotExecuteWithoutAPersistedApprovedChoice() {
        lease(1, 1, AccessScope.SCRY, 3, null);

        assertThat(statusOf(() -> service.resolve(1, 1,
                new AiLeaseService.Resolution(null, null, List.of(3L, 2L), List.of(1L), null)))).isEqualTo(400);

        assertThat(target.getDeck()).extracting(GameCardInstance::getName)
                .containsExactly("Library 1", "Library 2", "Library 3", "Library 4", "Library 5");
    }

    @Test
    void directEndpointsCannotBypassApprovalForLibraryChoices() {
        for (AccessScope scope : List.of(AccessScope.SCRY, AccessScope.SURVEIL, AccessScope.SEARCH_AND_MOVE)) {
            lease(1, 1, scope, 3, null);
            assertThat(statusOf(() -> service.resolveDirect(1, 1,
                    new AiLeaseService.Resolution(null, null, List.of(1L, 2L, 3L), List.of(), null))))
                    .isEqualTo(501);
        }
        assertThat(target.getDeck()).hasSize(5);
        verify(records, never()).consume(anyLong(), anyInt());
    }

    @Test
    void scryMustCoverExactlyTheTopCards() {
        lease(1, 1, AccessScope.SCRY, 3, null);

        assertThat(statusOf(() -> service.resolve(1, 1,
                new AiLeaseService.Resolution(null, null, List.of(1L, 3L), List.of(), null)))).isEqualTo(400);
        assertThat(target.getDeck()).extracting(GameCardInstance::getName).startsWith("Library 1", "Library 2");
    }

    @Test
    void libraryPreviewRequiresLiveLeaseAndExactUnchangedTopBatch() {
        AccessLease lease = lease(1, 1, AccessScope.SURVEIL, 3, null);
        lease.setExpiresAt(Instant.now().plusSeconds(60));
        service.previewLibrary(1, 1);
        assertThat(lease.getLibraryPreview()).isEqualTo("1,2,3");
        assertThat(service.validateLibraryChoice(1, 1, List.of(3L, 2L), List.of(1L))).isZero();
        assertThat(statusOf(() -> service.validateLibraryChoice(1, 1, List.of(1L, 2L), List.of(10L))))
                .isEqualTo(400);
        assertThat(statusOf(() -> service.validateLibraryChoice(1, 1, List.of(1L), List.of(2L))))
                .isEqualTo(400);
        assertThat(statusOf(() -> service.validateLibraryChoice(1, 3, List.of(1L), List.of(2L, 3L))))
                .isEqualTo(403);
        java.util.Collections.swap(target.getDeck(), 0, 1);
        assertThat(statusOf(() -> service.validateLibraryChoice(1, 1, List.of(1L), List.of(2L, 3L))))
                .isEqualTo(409);
        lease.setExpiresAt(Instant.now().minusSeconds(1));
        assertThat(statusOf(() -> service.validateLibraryChoice(1, 1, List.of(1L), List.of(2L, 3L))))
                .isEqualTo(403);
        verify(records, never()).consume(anyLong(), anyInt());
    }

    @Test
    void surveilCannotBypassPersistedChoiceApproval() {
        lease(1, 1, AccessScope.SURVEIL, 2, null);

        assertThat(statusOf(() -> service.resolve(1, 1,
                new AiLeaseService.Resolution(null, null, List.of(2L), null, List.of(1L))))).isEqualTo(400);

        assertThat(target.getGraveyard()).isEmpty();
        assertThat(target.getDeck()).hasSize(5);
    }

    @Test
    void searchOnlyTakesCandidatesMatchingTheGrantFilter() {
        lease(1, 1, AccessScope.SEARCH_AND_MOVE, 1, "forest");

        assertThat(statusOf(() -> service.resolve(1, 1,
                new AiLeaseService.Resolution(null, List.of(2L), null, null, null)))).isEqualTo(400);
        service.resolve(1, 1, new AiLeaseService.Resolution(null, List.of(4L), null, null, null));

        assertThat(target.getHand()).extracting(GameCardInstance::getName).contains("Library 4");
        assertThat(target.getDeck()).hasSize(4);
    }

    @Test
    void grantWithoutTheSourceZoneIsRefused() {
        lease(1, 1, AccessScope.DISCARD, 1, null).setAllowedZones("LIBRARY");

        assertThat(statusOf(() -> service.resolve(1, 1,
                new AiLeaseService.Resolution(null, List.of(10L), null, null, null)))).isEqualTo(403);
    }

    private AccessLease lease(long id, int requesterSeat, AccessScope scope, int maxAmount, String filter) {
        AccessLease lease = new AccessLease();
        lease.setId(id);
        lease.setRequestId(99L);
        lease.setRequesterSeat(requesterSeat);
        lease.setTargetSeat(2);
        lease.setGameSessionId(7L);
        lease.setScope(scope);
        lease.setMaxAmount(maxAmount);
        lease.setAllowedZones(scope == AccessScope.DISCARD || scope == AccessScope.HAND_VIEW ? "HAND" : "LIBRARY");
        lease.setCardFilter(filter);
        when(leases.findById(id)).thenReturn(Optional.of(lease));
        when(leases.findByIdForUpdate(id)).thenReturn(Optional.of(lease));
        return lease;
    }

    private static GameCardInstance card(long id, String name, String typeLine) {
        GameCardInstance card = new GameCardInstance();
        ReflectionTestUtils.setField(card, "id", id);
        card.setName(name);
        card.setTypeLine(typeLine);
        return card;
    }

    private static int statusOf(Runnable action) {
        try {
            action.run();
        } catch (ResponseStatusException error) {
            return error.getStatusCode().value();
        }
        throw new AssertionError("Expected a ResponseStatusException");
    }
}
