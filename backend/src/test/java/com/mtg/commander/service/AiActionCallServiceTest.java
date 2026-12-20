package com.mtg.commander.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.OrchestratorDtos.ActionProposalResponse;
import com.mtg.commander.model.AccessRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiActionCallServiceTest {
    private final ActionProposalService proposals = mock(ActionProposalService.class);
    private final AccessRecordService access = mock(AccessRecordService.class);
    private final AiLeaseService leases = mock(AiLeaseService.class);
    private final AiMulliganService mulligans = mock(AiMulliganService.class);
    private final AiActionCallService service = new AiActionCallService(new ObjectMapper(), proposals, access,
            leases, mulligans);

    @Test
    void stagesBatchedActionsForTheRespondingSeat() {
        when(proposals.proposePhaseAdvance(eq(2), any()))
                .thenReturn(new ActionProposalResponse(7L, "PENDING", "", null));
        AiActionCallService.ProcessedResponse result = service.process(2, """
                {"message":"Plan","actions":[
                  {"type":"PHASE_ADVANCE","data":{"targetPhase":"MAIN_PHASE_1","reasoning":"advance"}},
                  {"type":"MULLIGAN_KEEP","data":{"bottomCardIds":[12,11]}}
                ]}
                """);
        assertThat(result.structured()).isTrue();
        assertThat(result.text()).contains("Phase proposal 7", "awaits administrator review");
        verify(proposals).proposePhaseAdvance(eq(2), any());
        verify(mulligans).bottom(2, List.of(12L, 11L));
    }

    @Test
    void rejectsMalformedUnknownOrSeatImpersonatingActions() {
        assertThatThrownBy(() -> service.process(2, "{broken")).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.process(2,
                "{\"message\":\"x\",\"actions\":[{\"type\":\"UNKNOWN\",\"data\":{}}]}"))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.process(2, """
                {"message":"x","actions":[{"type":"CREATE_TOKENS",
                    "data":{"token":{"playerSeatId":3},"reasoning":"x"}}]}
                """)).isInstanceOf(ResponseStatusException.class);
        verify(proposals, never()).proposeTokens(anyInt(), any());
    }

    @Test
    void doesNotAllowStateChangingLeaseUseInsideABatch() {
        assertThatThrownBy(() -> service.process(2, """
                {"message":"x","actions":[
                  {"type":"USE_DRAW_LEASE","data":{"leaseId":1,"amount":1}},
                  {"type":"MULLIGAN_KEEP","data":{"bottomCardIds":[]}}
                ]}
                """)).isInstanceOf(ResponseStatusException.class);
        verify(leases, never()).resolveDraw(anyLong(), anyInt(), anyInt());
    }

    @Test
    void acceptsCommaSeparatedSearchTypesAndRejectsNonBooleanOptions() {
        AccessRequest request = new AccessRequest();
        request.setId(9L);
        when(access.createSearchRequest(any(), any())).thenReturn(request);
        String call = """
                {"message":"Search","actions":[{"type":"SEARCH_REQUEST","data":{
                  "targetSeat":2,"amount":1,"sourceCardName":"Source","reason":"Find a card",
                  "search":{"mode":"FILTERED","textFilter":"","types":"Creature, Artifact",
                    "searchFirstHalf":true,"destination":"HAND","reveal":false,"shuffle":true,"tapped":false}
                }}]}
                """;
        assertThat(service.process(2, call).text()).contains("Search request 9");
        org.mockito.ArgumentCaptor<LibrarySearchService.Spec> spec =
                org.mockito.ArgumentCaptor.forClass(LibrarySearchService.Spec.class);
        verify(access).createSearchRequest(any(), spec.capture());
        assertThat(spec.getValue().types()).containsExactly("Creature", "Artifact");
        assertThatThrownBy(() -> service.process(2, call.replace("\"reveal\":false", "\"reveal\":\"false\"")))
                .isInstanceOf(ResponseStatusException.class);
    }
}
