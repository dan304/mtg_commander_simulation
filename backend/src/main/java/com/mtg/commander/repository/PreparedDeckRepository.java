package com.mtg.commander.repository;

import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.PreparedDeck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PreparedDeckRepository extends JpaRepository<PreparedDeck, Long> {
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update PlayerGameState s set s.preparedDeck = null where s.preparedDeck.id = :id")
    void detachFromPlayerStates(@Param("id") Long id);

    @Query("select s from PlayerGameState s join fetch s.gameSession where s.preparedDeck.id = :id order by s.seat")
    List<PlayerGameState> findUsages(@Param("id") Long id);

    List<PreparedDeck> findByName(String name);
    List<PreparedDeck> findAllByOrderByNameAscIdAsc();
}
