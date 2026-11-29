package com.mtg.commander.repository;

import com.mtg.commander.model.CardType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CardTypeRepository extends JpaRepository<CardType, Long> {
    Optional<CardType> findByNormalizedName(String normalizedName);

    List<CardType> findByNormalizedNameIn(Collection<String> normalizedNames);
}
