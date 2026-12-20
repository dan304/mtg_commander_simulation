package com.mtg.commander.service;

import com.mtg.commander.dto.GameRulesDto;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.GameStateDto.CardInstanceDto;
import com.mtg.commander.dto.GameStateDto.CardTypeDto;
import com.mtg.commander.dto.GameStateDto.PlayerStateDto;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GameStatePlayableCardHintsTest {
    @Test
    void evaluatesCurrentHandWithoutUsingAnUnplayedLandDropAndAllowsPayingLife() {
        List<CardInstanceDto> hand = List.of(
                card("Generic spell", "{1}", "Sorcery", false, false),
                card("Plains", "", "Basic Land Plains", false, false),
                card("Phyrexian spell", "{W/P}", "Instant", false, false),
                card("Face-down spell", "{0}", "Instant", false, true));
        PlayerStateDto player = player(hand, List.of(), List.of(), 3);
        GameStateDto snapshot = state(player);

        assertThat(PlayableCardEstimateService.getPlayableHandIndexes(snapshot, 1, false, true))
                .containsExactly(1, 2);
        assertThat(PlayableCardEstimateService.getPlayableHandIndexes(snapshot, 1, false, false))
                .containsExactly(1);
        assertThat(PlayableCardEstimateService.getPlayableHandIndexes(snapshot, 1, true, true))
                .containsExactly(0, 1, 2);
    }

    private GameStateDto state(PlayerStateDto player) {
        return new GameStateDto("preview", 1, "MAIN", player.playerId(), 0, List.of(player),
                GameRulesDto.commanderDefaults());
    }

    private PlayerStateDto player(List<CardInstanceDto> hand, List<CardInstanceDto> lands,
                                  List<CardInstanceDto> battlefield, int life) {
        return new PlayerStateDto(1, "Human", life, 0, true, Map.of(), null, List.of(), hand,
                List.of(), battlefield, List.of(), lands, List.of());
    }

    private CardInstanceDto card(String name, String cost, String type, boolean tapped, boolean faceDown) {
        return new CardInstanceDto(null, null, null, null, name, "", cost, cost, type,
                List.of(new CardTypeDto(type, null)), List.of(), null, null, tapped, false,
                false, false, false, false, 0, 0, 0, 0,
                false, false, false, false, false, faceDown, false, List.of(), List.of(), null);
    }
}
