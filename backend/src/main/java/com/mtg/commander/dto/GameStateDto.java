package com.mtg.commander.dto;

import java.util.List;
import java.util.Map;

public record GameStateDto(
        String slotKey,
        int turnNumber,
        String currentPhase,
        Integer currentPlayerId,
        long version,
        List<PlayerStateDto> players,
        GameRulesDto rules,
        String interactionKey) {

    public GameStateDto(String slotKey, int turnNumber, String currentPhase, Integer currentPlayerId,
            long version, List<PlayerStateDto> players, GameRulesDto rules) {
        this(slotKey, turnNumber, currentPhase, currentPlayerId, version, players, rules, null);
    }

    public GameStateDto(String slotKey, int turnNumber, String currentPhase, Integer currentPlayerId,
            long version, List<PlayerStateDto> players) {
        this(slotKey, turnNumber, currentPhase, currentPlayerId, version, players,
                GameRulesDto.commanderDefaults(), null);
    }

    public record PlayerStateDto(
            int playerId,
            String name,
            int lifePoints,
            int poisonCounters,
            boolean humanPlayer,
            Map<Integer, Integer> commanderDamageByPlayerId,
            CardInstanceDto commander,
            List<CardInstanceDto> deck,
            List<CardInstanceDto> hand,
            List<CardInstanceDto> graveyard,
            List<CardInstanceDto> battlefield,
            List<CardInstanceDto> exiled,
            List<CardInstanceDto> lands,
            List<CardInstanceDto> commandZone) {
    }

    public record CardInstanceDto(
            Long gameInstanceId,
            Long id,
            String sfyllId,
            String scryfallId,
            String name,
            String text,
            String manaAsString,
            String manaCost,
            String typeLine,
            List<CardTypeDto> type,
            List<String> colour,
            String power,
            String toughness,
            boolean tapped,
            boolean summoningSick,
            boolean isToken,
            boolean legendary,
            boolean temporaryToken,
            boolean isCommander,
            int commanderManaTax,
            int planeswalkerLoyalty,
            int powerIncreaseFromText,
            int toughnessIncreaseFromText,
            boolean inExile,
            boolean inGraveyard,
            boolean canBePlayedFromExile,
            boolean canBePlayedFromGraveyard,
            boolean inExilePlayable,
            boolean faceDown,
            boolean foretold,
            List<CounterDto> counters,
            List<CardInstanceDto> attached,
            String imagePath) {
    }

    public record CardTypeDto(String name, String category) {
    }

    public record CounterDto(String type, int amount, String name) {
    }
}
