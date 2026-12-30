package com.mtg.commander.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.OrchestratorDtos.ChoiceOption;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.dto.OrchestratorDtos.ActionProposalResponse;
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

class ChoiceDecisionsTest {
    private final ActionProposalService proposals = mock(ActionProposalService.class);
    private final AccessRecordService access = mock(AccessRecordService.class);
    private final AiActionCallService service = new AiActionCallService(new ObjectMapper(), proposals, access,
            mock(AiLeaseService.class), mock(AiMulliganService.class), mock(ScryActionService.class),
            mock(DiscardDecisionService.class), mock(ActiveGameService.class), mock(CommanderReturnService.class),
            mock(LifeActionService.class), mock(CounterActionService.class));

    private static ChoiceOption option(String kind, int amount) {
        return new ChoiceOption(kind, amount, null, null, null, null, null, null, null);
    }

    private final List<ChoiceOption> options = ChoiceDecisions.validate(List.of(
            option("DRAW", 3),
            new ChoiceOption("TREASURE", 2, null, null, null, null, null, null, null),
            new ChoiceOption("COUNTERS", 2, null, null, null, null, null, null, "+1/+1"),
            new ChoiceOption("SEARCH", 1, null, null, null, List.of("Legendary"), null, null, null)));

    @Test
    void validatesOptionCountAndNormalizesTreasure() {
        assertThatThrownBy(() -> ChoiceDecisions.validate(List.of(option("DRAW", 1))))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> ChoiceDecisions.validate(List.of(option("DRAW", 1), option("SCRY", 0))))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> ChoiceDecisions.validate(List.of(option("DRAW", 1), option("EXPLODE", 1))))
                .isInstanceOf(ResponseStatusException.class);
        ChoiceOption treasure = options.get(1);
        assertThat(treasure.name()).isEqualTo("Treasure");
        assertThat(treasure.types()).containsExactly("Artifact", "Treasure");
        assertThat(ChoiceDecisions.fromJson(ChoiceDecisions.toJson(options))).isEqualTo(options);
    }

    @Test
    void executesOnlyTheChosenOptionsMatchingRequest() {
        when(access.createRequest(any())).thenReturn(requestWithId(5L));
        AiActionCallService.ProcessedResponse result = service.process(2, """
                {"message":"Draw","actions":[
                  {"type":"CHOOSE_OPTION","data":{"optionNumber":1,"reasoning":"cards"}},
                  {"type":"DRAW_REQUEST","data":{"targetSeat":2,"amount":3,"sourceCardName":"Admin","reason":"r"}}]}
                """, options);
        assertThat(result.text()).contains("Chose option 1", "Draw request 5");
    }

    @Test
    void rejectsResponsesThatDeviateFromTheChosenOption() {
        String wrongAmount = """
                {"message":"x","actions":[
                  {"type":"CHOOSE_OPTION","data":{"optionNumber":1,"reasoning":"r"}},
                  {"type":"DRAW_REQUEST","data":{"targetSeat":2,"amount":9,"sourceCardName":"A","reason":"r"}}]}
                """;
        String wrongAction = """
                {"message":"x","actions":[
                  {"type":"CHOOSE_OPTION","data":{"optionNumber":1,"reasoning":"r"}},
                  {"type":"SCRY_REQUEST","data":{"targetSeat":2,"amount":3,"sourceCardName":"A","reason":"r"}}]}
                """;
        String wrongSearchTypes = """
                {"message":"x","actions":[
                  {"type":"CHOOSE_OPTION","data":{"optionNumber":4,"reasoning":"r"}},
                  {"type":"SEARCH_REQUEST","data":{"targetSeat":2,"amount":1,"sourceCardName":"A","reason":"r",
                    "search":{"types":["Creature"]}}}]}
                """;
        String noChoice = """
                {"message":"x","actions":[
                  {"type":"DRAW_REQUEST","data":{"targetSeat":2,"amount":3,"sourceCardName":"A","reason":"r"}}]}
                """;
        String multipleCounterTargets = """
                {"message":"x","actions":[
                  {"type":"CHOOSE_OPTION","data":{"optionNumber":3,"reasoning":"r"}},
                  {"type":"ADD_COUNTERS","data":{"cardIds":[1,2],"counterType":"+1/+1","amount":2,"reasoning":"r"}}]}
                """;
        for (String response : List.of(wrongAmount, wrongAction, wrongSearchTypes, noChoice,
                multipleCounterTargets, "plain text")) {
            assertThatThrownBy(() -> service.process(2, response, options))
                    .isInstanceOf(ResponseStatusException.class);
        }
        verify(access, never()).createRequest(any());
    }

    @Test
    void treasureTokensMustMatchTheCanonicalDefinition() {
        when(proposals.proposeTokens(eq(2), any())).thenReturn(new ActionProposalResponse(8L, "P", "", null));
        String treasure = """
                {"message":"x","actions":[
                  {"type":"CHOOSE_OPTION","data":{"optionNumber":2,"reasoning":"r"}},
                  {"type":"CREATE_TOKENS","data":{"token":{"playerSeatId":2,"copySourceInstanceId":null,
                    "legendary":false,"name":"Treasure","power":"0","toughness":"0","colours":[],
                    "keywords":["%s"],"types":["Artifact","Treasure"],"temporary":false,"quantity":%d},
                    "reasoning":"r"}}]}
                """;
        assertThat(service.process(2, treasure.formatted(ChoiceDecisions.TREASURE_TEXT, 2), options).text())
                .contains("Token proposal 8");
        assertThatThrownBy(() -> service.process(2, treasure.formatted(ChoiceDecisions.TREASURE_TEXT, 5), options))
                .isInstanceOf(ResponseStatusException.class);
        verify(proposals).proposeTokens(eq(2), any());
    }

    @Test
    void chooseOptionIsRejectedOutsideChoiceDecisions() {
        assertThatThrownBy(() -> service.process(2, """
                {"message":"x","actions":[{"type":"CHOOSE_OPTION","data":{"optionNumber":1,"reasoning":"r"}}]}
                """)).isInstanceOf(ResponseStatusException.class);
        verify(proposals, never()).proposeCounters(anyInt(), anyLong(), any(), anyInt(), any());
    }

    private static AccessRequest requestWithId(long id) {
        AccessRequest request = new AccessRequest();
        request.setId(id);
        return request;
    }
}
