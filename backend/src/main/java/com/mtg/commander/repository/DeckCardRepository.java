package com.mtg.commander.repository;

import com.mtg.commander.model.DeckCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DeckCardRepository extends JpaRepository<DeckCard, Long> {
    
    /**
     * Count decks that have exactly the specified number of cards
     * @param cardCount the exact number of cards to match
     * @return count of decks with exactly that many cards
     */
    @Query("SELECT COUNT(d) FROM (SELECT d.preparedDeck.id, SUM(dc.amount) as totalCards " +
           "FROM DeckCard dc GROUP BY d.preparedDeck.id HAVING SUM(dc.amount) = :cardCount) d")
    long countDecksWithExactCardCount(int cardCount);
    
    /**
     * Count decks that have less than the specified number of cards
     * @param cardCount the maximum number of cards (exclusive)
     * @return count of decks with fewer cards than specified
     */
    @Query("SELECT COUNT(d) FROM (SELECT d.preparedDeck.id, SUM(dc.amount) as totalCards " +
           "FROM DeckCard dc GROUP BY d.preparedDeck.id HAVING SUM(dc.amount) < :cardCount) d")
    long countDecksWithLessThanCardCount(int cardCount);
    
    /**
     * Find all deck cards for a specific prepared deck
     * @param preparedDeckId the ID of the prepared deck
     * @return list of deck cards
     */
    List<DeckCard> findByPreparedDeckIdOrderByCardNameAsc(Long preparedDeckId);
}