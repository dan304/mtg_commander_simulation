package com.mtg.commander.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

@Service
public class FreshGameInitializer {
    public <T> void initializeAFreshGameStart(List<T> deck, List<T> hand) {
        initializeAFreshGameStart(deck, hand, size -> 1 + (int) (Math.random() * size));
    }

    static <T> void initializeAFreshGameStart(List<T> deck, List<T> hand, IntUnaryOperator randomSteps) {
        int size = deck.size() + hand.size();
        if (size < 7) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A starting deck needs at least seven cards.");
        }
        List<DeckEntry<T>> shuffled = new ArrayList<>(size);
        deck.forEach(card -> shuffled.add(new DeckEntry<>(card)));
        hand.forEach(card -> shuffled.add(new DeckEntry<>(card)));
        List<DeckEntry<T>> originalCards = new ArrayList<>(shuffled);
        for (DeckEntry<T> card : originalCards) {
            int currentPosition = shuffled.indexOf(card);
            int steps = randomSteps.applyAsInt(size);
            int targetPosition = (int) (((long) currentPosition + steps) % size);
            shuffled.add(targetPosition, shuffled.remove(currentPosition));
        }
        deck.clear();
        hand.clear();
        for (int i = 0; i < 7; i++) {
            hand.add(shuffled.get(i).card);
        }
        for (int i = 7; i < size; i++) {
            deck.add(shuffled.get(i).card);
        }
    }

    private static final class DeckEntry<T> {
        private final T card;

        private DeckEntry(T card) {
            this.card = card;
        }
    }
}
