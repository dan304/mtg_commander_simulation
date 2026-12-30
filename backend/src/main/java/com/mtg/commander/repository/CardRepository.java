package com.mtg.commander.repository;

import com.mtg.commander.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findBySfyllId(String scryfallId);

    @Query("select card.sfyllId from Card card where card.sfyllId in :scryfallIds")
    List<String> findExistingScryfallIds(@Param("scryfallIds") Collection<String> scryfallIds);

    List<Card> findAllBySfyllIdIn(Collection<String> scryfallIds);

    @Query("select distinct card from DeckCard deckCard join deckCard.card card")
    List<Card> findDistinctPreparedDeckCards();

    @Query("select distinct card from DeckCard deckCard join deckCard.card card where deckCard.preparedDeck.id = :deckId")
    List<Card> findDistinctCardsByPreparedDeckId(@Param("deckId") Long deckId);

    @Modifying
    @Query("update Card card set card.imagePath = :path "
            + "where card.id = :id and (card.imagePath is null or trim(card.imagePath) = '')")
    int setImagePathIfEmpty(@Param("id") Long id, @Param("path") String path);

    @Modifying
    @Query("update Card card set card.backImagePath = :path "
            + "where card.id = :id and (card.backImagePath is null or trim(card.backImagePath) = '')")
    int setBackImagePathIfEmpty(@Param("id") Long id, @Param("path") String path);

    Optional<Card> findFirstByNameOrderByIdAsc(String name);
    Optional<Card> findFirstByNameStartingWithOrderByIdAsc(String prefix);

    @Query("select count(distinct card.id) from Card card join card.type type "
            + "where upper(type.name) in ('CREATURE', 'LEGENDARY')")
    long countCreaturesOrLegendary();

    @Query("select distinct card from DeckCard deckCard join deckCard.card card "
            + "where lower(card.text) like lower(:cardtext) and deckCard.preparedDeck.id in "
            + "(select entry.preparedDeck.id from DeckCard entry group by entry.preparedDeck.id "
            + "having sum(entry.amount) = 100) order by card.name")
    List<Card> findByOracleTextLike(@Param("cardtext") String cardtext);
}
