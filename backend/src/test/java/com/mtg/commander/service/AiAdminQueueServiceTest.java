package com.mtg.commander.service;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiAdminQueueServiceTest {
    @Test
    void existingSubmissionsAreCompletedAndQueueExposesStatusAndErrors() {
        ActiveGameService games = mock(ActiveGameService.class);
        PlayerSeatService seats = mock(PlayerSeatService.class);
        AiAdminQueueItemRepository items = mock(AiAdminQueueItemRepository.class);
        AiAdminQueueReplyRepository replies = mock(AiAdminQueueReplyRepository.class);
        AiAdminQueueService service = new AiAdminQueueService(games, seats, items, replies,
                mock(DecisionQueueRepository.class), mock(AccessRequestRepository.class), Clock.systemUTC());
        GameSession game = new GameSession();
        game.setId(1L);
        game.setSlotKey("save");
        when(games.getActiveGame()).thenReturn(game);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(2, false)));
        when(items.save(any(AiAdminQueueItem.class))).thenAnswer(invocation -> {
            AiAdminQueueItem item = invocation.getArgument(0);
            assertThat(item.getStatus()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
            item.setId(1L);
            return item;
        });
        service.submit(2, new AiAdminQueueDtos.Submission("save", "MOVE",
                new AiAdminQueueDtos.Move(List.of(), "hello"), null));

        AiAdminQueueItem failed = new AiAdminQueueItem();
        failed.setId(2L);
        failed.setStatus(AiAdminQueueItem.STATUS_FAILED);
        failed.setErrorMessage("Timed out");
        when(items.findByGameSessionIdOrderByIdDesc(1L)).thenReturn(List.of(failed));
        AiAdminQueueDtos.Item result = service.list().items().get(0);
        assertThat(result.status()).isEqualTo(AiAdminQueueItem.STATUS_FAILED);
        assertThat(result.errorMessage()).isEqualTo("Timed out");
    }
}
