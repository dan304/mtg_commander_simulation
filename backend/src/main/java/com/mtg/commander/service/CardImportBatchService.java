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
import java.util.List;
import java.util.Locale;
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
        Map<String, CardType> resolvedTypes = new HashMap<>();
        for (Card card : cards) {
            Set<CardType> persistedTypes = new HashSet<>();
            for (CardType parsedType : card.getType()) {
                String key = parsedType.getName().trim().toLowerCase(Locale.ROOT);
                CardType type = resolvedTypes.computeIfAbsent(key, ignored ->
                        cardTypeRepository.findByNormalizedName(key)
                                .orElseGet(() -> cardTypeRepository.save(
                                        new CardType(parsedType.getName(), parsedType.getCategory()))));
                persistedTypes.add(type);
            }
            card.setType(persistedTypes);
        }

        Set<String> importedIds = new HashSet<>();
        for (Card card : cards) {
            if (card.getScryfallId() != null && !card.getScryfallId().isBlank()) {
                importedIds.add(card.getScryfallId());
            }
        }

        Set<String> existingIds = new HashSet<>();
        if (!importedIds.isEmpty()) {
            cardRepository.findBySfyllIdIn(importedIds).forEach(card -> existingIds.add(card.getScryfallId()));
        }

        Map<String, Card> cardsToSave = new HashMap<>();
        List<Card> cardsWithoutScryfallId = new ArrayList<>();
        for (Card card : cards) {
            String scryfallId = card.getScryfallId();
            if (scryfallId == null || scryfallId.isBlank()) {
                cardsWithoutScryfallId.add(card);
            } else if (!existingIds.contains(scryfallId)) {
                cardsToSave.putIfAbsent(scryfallId, card);
            }
        }

        List<Card> newCards = new ArrayList<>(cardsToSave.values());
        newCards.addAll(cardsWithoutScryfallId);
        cardRepository.saveAll(newCards);
        return newCards.size();
    }
}
