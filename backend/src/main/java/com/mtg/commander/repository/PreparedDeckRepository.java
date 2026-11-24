package com.mtg.commander.repository;

import com.mtg.commander.model.PreparedDeck;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PreparedDeckRepository extends JpaRepository<PreparedDeck, Long> {
    List<PreparedDeck> findByName(String name);
}
