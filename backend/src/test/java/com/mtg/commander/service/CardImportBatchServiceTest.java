package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.CardType;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.CardTypeRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class CardImportBatchServiceTest {
    private final CardRepository cards = mock(CardRepository.class);
    private final CardTypeRepository types = mock(CardTypeRepository.class);
    private final CardImportBatchService service = new CardImportBatchService(cards, types);

    @Test
    void deduplicatesPrintingsAndPersistsAllDiscoveredTypes() {
        CardType existingType = new CardType("Creature", "CARD_TYPE");
        Card old = card("old", "oracle", new CardType("NewSubtype", "SUBTYPE"));
        Card first = card("new", "oracle", new CardType("CREATURE", "CARD_TYPE"));
        Card duplicate = card("new", "oracle", new CardType("NewSubtype", "SUBTYPE"));
        Card otherPrinting = card("other", "oracle", new CardType("Creature", "CARD_TYPE"));

        when(cards.findExistingScryfallIds(anyCollection())).thenReturn(List.of("old"));
        when(types.findByNormalizedNameIn(anyCollection())).thenReturn(List.of(existingType));
        when(types.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        List<Card> saved = new ArrayList<>();
        when(cards.saveAll(anyList())).thenAnswer(invocation -> {
            saved.addAll(invocation.getArgument(0));
            return invocation.getArgument(0);
        });

        assertThat(service.persistBatch(List.of(old, first, duplicate, otherPrinting))).isEqualTo(2);
        assertThat(saved).containsExactly(first, otherPrinting);
        assertThat(first.getType()).containsExactly(existingType);
        verify(types).saveAll(argThat(values -> {
            List<CardType> result = new ArrayList<>();
            values.forEach(result::add);
            return result.size() == 1 && result.get(0).getName().equals("NewSubtype");
        }));
    }

    @Test
    void rejectsCardsWithoutIdentityBeforeWritingAnything() {
        assertThatThrownBy(() -> service.persistBatch(List.of(new Card("Missing ID"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Scryfall ID");
        verifyNoInteractions(cards, types);
    }

    @Test
    void persistsOnlyPathsThatWereStillEmpty() {
        when(cards.setImagePathIfEmpty(1L, "one.jpg")).thenReturn(1);
        when(cards.setImagePathIfEmpty(2L, "two.jpg")).thenReturn(0);

        assertThat(service.persistImagePaths(Map.of(1L, "one.jpg", 2L, "two.jpg"))).isEqualTo(1);
        verify(cards).setImagePathIfEmpty(1L, "one.jpg");
        verify(cards).setImagePathIfEmpty(2L, "two.jpg");
    }

    private static Card card(String id, String oracleId, CardType type) {
        Card card = new Card(id);
        card.setScryfallId(id);
        card.setOracleId(oracleId);
        card.setType(Set.of(type));
        return card;
    }
}
