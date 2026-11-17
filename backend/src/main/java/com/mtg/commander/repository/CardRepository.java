package com.mtg.commander.repository;

import com.mtg.commander.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findBySfyllId(String scryfallId);

    List<Card> findBySfyllIdIn(Collection<String> scryfallIds);
}
