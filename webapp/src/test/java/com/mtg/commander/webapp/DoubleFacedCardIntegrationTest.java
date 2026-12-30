package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.OrchestratorDtos.DecisionView;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.CardFaceSyncService;
import com.mtg.commander.service.ContextAssemblyService;
import com.mtg.commander.service.GameStateService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:double_faced;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@Transactional
class DoubleFacedCardIntegrationTest {
    private static final String DION = "Dion, Bahamut's Dominant";
    private static final String BAHAMUT = "Bahamut, Warden of Light";

    @Autowired ContextAssemblyService composer;
    @Autowired CardFaceSyncService faceSync;
    @Autowired CardRepository cards;
    @Autowired GameSessionRepository games;
    @Autowired ActiveGameService activeGames;
    @Autowired GameStateService states;
    @Autowired ObjectMapper mapper;
    @Autowired EntityManager entityManager;

    @Test
    void savedFlipChangesTheActiveSideAndSurvivesReload() throws Exception {
        Card card = new Card("Serah Farron // Crystallized Serah");
        card.setManaAsString("{1}{G}{W}");
        card.setTypeLine("Legendary Creature — Human Citizen // Legendary Artifact");
        card.setText("Front text // Back text");
        card.setPower("2");
        card.setToughness("2");
        card.setBackName("Crystallized Serah");
        card.setBackManaCost("");
        card.setBackTypeLine("Legendary Artifact");
        card.setBackText("Back text");
        card.setImagePath("front.jpg");
        card.setBackImagePath("back.jpg");
        cards.save(card);

        GameSession game = newGame("double-faced");
        PlayerGameState owner = seat(game, 1);
        GameCardInstance instance = new GameCardInstance();
        instance.setCatalogCard(card);
        instance.setOwner(owner);
        instance.setName("Serah Farron");
        owner.getBattlefield().add(instance);
        game = games.saveAndFlush(game);
        activeGames.activate(game);
        entityManager.flush();

        GameStateDto loaded = states.loadForSave("double-faced");
        ObjectNode json = mapper.valueToTree(loaded);
        ObjectNode battlefieldCard = (ObjectNode) json.path("players").get(0).path("battlefield").get(0);
        assertThat(battlefieldCard.path("frontFace").asBoolean()).isTrue();
        assertThat(battlefieldCard.path("faces")).hasSize(2);
        battlefieldCard.put("frontFace", false);

        states.save("double-faced", mapper.treeToValue(json, GameStateDto.class));
        entityManager.flush();
        entityManager.clear();

        var shown = states.loadForSave("double-faced").players().get(0).battlefield().get(0);
        assertThat(shown.frontFace()).isFalse();
        assertThat(shown.name()).isEqualTo("Crystallized Serah");
        assertThat(shown.typeLine()).isEqualTo("Legendary Artifact");
        assertThat(shown.type()).extracting(type -> type.name()).doesNotContain("Creature");
        assertThat(shown.imagePath()).isEqualTo("back.jpg");
    }

    @Test
    void composerReceivesOnlyTheActiveSide() {
        GameSession game = newGame("composer-faces");
        PlayerGameState owner = seat(game, 1);
        GameCardInstance dion = addInstance(dion(), owner, owner.getBattlefield());
        // A card saved before back faces were imported still holds both sides.
        dion.setName(DION + " // " + BAHAMUT);
        dion.setText("Dragonfire Dive // Wings of Light");
        addInstance(splitCard(), owner, owner.getBattlefield());
        game = games.saveAndFlush(game);
        activeGames.activate(game);
        entityManager.flush();

        faceSync.syncDoubleFacedCards();
        for (String prompt : prompts(game)) {
            assertThat(prompt).contains(DION, "Dragonfire Dive")
                    .doesNotContain(BAHAMUT, "Wings of Light", "Saga Dragon");
            assertThat(prompt).contains("Fire // Ice", "Fire deals 2 damage. // Tap target permanent.");
        }

        dion.syncFace(false);
        entityManager.flush();
        for (String prompt : prompts(game)) {
            assertThat(prompt).contains(BAHAMUT, "Wings of Light", "Saga Dragon")
                    .doesNotContain(DION, "Dragonfire Dive", "Human Noble Knight");
        }
    }

    @Test
    void onlyCardsLeavingTheBattlefieldReturnToTheFront() throws Exception {
        GameSession game = newGame("leaving-faces");
        PlayerGameState owner = seat(game, 1);
        Card card = dion();
        GameCardInstance leaving = addInstance(card, owner, owner.getBattlefield());
        GameCardInstance changingController = addInstance(card, owner, owner.getBattlefield());
        GameCardInstance attached = addInstance(card, owner, owner.getBattlefield());
        GameCardInstance inHand = addInstance(card, owner, owner.getHand());
        List.of(leaving, changingController, attached, inHand).forEach(instance -> instance.syncFace(false));
        leaving.getAttachedCards().add(attached);
        addInstance(splitCard(), owner, owner.getBattlefield());
        game = games.saveAndFlush(game);
        activeGames.activate(game);
        entityManager.flush();

        ObjectNode json = mapper.valueToTree(states.loadForSave("leaving-faces"));
        ObjectNode first = (ObjectNode) json.path("players").get(0);
        ArrayNode battlefield = (ArrayNode) first.path("battlefield");
        for (int index = battlefield.size() - 1; index >= 0; index--) {
            long id = battlefield.get(index).path("gameInstanceId").asLong();
            if (id == leaving.getId()) {
                ((ArrayNode) first.path("graveyard")).add(battlefield.remove(index));
            } else if (id == changingController.getId()) {
                ((ArrayNode) json.path("players").get(1).path("battlefield")).add(battlefield.remove(index));
            } else if (battlefield.get(index).path("name").asText().equals("Fire // Ice")) {
                ((ArrayNode) first.path("graveyard")).add(battlefield.remove(index));
            }
        }
        states.save("leaving-faces", mapper.treeToValue(json, GameStateDto.class));

        assertThat(leaving.getName()).isEqualTo(DION);
        assertThat(leaving.getFrontFace()).isTrue();
        assertThat(changingController.getName()).isEqualTo(BAHAMUT);
        assertThat(attached.getName()).isEqualTo(BAHAMUT);
        assertThat(inHand.getName()).isEqualTo(BAHAMUT);
        assertThat(seat(game, 1).getGraveyard())
                .filteredOn(instance -> instance.getName().equals("Fire // Ice"))
                .singleElement()
                .satisfies(instance -> {
                    assertThat(instance.getText()).isEqualTo("Fire deals 2 damage. // Tap target permanent.");
                    assertThat(instance.getFrontFace()).isNull();
                });
    }

    private List<String> prompts(GameSession game) {
        DecisionView decision = new DecisionView(1L, game.getId(), 1, "ACTION", "Choose a play.",
                "PENDING", Instant.now(), null, null);
        return List.of(composer.assembleMessage(game.getId(), 1, "Choose a play."),
                composer.assembleContext(decision));
    }

    private Card dion() {
        Card card = new Card(DION + " // " + BAHAMUT);
        card.setManaAsString("{3}{W}");
        card.setTypeLine("Legendary Creature — Human Noble Knight // Legendary Enchantment Creature — Saga Dragon");
        card.setText("Dragonfire Dive // Wings of Light");
        card.setPower("3");
        card.setToughness("3");
        card.setBackName(BAHAMUT);
        card.setBackManaCost("");
        card.setBackTypeLine("Legendary Enchantment Creature — Saga Dragon");
        card.setBackText("Wings of Light");
        card.setBackPower("5");
        card.setBackToughness("5");
        return cards.save(card);
    }

    private Card splitCard() {
        Card card = new Card("Fire // Ice");
        card.setTypeLine("Instant // Instant");
        card.setText("Fire deals 2 damage. // Tap target permanent.");
        return cards.save(card);
    }

    private static GameSession newGame(String slot) {
        GameSession game = new GameSession();
        game.setSlotKey(slot);
        for (int seat = 1; seat <= 4; seat++) {
            Player player = new Player();
            player.setName("Player " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName("Player " + seat);
            game.getPlayers().add(state);
        }
        return game;
    }

    private static PlayerGameState seat(GameSession game, int seat) {
        return game.getPlayers().stream().filter(player -> player.getPlayerId() == seat).findFirst().orElseThrow();
    }

    private static GameCardInstance addInstance(Card card, PlayerGameState owner,
            Collection<GameCardInstance> zone) {
        GameCardInstance instance = new GameCardInstance();
        instance.setCatalogCard(card);
        instance.setOwner(owner);
        instance.setName(card.getName());
        instance.setText(card.getText());
        instance.setTypeLine(card.getTypeLine());
        zone.add(instance);
        return instance;
    }
}
