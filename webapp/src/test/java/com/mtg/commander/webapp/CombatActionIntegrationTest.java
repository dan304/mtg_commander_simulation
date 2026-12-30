package com.mtg.commander.webapp;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameMessageRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AutoSaveSessionCopier;
import com.mtg.commander.service.CombatService;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:combat_actions;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@Transactional
class CombatActionIntegrationTest {
    @Autowired GameSessionRepository games;
    @Autowired GameActionRepository actions;
    @Autowired GameMessageRepository messages;
    @Autowired ActiveGameService activeGames;
    @Autowired PlayerSeatService seats;
    @Autowired CombatService combat;
    @Autowired AutoSaveSessionCopier autoSaveCopier;
    @Autowired EntityManager entityManager;

    @Test
    void approvedAttackTapsNonVigilantCreaturesAndPromptsEveryAttackedPlayer() {
        GameSession game = game("combat-attack");
        GameCardInstance bear = add(game, 1, "Bear", 2, 2, "");
        GameCardInstance angel = add(game, 1, "Angel", 4, 4, "Flying, vigilance");
        GameCardInstance sleeping = add(game, 1, "Sleeper", 1, 1, "");
        sleeping.setTapped(true);
        entityManager.flush();

        assertThatThrownBy(() -> declare(game, target(2, sleeping))).isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("tapped");
        CombatService.View attack = declare(game, target(2, bear), target(3, angel));
        assertThat(attack.state()).isEqualTo("PROPOSED");
        assertThat(bear.isTapped()).isFalse();

        approve(game, attack);

        assertThat(bear.isTapped()).isTrue();
        assertThat(angel.isTapped()).isFalse();
        assertThat(combat.pending(game.getSlotKey(), 2)).singleElement()
                .satisfies(view -> assertThat(view.type()).isEqualTo("DECLARE_BLOCKERS"));
        assertThat(combat.pending(game.getSlotKey(), 3)).hasSize(1);
        assertThat(combat.pending(game.getSlotKey(), 1)).isEmpty();
        assertThat(messages.findByGameSessionIdOrderByIdAsc(game.getId()))
                .filteredOn(message -> message.getRecipient() == GameMessage.Participant.player(2))
                .singleElement().satisfies(message -> assertThat(message.getText()).contains("Bear 2/2")
                        .doesNotContain("Angel"));
    }

    @Test
    void blockersAreValidatedPersistedEstimatedAndSurviveSaveCopies() {
        GameSession game = game("combat-block");
        GameCardInstance loran = add(game, 1, "Loran", 2, 1, "");
        GameCardInstance aerith = add(game, 1, "Aerith", 2, 2, "Lifelink");
        GameCardInstance thancred = add(game, 1, "Thancred", 3, 5, "");
        GameCardInstance alisaie = add(game, 2, "Alisaie", 3, 2, "");
        GameCardInstance uldaros = add(game, 2, "Uldaros", 5, 5, "");
        GameCardInstance sygg = add(game, 2, "Sygg", 1, 3, "");
        add(game, 2, "Birds", 0, 1, "Flying");
        entityManager.flush();
        approve(game, declare(game, target(2, loran, aerith, thancred)));
        long blockId = combat.pending(game.getSlotKey(), 2).getFirst().id();

        assertThatThrownBy(() -> combat.draft(blockId, blocks(game,
                assign(aerith, sygg), assign(thancred, sygg))))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("more than one");
        CombatService.Blocking draft = combat.draft(blockId,
                blocks(game, assign(thancred, alisaie, uldaros), assign(aerith, sygg)));

        CombatService.Estimate estimate = draft.estimate();
        assertThat(estimate.totalAttackPower()).isEqualTo(7);
        assertThat(estimate.damageToDefender()).isEqualTo(2);
        assertThat(estimate.attackerLifeGain()).isEqualTo(2);
        assertThat(estimate.attackers()).filteredOn(entry -> entry.attackerId() == thancred.getId()).singleElement()
                .satisfies(entry -> {
                    assertThat(entry.blockers()).isEqualTo(2);
                    assertThat(entry.powerBlocked()).isEqualTo(3);
                    assertThat(entry.blockerToughness()).isEqualTo(7);
                    assertThat(entry.damageToAttacker()).isEqualTo(8);
                });
        assertThat(estimate.incomplete()).isTrue();

        GameSession copy = games.findBySlotKey(autoSaveCopier.restore(
                autoSaveCopier.copy(game.getId()).targetSlot())).orElseThrow();
        GameAction copied = actions.findByGameSessionIdOrderByIdAsc(copy.getId()).stream()
                .filter(action -> action.getType() == GameAction.Type.DECLARE_BLOCKERS).findFirst().orElseThrow();
        List<Long> copiedCards = copy.getPlayerById(1).getBattlefield().stream()
                .map(GameCardInstance::getId).toList();
        assertThat(copied.getState()).isEqualTo(GameAction.State.LEASED);
        activeGames.activate(copy);
        CombatService.Blocking restored = combat.blocking(copy.getSlotKey(), 2, copied.getId());
        assertThat(restored.attackers()).extracting(CombatService.CardInfo::id).containsExactlyElementsOf(copiedCards);
        assertThat(restored.assignments()).hasSize(2);
        assertThat(restored.estimate().damageToDefender()).isEqualTo(2);

        activeGames.activate(game);
        combat.confirm(blockId, blocks(game, assign(thancred, alisaie, uldaros), assign(aerith, sygg)));
        CombatService.View confirmed = combat.pending(game.getSlotKey(), 2).getFirst();
        assertThat(confirmed.state()).isEqualTo("RESPONDED");
        assertThat(combat.reviews(game.getSlotKey())).singleElement().satisfies(review ->
                assertThat(review.detail()).contains("Loran is unblocked").contains("Player 2 takes 2 damage"));
        approve(game, confirmed);
        assertThat(combat.reviews(game.getSlotKey())).isEmpty();
    }

    @Test
    void attackWithoutTargetsIsSentAsADeclineAndAdminCanPromptAndDismiss() {
        GameSession game = game("combat-decline");
        CombatService.View prompt = combat.prompt(new CombatService.Prompt(game.getSlotKey(), 2));

        CombatService.View declined = combat.declare(
                new CombatService.Declaration(game.getSlotKey(), 2, prompt.id(), List.of()));

        assertThat(declined.state()).isEqualTo("RESPONDED");
        assertThat(messages.findByGameSessionIdOrderByIdAsc(game.getId()))
                .filteredOn(message -> message.getRecipient() == GameMessage.Participant.ADMIN)
                .singleElement().satisfies(message -> assertThat(message.getText()).contains("declines to attack"));
        combat.review(declined.id(), new CombatService.Review(game.getSlotKey(),
                combat.pending(game.getSlotKey(), 2).getFirst().version(), false, "Wrong turn"));
        assertThat(combat.pending(game.getSlotKey(), 2)).isEmpty();
        assertThatThrownBy(() -> combat.declare(new CombatService.Declaration(game.getSlotKey(), 2, null, List.of())))
                .hasMessageContaining("active player");
    }

    private CombatService.View declare(GameSession game, CombatService.TargetSelection... targets) {
        return combat.declare(new CombatService.Declaration(game.getSlotKey(), 1, null, List.of(targets)));
    }

    private void approve(GameSession game, CombatService.View view) {
        long version = combat.pending(game.getSlotKey(), view.seat()).stream()
                .filter(entry -> entry.id() == view.id()).findFirst().orElseThrow().version();
        combat.review(view.id(), new CombatService.Review(game.getSlotKey(), version, true, ""));
    }

    private static CombatService.TargetSelection target(int seat, GameCardInstance... cards) {
        return new CombatService.TargetSelection(seat, java.util.Arrays.stream(cards)
                .map(GameCardInstance::getId).toList());
    }

    private static CombatService.Assignment assign(GameCardInstance attacker, GameCardInstance... blockers) {
        return new CombatService.Assignment(attacker.getId(), java.util.Arrays.stream(blockers)
                .map(GameCardInstance::getId).toList());
    }

    private static CombatService.Blocks blocks(GameSession game, CombatService.Assignment... assignments) {
        return new CombatService.Blocks(game.getSlotKey(), 2, List.of(assignments));
    }

    private GameCardInstance add(GameSession game, int seat, String name, int power, int toughness, String text) {
        PlayerGameState player = game.getPlayerById(seat);
        GameCardInstance card = new GameCardInstance();
        card.setOwner(player);
        card.setName(name);
        card.setTypeLine("Creature - Test");
        card.setText(text);
        card.setPower(String.valueOf(power));
        card.setToughness(String.valueOf(toughness));
        entityManager.persist(card);
        player.getBattlefield().add(card);
        return card;
    }

    private GameSession game(String slot) {
        for (int seat = 1; seat <= 3; seat++) {
            seats.setHuman(seat, true);
        }
        GameSession game = new GameSession();
        game.setSlotKey(slot);
        for (int seat = 1; seat <= 3; seat++) {
            Player player = new Player();
            player.setName("Player " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName("Player " + seat);
            state.setHumanPlayer(true);
            game.getPlayers().add(state);
        }
        game = games.saveAndFlush(game);
        game.setCurrentPlayer(game.getPlayerById(1));
        entityManager.flush();
        activeGames.activate(game);
        entityManager.flush();
        return game;
    }
}
