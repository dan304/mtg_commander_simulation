package com.mtg.commander.repository;

import com.mtg.commander.model.GameCardInstance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameCardInstanceRepository extends JpaRepository<GameCardInstance, Long> {
}
