package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto.CardInstanceDto;

import java.util.List;
import java.util.Map;
import java.util.Set;

final class GameStateCardCopy {
    private GameStateCardCopy() {}

    static List<CardInstanceDto> adopt(List<CardInstanceDto> cards, Set<Long> targetIds,
            Map<Long, CardInstanceDto> converted) {
        return cards == null ? null : cards.stream().map(card -> adopt(card, targetIds, converted)).toList();
    }

    static CardInstanceDto adopt(CardInstanceDto dto, Set<Long> targetIds, Map<Long, CardInstanceDto> converted) {
        if (dto == null) {
            return null;
        }
        Long id = dto.gameInstanceId();
        if (id != null && targetIds.contains(id)) {
            return dto;
        }
        if (id != null && converted.containsKey(id)) {
            return converted.get(id);
        }
        CardInstanceDto result = new CardInstanceDto(null, dto.id(), dto.sfyllId(), dto.scryfallId(), dto.name(),
                dto.text(), dto.manaAsString(), dto.manaCost(), dto.typeLine(), dto.type(), dto.colour(),
                dto.power(), dto.toughness(), dto.tapped(), dto.summoningSick(), dto.isToken(),
                dto.legendary(), dto.temporaryToken(), dto.isCommander(),
                dto.commanderManaTax(), dto.planeswalkerLoyalty(), dto.powerIncreaseFromText(),
                dto.toughnessIncreaseFromText(), dto.inExile(), dto.inGraveyard(), dto.canBePlayedFromExile(),
                dto.canBePlayedFromGraveyard(), dto.inExilePlayable(), dto.faceDown(), dto.foretold(), dto.counters(),
                adopt(dto.attached(), targetIds, converted), dto.imagePath());
        if (id != null) {
            converted.put(id, result);
        }
        return result;
    }
}
