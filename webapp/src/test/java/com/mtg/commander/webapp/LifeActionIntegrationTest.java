package com.mtg.commander.webapp;

import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessLeaseStatus;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameMessageRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.service.AiActionCallService;
import com.mtg.commander.service.LifeActionService;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.GameMessageService;
import com.mtg.commander.service.PlayerNoticeService;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:life_actions;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@Transactional
class LifeActionIntegrationTest {
    @Autowired GameSessionRepository games;
    @Autowired GameActionRepository actions;
    @Autowired GameMessageRepository messages;
    @Autowired AccessLeaseRepository leases;
    @Autowired AccessRequestRepository requests;
    @Autowired ActiveGameService activeGames;
    @Autowired PlayerSeatService seats;
    @Autowired LifeActionService life;
    @Autowired GameStateService states;
    @Autowired GameMessageService gameMessages;
    @Autowired PlayerNoticeService notices;
    @Autowired AiActionCallService ai;
    @Autowired AccessRecordService accessRecords;
    @Autowired EntityManager entityManager;

    @Test
    void humanRequestApprovalConsumesOneBoundLeaseAndCannotReplay() {
        GameSession game = game("life-human", true);
        life.request(new LifeActionService.Request(game.getSlotKey(), game.getVersion(), 1, 3,
                LifeActionService.Direction.LOSS, "Example", "Pay life"));
        LifeActionService.AdminView review = life.reviews(game.getSlotKey()).getFirst();
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
        life.review(review.action().id(), new LifeActionService.Review(game.getSlotKey(),
                review.action().version(), true, "Allowed"));
        GameAction action = actions.findById(review.action().id()).orElseThrow();
        AccessLease lease = leases.findById(action.getLeaseId()).orElseThrow();
        assertThat(action.getState()).isEqualTo(GameAction.State.COMPLETED);
        assertThat(lease.getStatus()).isEqualTo(AccessLeaseStatus.CONSUMED);
        assertThat(lease.getUsesConsumed()).isEqualTo(1);
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(37);
        assertThat(messages.findById(action.getResponseMessageId()).orElseThrow().isResponseRequired()).isFalse();
        assertThat(life.pending(game.getSlotKey(), 1)).hasSize(1);
        assertThatThrownBy(() -> life.useLease(1, lease.getId())).isInstanceOf(ResponseStatusException.class);
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(37);
    }

    @Test
    void optionalChoicesAndMandatoryInformationAreDistinct() {
        GameSession game = game("life-choices", true);
        LifeActionService.View offer = life.start(new LifeActionService.Start(game.getSlotKey(),
                game.getVersion(), 1, 5, LifeActionService.Direction.GAIN, true));
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
        LifeActionService.View declined = life.choose(offer.id(),
                new LifeActionService.Choice(game.getSlotKey(), 1, offer.version(), false));
        assertThat(declined.state()).isEqualTo("DISMISSED");
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
        assertThatThrownBy(() -> life.choose(offer.id(),
                new LifeActionService.Choice(game.getSlotKey(), 1, offer.version(), true)))
                .isInstanceOf(ResponseStatusException.class);
        LifeActionService.View mandatory = life.start(new LifeActionService.Start(game.getSlotKey(),
                game.getVersion(), 1, 4, LifeActionService.Direction.GAIN, false));
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(44);
        GameMessage info = messages.findById(mandatory.messageId()).orElseThrow();
        assertThat(info.isResponseRequired()).isFalse();
        assertThat(life.pending(game.getSlotKey(), 1)).hasSize(1);
    }

    @Test
    void aiRequestsAndConsumesLifeLeaseThroughStructuredActions() {
        GameSession game = game("life-ai", false);
        ai.process(1, """
                {"message":"Pay life","actions":[{"type":"LIFE_REQUEST",
                "data":{"direction":"LOSS","amount":2,"sourceCardName":"Effect","reason":"Activate effect"}}]}
                """);
        LifeActionService.AdminView review = life.reviews(game.getSlotKey()).getFirst();
        life.review(review.action().id(), new LifeActionService.Review(game.getSlotKey(),
                review.action().version(), true, ""));
        GameAction action = actions.findById(review.action().id()).orElseThrow();
        assertThat(action.getState()).isEqualTo(GameAction.State.LEASED);
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
        ai.process(1, """
                {"message":"Use permission","actions":[{"type":"LIFE_LEASE","data":{"leaseId":%d}}]}
                """.formatted(action.getLeaseId()));
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(38);
        assertThat(action.getState()).isEqualTo(GameAction.State.COMPLETED);
    }

    @Test
    void peaceTimeBlocksLifeLossWithoutChangingTheTotal() {
        GameSession game = game("life-peace", true);
        game.setPeaceTimeTurns(2);
        entityManager.flush();
        assertThatThrownBy(() -> life.start(new LifeActionService.Start(game.getSlotKey(),
                game.getVersion(), 1, 2, LifeActionService.Direction.LOSS, false)))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("peace time");
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
    }

    @Test
    void dismissedHumanRequestNeverChangesLife() {
        GameSession game = game("life-dismiss", true);
        life.request(new LifeActionService.Request(game.getSlotKey(), game.getVersion(), 1, 3,
                LifeActionService.Direction.GAIN, "Effect", "Gain life"));
        LifeActionService.View request = life.reviews(game.getSlotKey()).getFirst().action();
        life.review(request.id(), new LifeActionService.Review(game.getSlotKey(), request.version(), false, "No"));
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
        assertThat(actions.findById(request.id()).orElseThrow().getState()).isEqualTo(GameAction.State.DISMISSED);
        assertThat(life.reviews(game.getSlotKey())).isEmpty();
    }

    @Test
    void revokedAiLeaseCannotChangeLifeAndClosesThePendingAction() {
        GameSession game = game("life-revoke", false);
        life.request(new LifeActionService.Request(game.getSlotKey(), game.getVersion(), 1, 2,
                LifeActionService.Direction.GAIN, "Effect", "Gain life"));
        LifeActionService.View request = life.reviews(game.getSlotKey()).getFirst().action();
        life.review(request.id(), new LifeActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        long leaseId = action.getLeaseId();
        accessRecords.revoke(leaseId);
        assertThat(action.getState()).isEqualTo(GameAction.State.DISMISSED);
        assertThatThrownBy(() -> life.useLease(1, leaseId)).isInstanceOf(ResponseStatusException.class);
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
    }

    @Test
    void expiredAiLeaseCannotChangeLifeAndClosesThePendingAction() {
        GameSession game = game("life-expired", false);
        life.request(new LifeActionService.Request(game.getSlotKey(), game.getVersion(), 1, 2,
                LifeActionService.Direction.GAIN, "Effect", "Gain life"));
        LifeActionService.View request = life.reviews(game.getSlotKey()).getFirst().action();
        life.review(request.id(), new LifeActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        AccessLease lease = leases.findById(action.getLeaseId()).orElseThrow();
        lease.setExpiresAt(Instant.now().minusSeconds(10));
        entityManager.flush();
        accessRecords.expireDueLifeRecords();
        assertThat(lease.getStatus()).isEqualTo(AccessLeaseStatus.EXPIRED);
        assertThat(action.getState()).isEqualTo(GameAction.State.DISMISSED);
        assertThatThrownBy(() -> life.useLease(1, lease.getId())).isInstanceOf(ResponseStatusException.class);
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
    }

    @Test
    void expiredLifeRequestIsDismissedByTheLifeExpirySweep() {
        GameSession game = game("life-request-expired", true);
        life.request(new LifeActionService.Request(game.getSlotKey(), game.getVersion(), 1, 2,
                LifeActionService.Direction.GAIN, "Effect", "Gain life"));
        LifeActionService.View request = life.reviews(game.getSlotKey()).getFirst().action();
        GameAction action = actions.findById(request.id()).orElseThrow();
        requests.findById(action.getLifeRequestId()).orElseThrow().setExpiresAt(Instant.now().minusSeconds(10));
        entityManager.flush();
        accessRecords.expireDueLifeRecords();
        assertThat(action.getState()).isEqualTo(GameAction.State.DISMISSED);
        assertThat(life.reviews(game.getSlotKey())).isEmpty();
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
    }

    @Test
    void staleAndCrossSeatChoicesDoNotApply() {
        GameSession game = game("life-stale", true);
        LifeActionService.View offer = life.start(new LifeActionService.Start(game.getSlotKey(),
                game.getVersion(), 1, 5, LifeActionService.Direction.GAIN, true));
        assertThatThrownBy(() -> life.choose(offer.id(),
                new LifeActionService.Choice(game.getSlotKey(), 1, offer.version() + 1, true)))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
        assertThatThrownBy(() -> life.choose(offer.id(),
                new LifeActionService.Choice(game.getSlotKey(), 2, offer.version(), true)))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(game.getPlayerById(1).getLifePoints()).isEqualTo(40);
    }

    @Test
    void namedSaveKeepsLifeTotalsAndPendingLifeActions() {
        GameSession game = game("life-copy", true);
        seatFourPlayers(game);
        life.start(new LifeActionService.Start(game.getSlotKey(), game.getVersion(), 1, 4,
                LifeActionService.Direction.GAIN, false));
        life.start(new LifeActionService.Start(game.getSlotKey(), game.getVersion(), 1, 2,
                LifeActionService.Direction.GAIN, true));
        life.request(new LifeActionService.Request(game.getSlotKey(), game.getVersion(), 1, 3,
                LifeActionService.Direction.LOSS, "Effect", "Pay life"));
        entityManager.flush();

        var saved = states.createSave("Pending life copy", states.loadForSave(game.getSlotKey()));
        entityManager.flush();
        entityManager.clear();

        GameSession copy = games.findBySlotKey(saved.slotKey()).orElseThrow();
        assertThat(copy.getPlayerById(1).getLifePoints()).isEqualTo(44);
        // The unacknowledged result, the open offer and the request awaiting approval.
        assertThat(life.pending(saved.slotKey(), 1)).hasSize(2);
        LifeActionService.View request = life.reviews(saved.slotKey()).getFirst().action();
        life.review(request.id(), new LifeActionService.Review(saved.slotKey(), request.version(), true, ""));
        assertThat(games.findBySlotKey(saved.slotKey()).orElseThrow().getPlayerById(1).getLifePoints())
                .isEqualTo(41);
    }

    @Test
    void unreadAdministratorMessagesSurviveASaveUntilAcknowledged() {
        GameSession game = game("life-notice", true);
        seatFourPlayers(game);
        gameMessages.send(game.getSlotKey(), GameMessage.Participant.ADMIN, GameMessage.Participant.PLAYER_1,
                "Please check your board", null);
        entityManager.flush();

        var saved = states.createSave("Unread copy", states.loadForSave(game.getSlotKey()));
        entityManager.flush();
        entityManager.clear();

        PlayerNoticeService.Notice notice = notices.unacknowledged(1).getFirst();
        assertThat(notice.slotKey()).isEqualTo(saved.slotKey());
        assertThat(notice.message()).isEqualTo("Please check your board");
        assertThat(notices.unacknowledged(2)).isEmpty();
        assertThatThrownBy(() -> notices.acknowledge(saved.slotKey(), 2, notice.id()))
                .isInstanceOf(ResponseStatusException.class);
        notices.acknowledge(saved.slotKey(), 1, notice.id());
        assertThat(notices.unacknowledged(1)).isEmpty();
    }

    private void seatFourPlayers(GameSession game) {
        for (int seat = 2; seat <= 4; seat++) {
            Player player = new Player();
            player.setName("Player " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName("Player " + seat);
            game.getPlayers().add(state);
        }
        entityManager.flush();
    }

    private GameSession game(String slot, boolean human) {
        seats.setHuman(1, human);
        GameSession game = new GameSession();
        game.setSlotKey(slot);
        Player player = new Player();
        player.setName("Player 1");
        PlayerGameState state = new PlayerGameState();
        state.setGameSession(game);
        state.setPlayer(player);
        state.setPlayerId(1);
        state.setDisplayName("Player 1");
        state.setHumanPlayer(human);
        game.getPlayers().add(state);
        game = games.saveAndFlush(game);
        activeGames.activate(game);
        entityManager.flush();
        return game;
    }
}
