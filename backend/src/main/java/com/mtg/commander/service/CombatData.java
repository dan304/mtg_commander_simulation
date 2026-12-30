package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Stored JSON payload of a combat action; {@code targets} maps attacker ids to the attacked seat. */
record CombatData(Integer attackerSeat, List<CombatService.CardInfo> attackers, Map<Long, Integer> targets,
                  List<CombatService.Assignment> assignments) {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    CombatData {
        attackers = attackers == null ? List.of() : attackers;
        targets = targets == null ? Map.of() : targets;
        assignments = assignments == null ? List.of() : assignments;
    }

    String write() {
        try {
            return MAPPER.writeValueAsString(this);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not store the combat declaration.", exception);
        }
    }

    static CombatData read(String json) {
        try {
            return MAPPER.readValue(json, CombatData.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("The stored combat declaration is invalid.", exception);
        }
    }

    /** Points a copied payload at the copied card instances; cards missing from the copy keep their old id. */
    static String remap(String json, Map<Long, Long> cardIds) {
        CombatData data = read(json);
        Map<Long, Integer> targets = new LinkedHashMap<>();
        data.targets().forEach((id, seat) -> targets.put(cardIds.getOrDefault(id, id), seat));
        return new CombatData(data.attackerSeat(),
                data.attackers().stream().map(card -> card.withId(cardIds.getOrDefault(card.id(), card.id()))).toList(),
                targets,
                data.assignments().stream().map(assignment -> new CombatService.Assignment(
                        cardIds.getOrDefault(assignment.attackerId(), assignment.attackerId()),
                        assignment.blockerIds().stream().map(id -> cardIds.getOrDefault(id, id)).toList())).toList())
                .write();
    }
}
