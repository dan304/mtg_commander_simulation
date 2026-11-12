package com.mtg.commander.repository;

import com.mtg.commander.model.ImportStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImportStatsRepository extends JpaRepository<ImportStats, Long> {
}