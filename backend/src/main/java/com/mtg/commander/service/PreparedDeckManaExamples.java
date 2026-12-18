package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.repository.CardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PreparedDeckManaExamples {
    private final CardRepository cards;

    public PreparedDeckManaExamples(CardRepository cards) {
        this.cards = cards;
    }

    @Transactional(readOnly = true)
    public List<Card> find(String oracleTextPattern) {
        if (oracleTextPattern == null || oracleTextPattern.isBlank()) {
            throw new IllegalArgumentException("Oracle text pattern must not be blank");
        }
        return cards.findByOracleTextLike(oracleTextPattern);
    }
}
