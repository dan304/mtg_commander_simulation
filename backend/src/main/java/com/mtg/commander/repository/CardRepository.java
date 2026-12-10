package com.mtg.commander.repository;

import com.mtg.commander.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;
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

    Optional<Card> findFirstByNameOrderByIdAsc(String name);
    Optional<Card> findFirstByNameStartingWithOrderByIdAsc(String prefix);

    @Query("select count(distinct card.id) from Card card join card.type type "
            + "where upper(type.name) in ('CREATURE', 'LEGENDARY')")
    long countCreaturesOrLegendary();
}
