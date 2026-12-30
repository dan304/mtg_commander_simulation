package com.mtg.commander.repository;

import com.mtg.commander.model.GameCardInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameCardInstanceRepository extends JpaRepository<GameCardInstance, Long> {
    List<GameCardInstance> findAllByCatalogCardBackNameIsNotNull();
}
