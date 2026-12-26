package com.mtg.commander.service;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GameMessageServiceTest {
    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");
    private final ActiveGameService games = mock(ActiveGameService.class);
    private final PlayerSeatService seats = mock(PlayerSeatService.class);
    private final GameMessageRepository messages = mock(GameMessageRepository.class);
    private final GameMessageService service = new GameMessageService(
            games, seats, messages, Clock.fixed(NOW, ZoneOffset.UTC));
    private GameSession game;

    @BeforeEach
    void setUp() {
        game = new GameSession();
        game.setId(42L);
        game.setSlotKey("save1");
        PlayerGameState player = new PlayerGameState();
        player.setPlayerId(2);
        game.getPlayers().add(player);
        when(games.activeGameForUpdate()).thenReturn(Optional.of(game));
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, false)));
        when(messages.save(any(GameMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void replyPreservesParentAndMarksItAnswered() {
        GameMessage parent = new GameMessage();
        parent.setId(10L);
        parent.setSender(GameMessage.Participant.ADMIN);
        parent.setRecipient(GameMessage.Participant.PLAYER_2);
        parent.setStatus(GameMessage.Status.SENT);
        when(messages.findForUpdate(10L, 42L)).thenReturn(Optional.of(parent));

        GameMessage reply = service.send("save1", GameMessage.Participant.PLAYER_2,
                GameMessage.Participant.ADMIN, "Ready", 10L);

        assertThat(reply.getParentId()).isEqualTo(10L);
        assertThat(reply.getRecipientPlayerId()).isNull();
        assertThat(reply.getSentAt()).isEqualTo(NOW);
        assertThat(reply.getStatus()).isEqualTo(GameMessage.Status.SENT);
        assertThat(reply.isRateCounted()).isTrue();
        assertThat(parent.getStatus()).isEqualTo(GameMessage.Status.ANSWERED);
    }

    @Test
    void rejectsCrossGameOrWrongParticipantReplies() {
        assertThatThrownBy(() -> service.send("save1", GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_2, "reply", 12L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        GameMessage parent = new GameMessage();
        parent.setSender(GameMessage.Participant.ADMIN);
        parent.setRecipient(GameMessage.Participant.PLAYER_2);
        when(messages.findForUpdate(12L, 42L)).thenReturn(Optional.of(parent));
        assertThatThrownBy(() -> service.send("save1", GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_2, "reply", 12L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void enforcesBothAiRateLimitsButNotAdminMessages() {
        GameMessage last = new GameMessage();
        last.setSentAt(NOW.minusSeconds(14));
        when(messages.findFirstBySenderAndRateCountedTrueOrderBySentAtDescIdDesc(GameMessage.Participant.PLAYER_2))
                .thenReturn(Optional.of(last));
        assertThatThrownBy(() -> service.send("save1", GameMessage.Participant.PLAYER_2,
                GameMessage.Participant.ADMIN, "hello", null))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        last.setSentAt(NOW.minusSeconds(15));
        when(messages.countBySenderAndRateCountedTrueAndSentAtAfter(GameMessage.Participant.PLAYER_2, NOW.minusSeconds(120)))
                .thenReturn(6L);
        assertThatThrownBy(() -> service.send("save1", GameMessage.Participant.PLAYER_2,
                GameMessage.Participant.ADMIN, "hello", null))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        GameMessage admin = service.send("save1", GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_2, "prompt", null);
        assertThat(admin.getRecipientPlayerId()).isEqualTo(2);
        assertThat(admin.isRateCounted()).isFalse();
    }

    @Test
    void humanMessagesDoNotCountAgainstFutureAiRateLimits() {
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, true)));
        GameMessage human = service.send("save1", GameMessage.Participant.PLAYER_2,
                GameMessage.Participant.ADMIN, "Hello", null);
        assertThat(human.isRateCounted()).isFalse();
    }

    @Test
    void rejectsStaleGameBeforePersisting() {
        assertThatThrownBy(() -> service.send("other", GameMessage.Participant.ADMIN,
                GameMessage.Participant.PLAYER_2, "hello", null))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        verifyNoInteractions(messages);
    }

    @Test
    void playerOnlySeesOwnMessages() {
        GameMessage own = new GameMessage();
        own.setSender(GameMessage.Participant.ADMIN);
        own.setRecipient(GameMessage.Participant.PLAYER_2);
        GameMessage other = new GameMessage();
        other.setSender(GameMessage.Participant.PLAYER_3);
        other.setRecipient(GameMessage.Participant.ADMIN);
        when(games.getActiveGame()).thenReturn(game);
        when(messages.findByGameSessionIdOrderByIdAsc(42L)).thenReturn(List.of(own, other));
        assertThat(service.list(GameMessage.Participant.PLAYER_2).messages()).containsExactly(own);
        assertThat(service.list(GameMessage.Participant.ADMIN).messages()).containsExactly(own, other);
    }
}
