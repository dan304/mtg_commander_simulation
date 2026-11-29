package com.mtg.commander.service;

import com.mtg.commander.model.PlayerSeat;
import com.mtg.commander.repository.PlayerSeatRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlayerSeatServiceTest {
    private final List<PlayerSeat> store = new ArrayList<>();
    private final PlayerSeatService service = new PlayerSeatService(repository());

    private PlayerSeatRepository repository() {
        PlayerSeatRepository repo = mock(PlayerSeatRepository.class);
        when(repo.findAll()).thenAnswer(call -> new ArrayList<>(store));
        when(repo.save(any(PlayerSeat.class))).thenAnswer(call -> {
            PlayerSeat seat = call.getArgument(0);
            if (!store.contains(seat)) {
                store.add(seat);
            }
            return seat;
        });
        return repo;
    }

    @Test
    void createsFourHumanSeatsWithDistinctKeys() {
        assertThat(service.listSeats()).hasSize(4).allMatch(seat -> seat.human());
        assertThat(store).extracting(PlayerSeat::getApiKey).doesNotHaveDuplicates().allMatch(key -> key.length() >= 40);
    }

    @Test
    void keyIsStableUntilRegeneratedAndOnlyThatSeatChanges() {
        String before = service.getApiKey(2);
        String other = service.getApiKey(3);
        assertThat(service.getApiKey(2)).isEqualTo(before);

        String renewed = service.regenerateApiKey(2);

        assertThat(renewed).isNotEqualTo(before);
        assertThat(service.getApiKey(2)).isEqualTo(renewed);
        assertThat(service.getApiKey(3)).isEqualTo(other);
    }

    @Test
    void humanFlagIsStoredPerSeat() {
        service.setHuman(4, false);

        assertThat(service.listSeats()).extracting(seat -> seat.human()).containsExactly(true, true, true, false);
    }

    @Test
    void unknownSeatIsRejected() {
        assertThatThrownBy(() -> service.getApiKey(5)).isInstanceOf(ResponseStatusException.class);
    }
}
