package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.OrchestratorDtos.ActionProposalResponse;
import com.mtg.commander.dto.OrchestratorDtos.ProposeCastSpellRequest;
import com.mtg.commander.dto.OrchestratorDtos.RecentEvent;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameMessageRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ActiveSessionEvents;
import com.mtg.commander.service.ActionProposalService;
import com.mtg.commander.service.FloatingManaService;
import com.mtg.commander.service.GameMessageAiWorker;
import com.mtg.commander.service.GameMessageService;
import com.mtg.commander.service.GameSnapshotService;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.PublicGameEventService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:floating_mana;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop", "spring.liquibase.enabled=false"
})
@Transactional
class FloatingManaIntegrationTest {
    @Autowired FloatingManaService mana;
    @Autowired FloatingManaController controller;
    @Autowired GameStateService states;
    @Autowired GameSnapshotService snapshots;
    @Autowired GameSessionRepository games;
    @Autowired GameMessageRepository messages;
    @Autowired GameActionRepository actions;
    @Autowired GameMessageService messageService;
    @Autowired PlayerSeatService seats;
    @Autowired ActionProposalService proposals;
    @Autowired PublicGameEventService publicEvents;
    @Autowired EntityManager entityManager;
    @Autowired ObjectMapper mapper;
    @MockBean GameMessageAiWorker worker;

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void aiCastPersistsSpentManaAndItsPublicAnnouncement() {
        GameSession game = game("mana-spell-payment");
        PlayerGameState player = game.getPlayerById(2);
        GameCardInstance spell = new GameCardInstance();
        spell.setOwner(player);
        spell.setName("Pooled spell");
        spell.setTypeLine("Creature");
        spell.setManaCostString("{G}");
        player.getHand().add(spell);
        entityManager.flush();
        add(game, 2, Map.of("G", 2));
        ActionProposalResponse proposal = proposals.proposeCastSpell(2,
                new ProposeCastSpellRequest(spell.getName(), null, "", spell.getId(), "HAND"));
        proposals.approveActionProposal(proposal.decisionId());
        entityManager.flush();
        entityManager.clear();
        PlayerGameState saved = games.findById(game.getId()).orElseThrow().getPlayerById(2);
        assertThat(saved.getFloatingMana()).containsExactlyEntriesOf(Map.of("G", 1));
        assertThat(saved.getHand()).isEmpty();
        assertThat(saved.getBattlefield()).extracting(GameCardInstance::getName).containsExactly("Pooled spell");
        assertThat(publicEvents.recent(game.getId())).extracting(RecentEvent::description)
                .contains("Player 2 played Pooled spell; mana spent: G=1; life paid: 0; floating mana remaining: G=1. "
                        + "Spell effects require manual resolution.");
    }

    @Test
    void addsForHumansAndAiAndSendsInformationWithoutCreatingResponsesOrActions() {
        GameSession game = game("mana-messages");
        add(game, 1, Map.of("W", 2));
        FloatingManaService.State updated = add(game, 2, Map.of("U", 3, "C", 2));
        assertThat(updated.pools().get(1)).containsEntry("W", 2);
        assertThat(updated.pools().get(2)).containsEntry("U", 3).containsEntry("C", 2);
        List<GameMessage> sent = messages.findByGameSessionIdOrderByIdAsc(game.getId());
        assertThat(sent).hasSize(2).allMatch(message -> !message.isResponseRequired()
                && message.getAiResponseStatus() == null && message.getStatus() == GameMessage.Status.SENT);
        assertThat(sent.get(1).getText()).contains("C=2", "U=3", "No response is required");
        assertThat(sent.get(1).getRecipient()).isEqualTo(GameMessage.Participant.PLAYER_2);
        assertThat(actions.findByGameSessionIdOrderByIdAsc(game.getId())).isEmpty();
        verifyNoInteractions(worker);
        entityManager.flush();
        entityManager.clear();
        assertThat(games.findById(game.getId()).orElseThrow().getPlayerById(2).getFloatingMana())
                .containsEntry("U", 3).containsEntry("C", 2);
    }

    @Test
    void savesAndCopiesIndependentPoolsAndInformationMessagesWithoutAcceptingForgedDtoMana() throws Exception {
        GameSession game = game("mana-copies");
        add(game, 1, Map.of("G", 3));
        mana.setExpiration(new FloatingManaService.Expiration(game.getSlotKey(), game.getVersion(),
                ActiveSessionEvents.key(game), 1, false));
        GameStateDto loaded = states.load(game.getSlotKey());
        ObjectNode submitted = mapper.valueToTree(loaded);
        ((ObjectNode) submitted.path("players").get(0)).putObject("floatingMana").put("G", 999);
        ((ObjectNode) submitted.path("players").get(0)).put("floatingManaExpires", true);
        GameStateDto saved = states.save(game.getSlotKey(), mapper.treeToValue(submitted, GameStateDto.class));
        assertThat(saved.players().get(0).floatingMana()).containsExactlyEntriesOf(Map.of("G", 3));
        assertThat(saved.players().get(0).floatingManaExpires()).isFalse();
        GameStateDto named = states.createSave("Mana copy", saved);
        GameStateDto latest = states.saveLatest(states.load(game.getSlotKey()));
        GameStateDto snapshot = snapshots.createSnapshot(game.getSlotKey(), "mana-snapshot");
        for (GameStateDto copy : List.of(named, latest, snapshot)) {
            GameStateDto current = states.load(copy.slotKey());
            assertThat(current.players().get(0).floatingMana()).containsExactlyEntriesOf(Map.of("G", 3));
            assertThat(current.players().get(0).floatingManaExpires()).isFalse();
            GameSession copied = games.findBySlotKey(copy.slotKey()).orElseThrow();
            add(copied, 1, Map.of("G", 1));
            assertThat(copied.getPlayerById(1).getFloatingMana()).containsEntry("G", 4);
            assertThat(messages.findByGameSessionIdOrderByIdAsc(copied.getId()).get(0).isResponseRequired()).isFalse();
        }
        assertThat(game.getPlayerById(1).getFloatingMana()).containsEntry("G", 3);
    }

    @Test
    void loadingAnEmptySaveRemovesOldManaAndInformationFromTheActiveState() {
        GameSession game = game("mana-isolation");
        GameStateDto empty = states.createSave("Empty pool", states.load(game.getSlotKey()));
        states.load(game.getSlotKey());
        add(game, 1, Map.of("R", 2));
        states.load(empty.slotKey());
        assertThat(mana.current().pools().get(1)).isEmpty();
        assertThat(messageService.list(GameMessage.Participant.PLAYER_1).messages()).isEmpty();
    }

    @Test
    void staleInvalidAndOverflowingAdditionsNeverPartiallyChangeManaOrSendMessages() {
        GameSession game = game("mana-invalid");
        assertThatThrownBy(() -> mana.add(new FloatingManaService.Add(game.getSlotKey(), game.getVersion() + 1,
                ActiveSessionEvents.key(game), 1, Map.of("W", 1)))).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> add(game, 1, Map.of("U", -1))).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> add(game, 1, Map.of("X", 1))).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> add(game, 1, Map.of("W", 0))).isInstanceOf(ResponseStatusException.class);
        assertThat(game.getPlayerById(1).getFloatingMana()).isEmpty();
        assertThat(messages.findByGameSessionIdOrderByIdAsc(game.getId())).isEmpty();
        add(game, 1, Map.of("W", Integer.MAX_VALUE));
        assertThatThrownBy(() -> add(game, 1, Map.of("W", 1, "U", 1))).isInstanceOf(ResponseStatusException.class);
        assertThat(game.getPlayerById(1).getFloatingMana()).containsExactlyEntriesOf(Map.of("W", Integer.MAX_VALUE));
        assertThat(messages.findByGameSessionIdOrderByIdAsc(game.getId())).hasSize(1);
    }

    @Test
    void endTurnExpiresAllEnabledPoolsButPhaseChangesAndRepeatedSavesDoNot() {
        GameSession game = game("mana-end-turn");
        for (int seat = 1; seat <= 4; seat++) {
            add(game, seat, Map.of("C", seat));
        }
        FloatingManaService.State changed = mana.setExpiration(new FloatingManaService.Expiration(
                game.getSlotKey(), game.getVersion(), ActiveSessionEvents.key(game), 3, false));
        assertThat(changed.floatingManaExpires().get(3)).isFalse();
        GameStateDto loaded = states.load(game.getSlotKey());
        GameStateDto cleanup = states.save(game.getSlotKey(), new GameStateDto(loaded.slotKey(),
                loaded.turnNumber(), "CLEANUP", 1, loaded.version(), loaded.players(), loaded.rules(),
                loaded.interactionKey()));
        assertThat(cleanup.players().get(1).floatingMana()).containsEntry("C", 2);
        GameStateDto ended = states.save(game.getSlotKey(), new GameStateDto(cleanup.slotKey(),
                cleanup.turnNumber() + 1, "UPKEEP", 2, cleanup.version(), cleanup.players(), cleanup.rules(),
                cleanup.interactionKey()));
        assertThat(ended.players().get(0).floatingMana()).isEmpty();
        assertThat(ended.players().get(1).floatingMana()).isEmpty();
        assertThat(ended.players().get(2).floatingMana()).containsExactlyEntriesOf(Map.of("C", 3));
        assertThat(ended.players().get(3).floatingMana()).isEmpty();
        add(game, 2, Map.of("U", 1));
        GameStateDto sameTurn = states.save(game.getSlotKey(), states.load(game.getSlotKey()));
        assertThat(sameTurn.players().get(1).floatingMana()).containsEntry("U", 1);
        entityManager.flush();
        entityManager.clear();
        assertThat(games.findById(game.getId()).orElseThrow().getPlayerById(1).getFloatingMana()).isEmpty();
        assertThat(games.findById(game.getId()).orElseThrow().getPlayerById(3).getFloatingMana())
                .containsExactlyEntriesOf(Map.of("C", 3));
    }

    @Test
    void expirationRejectsStaleMissingAndInvalidRequestsWithoutChangingThePool() {
        GameSession game = game("mana-expiration");
        add(game, 1, Map.of("W", 2));
        assertThatThrownBy(() -> mana.setExpiration(new FloatingManaService.Expiration(
                game.getSlotKey(), game.getVersion() + 1, ActiveSessionEvents.key(game), 1, false)))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> mana.setExpiration(new FloatingManaService.Expiration(
                game.getSlotKey(), game.getVersion(), ActiveSessionEvents.key(game), 1, null)))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> mana.setExpiration(new FloatingManaService.Expiration(
                game.getSlotKey(), game.getVersion(), ActiveSessionEvents.key(game), 5, false)))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(game.getPlayerById(1).isFloatingManaExpires()).isTrue();
        assertThat(game.getPlayerById(1).getFloatingMana()).containsEntry("W", 2);
        assertThat(messages.findByGameSessionIdOrderByIdAsc(game.getId())).hasSize(1);
    }

    @Test
    void latestCopyOfAnAdvancedTurnExpiresOnlyItsEnabledPoolsWithoutChangingTheSource() {
        GameSession game = game("mana-latest-end");
        add(game, 1, Map.of("W", 2));
        add(game, 2, Map.of("U", 3));
        mana.setExpiration(new FloatingManaService.Expiration(game.getSlotKey(), game.getVersion(),
                ActiveSessionEvents.key(game), 2, false));
        GameStateDto loaded = states.load(game.getSlotKey());
        GameStateDto latest = states.saveLatest(new GameStateDto(loaded.slotKey(), loaded.turnNumber() + 1,
                "UPKEEP", 2, loaded.version(), loaded.players(), loaded.rules(), loaded.interactionKey()));
        assertThat(latest.players().get(0).floatingMana()).isEmpty();
        assertThat(latest.players().get(1).floatingMana()).containsEntry("U", 3);
        assertThat(latest.players().get(1).floatingManaExpires()).isFalse();
        assertThat(game.getPlayerById(1).getFloatingMana()).containsEntry("W", 2);
    }

    @Test
    void onlyHumanAdministratorsCanAddManaThroughTheController() {
        GameSession game = game("mana-auth");
        FloatingManaService.Add request = new FloatingManaService.Add(game.getSlotKey(), game.getVersion(),
                ActiveSessionEvents.key(game), 1, Map.of("B", 1));
        assertThatThrownBy(() -> controller.add(request)).isInstanceOf(ResponseStatusException.class);
        FloatingManaService.Expiration expiration = new FloatingManaService.Expiration(game.getSlotKey(),
                game.getVersion(), ActiveSessionEvents.key(game), 1, false);
        assertThatThrownBy(() -> controller.setExpiration(expiration)).isInstanceOf(ResponseStatusException.class);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "player", null, List.of(new SimpleGrantedAuthority("ROLE_PLAYER_SEAT_1"))));
        assertThatThrownBy(() -> controller.add(request)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> controller.setExpiration(expiration)).isInstanceOf(ResponseStatusException.class);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "admin", null, List.of(new SimpleGrantedAuthority("ROLE_HUMAN"))));
        assertThat(controller.add(request).pools().get(1)).containsEntry("B", 1);
        assertThat(controller.setExpiration(new FloatingManaService.Expiration(game.getSlotKey(), game.getVersion(),
                ActiveSessionEvents.key(game), 1, false)).floatingManaExpires().get(1)).isFalse();
    }

    private FloatingManaService.State add(GameSession game, int seat, Map<String, Integer> additions) {
        return mana.add(new FloatingManaService.Add(game.getSlotKey(), game.getVersion(),
                ActiveSessionEvents.key(game), seat, additions));
    }

    private GameSession game(String slot) {
        GameSession game = new GameSession();
        game.setSlotKey(slot);
        game.setActiveGame(true);
        for (int seat = 1; seat <= 4; seat++) {
            seats.setHuman(seat, seat != 2);
            Player player = new Player();
            player.setName("Player " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName(player.getName());
            state.setHumanPlayer(seat != 2);
            game.getPlayers().add(state);
        }
        return games.saveAndFlush(game);
    }
}
