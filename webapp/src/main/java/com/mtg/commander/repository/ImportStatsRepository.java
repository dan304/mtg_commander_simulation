package com.mtg.commander.repository;

import com.mtg.commander.model.ImportStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ImportStatsRepository extends JpaRepository<ImportStats, Long> {
    Optional<ImportStats> findFirstByTypeDeckOrderByImportedAtDesc(boolean typeDeck);
}