package com.mtg.commander.webapp;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.HumanScryService;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:human_scry;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@Transactional
class HumanScryIntegrationTest {
    @Autowired GameSessionRepository games;
    @Autowired PlayerSeatService seats;
    @Autowired HumanScryService scries;
    @Autowired GameStateService states;
    @Autowired ActiveGameService activeGames;
    @Autowired EntityManager entityManager;

    @Test
    void persistsArrangementValidatesCardsAndExecutesOnlyTheSelectedScry() {
        seats.setHuman(1, true);
        GameSession game = new GameSession();
        game.setSlotKey("scry-test");
        game.setActiveGame(true);
        Player player = new Player();
        player.setName("Human");
        PlayerGameState state = new PlayerGameState();
        state.setGameSession(game);
        state.setPlayer(player);
        state.setPlayerId(1);
        state.setDisplayName("Human");
        game.getPlayers().add(state);
        for (String name : List.of("First", "Second", "Third")) {
            GameCardInstance card = new GameCardInstance();
            card.setOwner(state);
            card.setName(name);
            state.getDeck().add(card);
        }
        games.saveAndFlush(game);
        List<Long> ids = state.getDeck().stream().map(GameCardInstance::getId).toList();

        HumanScryService.View started = scries.start(
                new HumanScryService.Start("scry-test", game.getVersion(), 1, 5, ids));
        assertThat(started.amount()).isEqualTo(5);
        assertThat(started.cards()).extracting(HumanScryService.CardView::name)
                .containsExactly("First", "Second", "Third");
        assertThatThrownBy(() -> scries.update("scry-test", 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(ids.get(0)), List.of(ids.get(1)),
                        List.of(999L)))).isInstanceOf(ResponseStatusException.class);

        scries.update("scry-test", 1, started.id(),
                new HumanScryService.Layout(started.version(), List.of(ids.get(2)),
                        List.of(ids.get(1)), List.of(ids.get(0))));
        GameSession other = new GameSession();
        other.setSlotKey("scry-other");
        games.saveAndFlush(other);
        activeGames.activate(other);
        assertThatThrownBy(() -> scries.pending("scry-test", 1))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("active game has changed");
        activeGames.activate(game);
        entityManager.flush();
        entityManager.clear();
        HumanScryService.View restored = scries.pending("scry-test", 1).get(0);
        assertThat(restored.stack()).containsExactly(ids.get(2));
        assertThat(restored.top()).containsExactly(ids.get(1));
        assertThat(restored.bottom()).containsExactly(ids.get(0));
        assertThatThrownBy(() -> scries.complete("scry-test", 1, started.id(),
                new HumanScryService.Layout(restored.version(), restored.stack(), restored.top(), restored.bottom())))
                .isInstanceOf(ResponseStatusException.class);
        HumanScryService.Result result = scries.complete("scry-test", 1, started.id(),
                new HumanScryService.Layout(restored.version(), List.of(),
                        List.of(ids.get(2), ids.get(1)), List.of(ids.get(0))));
        assertThat(result.libraryIds()).containsExactly(ids.get(2), ids.get(1), ids.get(0));
        assertThat(result.gameVersion()).isGreaterThan(result.previousGameVersion());
        entityManager.flush();
        entityManager.clear();
        assertThat(scries.pending("scry-test", 1)).isEmpty();
        assertThat(games.findById(game.getId()).orElseThrow().getPlayers().get(0).getDeck())
                .extracting(GameCardInstance::getName).containsExactly("Third", "Second", "First");
    }

    @Test
    void savingIsAllowedButCannotChangeTheLibraryDuringScry() {
        seats.setHuman(1, true);
        GameSession game = new GameSession();
        game.setSlotKey("scry-save");
        game.setActiveGame(true);
        for (int seat = 1; seat <= 4; seat++) {
            Player player = new Player();
            player.setName("Player " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName(player.getName());
            game.getPlayers().add(state);
            if (seat == 1) {
                for (String name : List.of("First", "Second")) {
                    GameCardInstance card = new GameCardInstance();
                    card.setOwner(state);
                    card.setName(name);
                    state.getDeck().add(card);
                }
            }
        }
        games.saveAndFlush(game);
        GameStateDto loaded = states.load("scry-save");
        List<Long> ids = loaded.players().get(0).deck().stream()
                .map(GameStateDto.CardInstanceDto::gameInstanceId).toList();
        scries.start(new HumanScryService.Start("scry-save", loaded.version(), 1, 2, ids));

        GameStateDto saved = states.save("scry-save", loaded);
        assertThat(scries.pending("scry-save", 1)).hasSize(1);
        List<GameStateDto.PlayerStateDto> players = new ArrayList<>(saved.players());
        GameStateDto.PlayerStateDto first = players.get(0);
        List<GameStateDto.CardInstanceDto> reordered = new ArrayList<>(first.deck());
        Collections.reverse(reordered);
        players.set(0, new GameStateDto.PlayerStateDto(first.playerId(), first.name(), first.lifePoints(),
                first.poisonCounters(), first.humanPlayer(), first.commanderDamageByPlayerId(), first.commander(),
                reordered, first.hand(), first.graveyard(), first.battlefield(), first.exiled(), first.lands(),
                first.commandZone()));
        GameStateDto modified = new GameStateDto(saved.slotKey(), saved.turnNumber(), saved.currentPhase(),
                saved.currentPlayerId(), saved.version(), players, saved.rules());
        assertThatThrownBy(() -> states.save("scry-save", modified))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("pending scry");
    }
}
