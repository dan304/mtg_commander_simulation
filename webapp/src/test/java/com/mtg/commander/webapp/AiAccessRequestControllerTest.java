package com.mtg.commander.webapp;

import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.service.PlayerSeatService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiAccessRequestControllerTest {
    @Test
    void requesterSeatComesFromApiKeyNotFromBody() {
        AccessRecordService records = mock(AccessRecordService.class);
        PlayerSeatService seats = mock(PlayerSeatService.class);
        when(seats.findSeatByApiKey("key-3")).thenReturn(Optional.of(3));
        AccessRequest saved = new AccessRequest();
        saved.setId(5L);
        saved.setStatus(AccessRequestStatus.PENDING);
        when(records.createRequest(any())).thenReturn(saved);

        AiAccessRequestController.RequestStatus result = new AiAccessRequestController(records, seats).create("key-3",
                new AiAccessRequestController.CreateRequest(AccessScope.HAND_VIEW, 2, "Card", "Why", 1, null));

        assertThat(result.status()).isEqualTo("PENDING");
        verify(records).createRequest(new AccessRecordService.NewRequest(
                3, 2, AccessScope.HAND_VIEW, "Card", "Why", 1, null));
    }

    @Test
    void invalidKeyIsRejectedBeforeAnyRecordAccess() {
        AccessRecordService records = mock(AccessRecordService.class);
        PlayerSeatService seats = mock(PlayerSeatService.class);
        when(seats.findSeatByApiKey("bad")).thenReturn(Optional.empty());
        AiAccessRequestController controller = new AiAccessRequestController(records, seats);

        assertThatThrownBy(() -> controller.get("bad", 5L)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> controller.cancel("bad", 5L)).isInstanceOf(ResponseStatusException.class);
        verify(records, never()).getRequestForRequester(5L, 0);
    }
}
