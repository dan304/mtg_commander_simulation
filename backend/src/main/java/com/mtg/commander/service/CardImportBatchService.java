package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.CardType;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.CardTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CardImportBatchService {
    private final CardRepository cardRepository;
    private final CardTypeRepository cardTypeRepository;

    public CardImportBatchService(
            CardRepository cardRepository,
            CardTypeRepository cardTypeRepository) {
        this.cardRepository = cardRepository;
        this.cardTypeRepository = cardTypeRepository;
    }

    @Transactional
    public int persistBatch(Collection<Card> cards) {
        if (cards.isEmpty()) {
            return 0;
        }

        Map<String, Card> cardsById = new LinkedHashMap<>();
        Map<String, CardType> parsedTypes = new HashMap<>();
        for (Card card : cards) {
            String id = card.getScryfallId();
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("Cannot import card without a Scryfall ID: " + card.getName());
            }
            cardsById.putIfAbsent(id, card);
            for (CardType type : card.getType()) {
                parsedTypes.putIfAbsent(type.getNormalizedName(), type);
            }
        }

        Set<String> existingIds = new HashSet<>(cardRepository.findExistingScryfallIds(cardsById.keySet()));
        Map<String, CardType> resolvedTypes = new HashMap<>();
        if (!parsedTypes.isEmpty()) {
            for (CardType type : cardTypeRepository.findByNormalizedNameIn(parsedTypes.keySet())) {
                resolvedTypes.put(type.getNormalizedName(), type);
            }
            List<CardType> newTypes = new ArrayList<>();
            for (Map.Entry<String, CardType> entry : parsedTypes.entrySet()) {
                if (!resolvedTypes.containsKey(entry.getKey())) {
                    newTypes.add(entry.getValue());
                }
            }
            for (CardType type : cardTypeRepository.saveAll(newTypes)) {
                resolvedTypes.put(type.getNormalizedName(), type);
            }
        }

        List<Card> newCards = new ArrayList<>();
        for (Card card : cardsById.values()) {
            if (existingIds.contains(card.getScryfallId())) {
                continue;
            }
            Set<CardType> persistedTypes = new HashSet<>();
            for (CardType parsedType : card.getType()) {
                persistedTypes.add(resolvedTypes.get(parsedType.getNormalizedName()));
            }
            card.setType(persistedTypes);
            newCards.add(card);
        }

        cardRepository.saveAll(newCards);
        return newCards.size();
    }

    @Transactional
    public int persistBackImagePaths(Map<Long, String> paths) {
        int updated = 0;
        for (Map.Entry<Long, String> entry : paths.entrySet()) {
            updated += cardRepository.setBackImagePathIfEmpty(entry.getKey(), entry.getValue());
        }
        return updated;
    }

    @Transactional
    public int persistImagePaths(Map<Long, String> paths) {
        int updated = 0;
        for (Map.Entry<Long, String> entry : paths.entrySet()) {
            updated += cardRepository.setImagePathIfEmpty(entry.getKey(), entry.getValue());
        }
        return updated;
    }
}
