package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto.CardInstanceDto;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class GameStateCardCopy {
    private GameStateCardCopy() {}

    record InstanceState(boolean existing, boolean commander, int tax, PlayerGameState owner) {}

    static InstanceState capture(GameCardInstance card) {
        return new InstanceState(card.getId() != null, card.isCommander(), card.getCommanderManaTax(), card.getOwner());
    }

    static void restore(GameCardInstance card, InstanceState state) {
        if (state.existing()) {
            card.setCommanderManaTax(state.tax());
            card.setCommander(state.commander());
            if (state.commander()) {
                card.setOwner(state.owner());
            }
        }
    }

    static void preserveCommanders(GameSession source, GameSession target, Map<Long, Long> cardIds) {
        if (source == null || source.isDefaultTemplate() || source.getId().equals(target.getId())) {
            return;
        }
        Map<Long, GameCardInstance> targetCards = collectInstances(target.getPlayers());
        for (GameCardInstance original : collectInstances(source.getPlayers()).values()) {
            GameCardInstance copy = targetCards.get(cardIds.get(original.getId()));
            if (copy != null && original.isCommander()) {
                PlayerGameState owner = target.getPlayerById(original.getOwner().getPlayerId());
                if (owner == null) {
                    throw new IllegalStateException("A copied commander has no owner in the destination save.");
                }
                copy.setCommander(true);
                copy.setCommanderManaTax(original.getCommanderManaTax());
                copy.setOwner(owner);
            }
        }
    }

    static Map<Long, GameCardInstance> collectInstances(Collection<PlayerGameState> players) {
        Map<Long, GameCardInstance> instances = new HashMap<>();
        for (PlayerGameState player : players) {
            for (List<GameCardInstance> zone : List.of(player.getDeck(), player.getHand(), player.getGraveyard(),
                    player.getBattlefield(), player.getExiled(), player.getLands(), player.getCommandZone())) {
                for (GameCardInstance card : zone) {
                    if (card.getId() != null) {
                        instances.put(card.getId(), card);
                    }
                }
            }
            if (player.getCommander() != null && player.getCommander().getId() != null) {
                instances.put(player.getCommander().getId(), player.getCommander());
            }
        }
        return instances;
    }

    static Map<Long, Long> copiedIds(Map<Long, CardInstanceDto> converted,
            Map<CardInstanceDto, GameCardInstance> instances) {
        Map<Long, Long> ids = new HashMap<>();
        converted.forEach((Long originalId, CardInstanceDto dto) -> {
            GameCardInstance instance = instances.get(dto);
            if (instance != null) {
                if (instance.getId() == null) {
                    throw new IllegalStateException("A copied card has not been persisted.");
                }
                ids.put(originalId, instance.getId());
            }
        });
        return ids;
    }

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
                adopt(dto.attached(), targetIds, converted), dto.imagePath(), dto.frontFace(), dto.faces());
        if (id != null) {
            converted.put(id, result);
        }
        return result;
    }
}
