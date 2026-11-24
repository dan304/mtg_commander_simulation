package com.mtg.commander.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FreshGameInitializerTest {
    @Test
    void movesEveryOriginalCardOnceWithWraparoundAndDrawsSeven() {
        List<Integer> deck = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5, 6, 7));
        List<Integer> hand = new ArrayList<>();
        int[] steps = {3, 8, 2, 7, 5, 1, 6, 4};
        AtomicInteger calls = new AtomicInteger();
        FreshGameInitializer.initializeAFreshGameStart(deck, hand, size -> {
            assertThat(size).isEqualTo(8);
            return steps[calls.getAndIncrement()];
        });
        assertThat(calls.get()).isEqualTo(8);
        assertThat(hand).containsExactly(3, 4, 1, 7, 6, 0, 2);
        assertThat(deck).containsExactly(5);
    }

    @Test
    void rejectsDecksTooSmallForAStartingHand() {
        assertThatThrownBy(() -> FreshGameInitializer.initializeAFreshGameStart(
                new ArrayList<>(List.of(1, 2)), new ArrayList<>(), size -> 1))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void movesEqualCardsAsSeparateCopies() {
        record CardCopy(String name) { }
        List<CardCopy> original = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            original.add(new CardCopy(i < 2 ? "Land" : "Card " + i));
        }
        List<CardCopy> deck = new ArrayList<>(original);
        List<CardCopy> hand = new ArrayList<>();
        int[] steps = {3, 8, 2, 7, 5, 1, 6, 4};
        AtomicInteger calls = new AtomicInteger();
        FreshGameInitializer.initializeAFreshGameStart(deck, hand, size -> steps[calls.getAndIncrement()]);
        int[] expected = {3, 4, 1, 7, 6, 0, 2};
        for (int i = 0; i < expected.length; i++) {
            assertThat(hand.get(i)).isSameAs(original.get(expected[i]));
        }
        assertThat(deck.get(0)).isSameAs(original.get(5));
    }
}
