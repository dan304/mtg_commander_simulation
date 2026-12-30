package com.mtg.commander.webapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessLeaseStatus;
import com.mtg.commander.model.GameAction;
import com.mtg.commander.model.GameCardCounter;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.Player;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AccessLeaseRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.service.GameStateService;
import com.mtg.commander.service.PlayerService;
import com.mtg.commander.service.AutoSaveSessionCopier;
import com.mtg.commander.dto.GameStateDto;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.repository.GameMessageRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AiActionCallService;
import com.mtg.commander.service.CounterActionService;
import com.mtg.commander.service.BattlefieldFeatureService;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.dto.BattlefieldFeatureDtos.StackActionRequest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:counter_actions;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@Transactional
class CounterActionIntegrationTest {
    @Autowired GameSessionRepository games;
    @Autowired GameActionRepository actions;
    @Autowired GameMessageRepository messages;
    @Autowired AccessLeaseRepository leases;
    @Autowired ActiveGameService activeGames;
    @Autowired PlayerSeatService seats;
    @Autowired CounterActionService counters;
    @Autowired AiActionCallService ai;
    @Autowired AccessRecordService accessRecords;
    @Autowired BattlefieldFeatureService battlefield;
    @Autowired EntityManager entityManager;
    @Autowired GameController gameController;
    @Autowired ObjectMapper mapper;
    @Autowired GameStateService gameStates;
    @Autowired AccessRequestRepository requests;
    @Autowired AutoSaveSessionCopier autoSaveCopier;

    @Test
    void removalRequestsAndAdminOffersDeserializeFromHttpPayloads() throws Exception {
        CounterActionService.Start start = mapper.readValue("""
                {"slotKey":"game","gameVersion":1,"cardIds":[1,2],"counterType":"Charge",
                 "counterName":"Charge","amount":2,"mayAdd":true,"removal":true,"recipientSeat":2}
                """, CounterActionService.Start.class);
        CounterActionService.Request request = mapper.readValue("""
                {"slotKey":"game","gameVersion":1,"seat":1,"cardIds":[1,2],"counterType":"Charge",
                 "counterName":"Charge","amount":2,"source":"Effect","reason":"Pay","removal":true}
                """, CounterActionService.Request.class);
        assertThat(start.recipientSeat()).isEqualTo(2);
        assertThat(start.removal()).isTrue();
        assertThat(request.cardIds()).containsExactly(1L, 2L);
        assertThat(request.removal()).isTrue();
    }

    @Test
    void humanRequestOnOpponentConsumesOneLeaseAndNotifiesController() {
        GameSession game = game("counter-human", true);
        GameCardInstance target = game.getPlayerById(2).getBattlefield().getFirst();
        CounterActionService.View request = counters.request(new CounterActionService.Request(game.getSlotKey(),
                game.getVersion(), 1, List.of(target.getId()), "+1/+1", "+1/+1", 2, "Effect", "Add counters"));
        assertThat(target.getCounters()).isEmpty();
        counters.review(request.id(), new CounterActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        AccessLease lease = leases.findById(action.getLeaseId()).orElseThrow();
        assertThat(lease.getStatus()).isEqualTo(AccessLeaseStatus.CONSUMED);
        assertThat(target.getCounters()).singleElement().satisfies(counter -> {
            assertThat(counter.getType()).isEqualTo("+1/+1");
            assertThat(counter.getAmount()).isEqualTo(2);
        });
        assertThat(counters.pending(game.getSlotKey(), 2)).hasSize(1);
        assertThatThrownBy(() -> counters.useLease(1, lease.getId())).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void optionalCountersCanBeDeclinedOrAcceptedByTheAiController() {
        GameSession game = game("counter-ai-choice", false);
        GameCardInstance target = game.getPlayerById(2).getBattlefield().getFirst();
        CounterActionService.View declined = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Other", "Shield", 1, true));
        ai.process(2, """
                {"message":"Decline","actions":[{"type":"COUNTER_CHOICE","data":{"actionId":%d,"version":%d,"accept":false}}]}
                """.formatted(declined.id(), declined.version()));
        assertThat(target.getCounters()).isEmpty();
        CounterActionService.View accepted = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Other", "Shield", 2, true));
        ai.process(2, """
                {"message":"Accept","actions":[{"type":"COUNTER_CHOICE","data":{"actionId":%d,"version":%d,"accept":true}}]}
                """.formatted(accepted.id(), accepted.version()));
        assertThat(target.getCounters()).singleElement().satisfies(counter -> {
            assertThat(counter.getType()).isEqualTo("Other");
            assertThat(counter.getName()).isEqualTo("Shield");
            assertThat(counter.getAmount()).isEqualTo(2);
        });
    }

    @Test
    void aiRequestRequiresLeaseAndExpiredLeaseCannotBeUsed() {
        GameSession game = game("counter-ai-lease", false);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        ai.process(2, """
                {"message":"Counters","actions":[{"type":"ADD_COUNTERS","data":{"cardInstanceId":%d,
                "counterType":"Charge","amount":3,"reasoning":"Add counters"}}]}
                """.formatted(target.getId()));
        CounterActionService.View request = counters.reviews(game.getSlotKey()).getFirst().action();
        counters.review(request.id(), new CounterActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        AccessLease lease = leases.findById(action.getLeaseId()).orElseThrow();
        assertThat(target.getCounters()).isEmpty();
        lease.setExpiresAt(Instant.now().minusSeconds(10));
        entityManager.flush();
        accessRecords.expireDueLifeRecords();
        assertThat(action.getState()).isEqualTo(GameAction.State.DISMISSED);
        assertThatThrownBy(() -> counters.useLease(2, lease.getId())).isInstanceOf(ResponseStatusException.class);
        assertThat(target.getCounters()).isEmpty();
    }

    @Test
    void aiCanUseAnApprovedLeaseOnlyOnce() {
        GameSession game = game("counter-ai-use", false);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        GameCardInstance second = card(game.getPlayerById(2), "Second target");
        target.getCounters().add(new GameCardCounter(target, "OTHER", "Shield", 1));
        entityManager.flush();
        ai.process(2, """
                {"message":"Counters","actions":[{"type":"ADD_COUNTERS","data":{"cardIds":[%d,%d],
                "counterType":"Shield","amount":3,"reasoning":"Add counters"}}]}
                """.formatted(target.getId(), second.getId()));
        CounterActionService.View request = counters.reviews(game.getSlotKey()).getFirst().action();
        counters.review(request.id(), new CounterActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        long leaseId = action.getLeaseId();
        ai.process(2, """
                {"message":"Use lease","actions":[{"type":"COUNTER_LEASE","data":{"leaseId":%d}}]}
                """.formatted(leaseId));
        assertThat(target.getCounters()).singleElement().satisfies(counter -> {
            assertThat(counter.getType()).isEqualTo("OTHER");
            assertThat(counter.getName()).isEqualTo("Shield");
            assertThat(counter.getAmount()).isEqualTo(4);
        });
        assertThat(second.getCounters()).singleElement()
                .satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(3));
        assertThat(leases.findById(leaseId).orElseThrow().getStatus()).isEqualTo(AccessLeaseStatus.CONSUMED);
        assertThatThrownBy(() -> counters.useLease(2, leaseId)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void humanMultiControllerAdditionAccumulatesOnEverySelectedCard() {
        GameSession game = game("counter-multi-add", true);
        GameCardInstance first = game.getPlayerById(1).getBattlefield().getFirst();
        GameCardInstance land = game.getPlayerById(2).getBattlefield().getFirst();
        game.getPlayerById(2).getBattlefield().remove(land);
        game.getPlayerById(2).getLands().add(land);
        GameCardInstance untouched = card(game.getPlayerById(1), "Untouched");
        first.getCounters().add(new GameCardCounter(first, "+1/+1", "+1/+1", 1));
        land.getCounters().add(new GameCardCounter(land, "+1/+1", "+1/+1", 5));
        entityManager.flush();
        CounterActionService.View request = counters.request(new CounterActionService.Request(game.getSlotKey(),
                game.getVersion(), 1, List.of(first.getId(), land.getId()), "+1/+1", "+1/+1", 3, "Effect", "Add"));
        assertThat(request.seat()).isEqualTo(1);
        assertThat(first.getCounters().getFirst().getAmount()).isEqualTo(1);
        counters.review(request.id(), new CounterActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        assertThat(leases.findById(action.getLeaseId()).orElseThrow().getStatus()).isEqualTo(AccessLeaseStatus.CONSUMED);
        assertThat(untouched.getCounters()).isEmpty();
        Long gameId = game.getId();
        entityManager.flush();
        entityManager.clear();
        GameSession saved = games.findById(gameId).orElseThrow();
        assertThat(saved.getPlayerById(1).getBattlefield().getFirst().getCounters())
                .singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(4));
        assertThat(saved.getPlayerById(2).getLands().getFirst().getCounters())
                .singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(8));
    }

    @Test
    void adminMultiControllerAdditionOffersChoiceOnlyToSelectedRecipient() {
        GameSession game = game("counter-multi-offer", true);
        GameCardInstance first = game.getPlayerById(1).getBattlefield().getFirst();
        GameCardInstance second = game.getPlayerById(2).getBattlefield().getFirst();
        first.getCounters().add(new GameCardCounter(first, "Charge", "Charge", 1));
        entityManager.flush();
        CounterActionService.View declined = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(first.getId(), second.getId()), "Charge", "Charge", 3, true, false, 2));
        counters.choose(declined.id(), new CounterActionService.Choice(game.getSlotKey(), 2, declined.version(), false));
        assertThat(first.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(1));
        assertThat(second.getCounters()).isEmpty();
        CounterActionService.View offer = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(first.getId(), second.getId()), "Charge", "Charge", 3, true, false, 2));
        assertThat(counters.pending(game.getSlotKey(), 1)).isEmpty();
        assertThat(counters.pending(game.getSlotKey(), 2)).extracting(CounterActionService.View::id).contains(offer.id());
        counters.choose(offer.id(), new CounterActionService.Choice(game.getSlotKey(), 2, offer.version(), true));
        assertThat(first.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(4));
        assertThat(second.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(3));
    }

    @Test
    void adminCanChooseARecipientWhoDoesNotControlTheTarget() {
        GameSession game = game("counter-add-any-recipient", true);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        CounterActionService.View offer = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Charge", "Charge", 1, true, false, 2));
        counters.choose(offer.id(), new CounterActionService.Choice(game.getSlotKey(), 2, offer.version(), true));
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(1));
    }

    @Test
    void builtInCountersAccumulateAndCanBeRemovedFromLegacyOtherRecords() {
        GameSession game = game("counter-legacy-built-in", true);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        target.getCounters().add(new GameCardCounter(target, "OTHER", "+1/+1", 1));
        entityManager.flush();
        counters.start(new CounterActionService.Start(game.getSlotKey(), game.getVersion(),
                List.of(target.getId()), "+1/+1", "+1/+1", 3, false));
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(4));
        counters.start(new CounterActionService.Start(game.getSlotKey(), game.getVersion(),
                List.of(target.getId()), "+1/+1", "+1/+1", 2, false, true, 1));
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(2));
    }

    @Test
    void adminMultiControllerAdditionRequiresAnExplicitRecipient() {
        GameSession game = game("counter-multi-recipient", true);
        GameCardInstance first = game.getPlayerById(1).getBattlefield().getFirst();
        GameCardInstance second = game.getPlayerById(2).getBattlefield().getFirst();
        assertThatThrownBy(() -> counters.start(new CounterActionService.Start(game.getSlotKey(), game.getVersion(),
                List.of(first.getId(), second.getId()), "Charge", "Charge", 1, true)))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(first.getCounters()).isEmpty();
        assertThat(second.getCounters()).isEmpty();
    }

    @Test
    void cannotReviewAnAdministratorOfferAsARequest() {
        GameSession game = game("counter-not-request", true);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        CounterActionService.View offer = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Charge", "Charge", 1, true));
        assertThatThrownBy(() -> counters.review(offer.id(),
                new CounterActionService.Review(game.getSlotKey(), offer.version(), true, "")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode().value())
                        .isEqualTo(409));
    }

    @Test
    void mandatoryAdditionUsesExactTokenIdsAndInformationOnly() {
        GameSession game = game("counter-tokens", true);
        PlayerGameState player = game.getPlayerById(1);
        GameCardInstance first = player.getBattlefield().getFirst();
        first.setToken(true);
        GameCardInstance second = card(player, "Second");
        second.setToken(true);
        GameCardInstance third = card(player, "Third");
        third.setToken(true);
        entityManager.flush();
        CounterActionService.View result = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(first.getId(), second.getId()), "Charge", "Charge", 2, false));
        assertThat(first.getCounters()).hasSize(1);
        assertThat(second.getCounters()).hasSize(1);
        assertThat(third.getCounters()).isEmpty();
        GameMessage message = messages.findById(result.messageId()).orElseThrow();
        assertThat(message.isResponseRequired()).isFalse();
    }

    @Test
    void wrongSeatAndStaleOrMissingTargetsCannotExecute() {
        GameSession game = game("counter-stale", true);
        GameCardInstance target = game.getPlayerById(2).getBattlefield().getFirst();
        CounterActionService.View offer = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Charge", "Charge", 1, true));
        assertThatThrownBy(() -> counters.choose(offer.id(),
                new CounterActionService.Choice(game.getSlotKey(), 1, offer.version(), true)))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> counters.choose(offer.id(),
                new CounterActionService.Choice(game.getSlotKey(), 2, offer.version() + 1, true)))
                .isInstanceOf(ResponseStatusException.class);
        game.getPlayerById(2).getBattlefield().remove(target);
        entityManager.flush();
        assertThatThrownBy(() -> counters.choose(offer.id(),
                new CounterActionService.Choice(game.getSlotKey(), 2, offer.version(), true)))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(target.getCounters()).isEmpty();
    }

    @Test
    void humanRemovalRequestCapsEachMatchingTypeAcrossControllersAndConsumesLease() {
        GameSession game = game("counter-remove-request", true);
        GameCardInstance first = game.getPlayerById(1).getBattlefield().getFirst();
        GameCardInstance second = game.getPlayerById(2).getBattlefield().getFirst();
        first.getCounters().add(new GameCardCounter(first, "Other", "Shield", 1));
        first.getCounters().add(new GameCardCounter(first, "OTHER", "Shield", 1));
        first.getCounters().add(new GameCardCounter(first, "Other", "Oil", 5));
        second.getCounters().add(new GameCardCounter(second, "OTHER", "Shield", 4));
        entityManager.flush();
        CounterActionService.View request = counters.request(new CounterActionService.Request(game.getSlotKey(),
                game.getVersion(), 1, List.of(first.getId(), second.getId()), "Other", "Shield", 3,
                "Effect", "Remove counters", true));
        assertThat(first.getCounters()).hasSize(3);
        counters.review(request.id(), new CounterActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        assertThat(leases.findById(action.getLeaseId()).orElseThrow().getStatus()).isEqualTo(AccessLeaseStatus.CONSUMED);
        assertThat(first.getCounters()).singleElement().satisfies(counter -> {
            assertThat(counter.getName()).isEqualTo("Oil");
            assertThat(counter.getAmount()).isEqualTo(5);
        });
        assertThat(second.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(1));
        assertThat(action.getResolutionReason()).contains("#" + first.getId() + ": 2", "#" + second.getId() + ": 3");
        assertThat(counters.pending(game.getSlotKey(), 1)).extracting(CounterActionService.View::removal).contains(true);
        Long gameId = game.getId();
        entityManager.flush();
        entityManager.clear();
        GameSession persisted = games.findById(gameId).orElseThrow();
        assertThat(persisted.getPlayerById(1).getBattlefield().getFirst().getCounters())
                .singleElement().satisfies(counter -> assertThat(counter.getName()).isEqualTo("Oil"));
        assertThat(persisted.getPlayerById(2).getBattlefield().getFirst().getCounters())
                .singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(1));
    }

    @Test
    void adminRemovalNotifiesSelectedPlayerAndOnlyThatPlayerMayChoose() {
        GameSession game = game("counter-remove-offer", true);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        target.getCounters().add(new GameCardCounter(target, "Charge", "Charge", 2));
        entityManager.flush();
        CounterActionService.View offer = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Charge", "Charge", 1, true, true, 2));
        assertThat(counters.pending(game.getSlotKey(), 1)).isEmpty();
        assertThat(counters.pending(game.getSlotKey(), 2)).extracting(CounterActionService.View::id).contains(offer.id());
        counters.choose(offer.id(), new CounterActionService.Choice(game.getSlotKey(), 2, offer.version(), false));
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(2));
        CounterActionService.View next = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Charge", "Charge", 4, true, true, 2));
        counters.choose(next.id(), new CounterActionService.Choice(game.getSlotKey(), 2, next.version(), true));
        assertThat(target.getCounters()).isEmpty();
    }

    @Test
    void aiCanRequestAndUseRemovalLease() {
        GameSession game = game("counter-ai-remove", false);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        target.getCounters().add(new GameCardCounter(target, "Charge", "Charge", 2));
        entityManager.flush();
        ai.process(2, """
                {"message":"Remove","actions":[{"type":"REMOVE_COUNTERS","data":{"cardIds":[%d],
                "counterType":"Charge","amount":1,"reasoning":"Pay cost"}}]}
                """.formatted(target.getId()));
        CounterActionService.View request = counters.reviews(game.getSlotKey()).getFirst().action();
        assertThat(request.removal()).isTrue();
        counters.review(request.id(), new CounterActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        ai.process(2, """
                {"message":"Use lease","actions":[{"type":"COUNTER_LEASE","data":{"leaseId":%d}}]}
                """.formatted(action.getLeaseId()));
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(1));
        assertThat(leases.findById(action.getLeaseId()).orElseThrow().getStatus()).isEqualTo(AccessLeaseStatus.CONSUMED);
    }

    @Test
    void revokedRemovalLeaseCannotChangeCounters() {
        GameSession game = game("counter-remove-revoked", false);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        target.getCounters().add(new GameCardCounter(target, "Charge", "Charge", 2));
        entityManager.flush();
        CounterActionService.View request = counters.request(new CounterActionService.Request(game.getSlotKey(),
                game.getVersion(), 2, List.of(target.getId()), "Charge", "Charge", 1,
                "Effect", "Remove counters", true));
        counters.review(request.id(), new CounterActionService.Review(game.getSlotKey(), request.version(), true, ""));
        GameAction action = actions.findById(request.id()).orElseThrow();
        accessRecords.revoke(action.getLeaseId());
        assertThat(action.getState()).isEqualTo(GameAction.State.DISMISSED);
        assertThat(action.getResolutionReason()).contains("no counters were removed");
        assertThatThrownBy(() -> counters.useLease(2, action.getLeaseId())).isInstanceOf(ResponseStatusException.class);
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(2));
    }

    @Test
    void mandatoryRemovalIsInformationalEvenWhenNoMatchingCounterExists() {
        GameSession game = game("counter-remove-info", true);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        target.getCounters().add(new GameCardCounter(target, "Other", "Oil", 2));
        entityManager.flush();
        CounterActionService.View result = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Other", "Shield", 1, false, true, 2));
        assertThat(messages.findById(result.messageId()).orElseThrow().isResponseRequired()).isFalse();
        assertThat(result.result()).contains("#" + target.getId() + ": 0");
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getName()).isEqualTo("Oil"));
    }

    @Test
    void aiRecipientCanAcceptOrDeclineRemoval() {
        GameSession game = game("counter-remove-ai-choice", false);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        target.getCounters().add(new GameCardCounter(target, "Charge", "Charge", 2));
        entityManager.flush();
        CounterActionService.View offer = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Charge", "Charge", 1, true, true, 2));
        ai.process(2, """
                {"message":"Decline","actions":[{"type":"COUNTER_CHOICE","data":{"actionId":%d,"version":%d,"accept":false}}]}
                """.formatted(offer.id(), offer.version()));
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(2));
        CounterActionService.View next = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(target.getId()), "Charge", "Charge", 1, true, true, 2));
        ai.process(2, """
                {"message":"Accept","actions":[{"type":"COUNTER_CHOICE","data":{"actionId":%d,"version":%d,"accept":true}}]}
                """.formatted(next.id(), next.version()));
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(1));
    }

    @Test
    void legacyStackRemovalCannotBypassSharedActions() {
        GameSession game = game("counter-remove-legacy", true);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        target.setToken(true);
        target.getCounters().add(new GameCardCounter(target, "Charge", "Charge", 2));
        entityManager.flush();
        assertThatThrownBy(() -> battlefield.actOnStack(game.getSlotKey(), new StackActionRequest(target.getId(), 1,
                "REMOVE_COUNTER", false, "Charge", "Charge", 1, null)))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(target.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(2));
    }

    @Test
    void humanRevisesTheSameActionAfterTryAgain() {
        GameSession game = game("counter-retry-human", true);
        GameCardInstance own = game.getPlayerById(1).getBattlefield().getFirst();
        GameCardInstance other = game.getPlayerById(2).getBattlefield().getFirst();
        CounterActionService.View request = counters.request(new CounterActionService.Request(game.getSlotKey(),
                game.getVersion(), 1, List.of(other.getId()), "Charge", "Charge", 3, "Effect", "Add counters"));
        assertThatThrownBy(() -> counters.review(request.id(),
                new CounterActionService.Review(game.getSlotKey(), request.version(), false, " ", true)))
                .isInstanceOf(ResponseStatusException.class);
        counters.review(request.id(),
                new CounterActionService.Review(game.getSlotKey(), request.version(), false, "Wrong card", true));
        CounterActionService.View returned = counters.pending(game.getSlotKey(), 1).getFirst();
        assertThat(returned.state()).isEqualTo("TRY_AGAIN");
        assertThat(returned.result()).isEqualTo("Wrong card");
        assertThat(other.getCounters()).isEmpty();
        assertThatThrownBy(() -> counters.revise(request.id(), new CounterActionService.Revision(game.getSlotKey(),
                game.getVersion(), 2, returned.version(), List.of(own.getId()), "Charge", "Charge", 1, "Fixed")))
                .isInstanceOf(ResponseStatusException.class);

        CounterActionService.View revised = counters.revise(request.id(), new CounterActionService.Revision(
                game.getSlotKey(), game.getVersion(), 1, returned.version(), List.of(own.getId()),
                "Charge", "Charge", 1, "Fixed"));
        assertThat(revised.id()).isEqualTo(request.id());
        assertThat(revised.seat()).isEqualTo(1);
        assertThat(counters.reviews(game.getSlotKey())).singleElement()
                .satisfies(review -> assertThat(review.reason()).isEqualTo("Fixed"));
        counters.review(revised.id(),
                new CounterActionService.Review(game.getSlotKey(), revised.version(), true, ""));
        assertThat(own.getCounters()).singleElement().satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(1));
        assertThat(other.getCounters()).isEmpty();
        assertThat(leases.count()).isEqualTo(1);
        assertThat(actions.count()).isEqualTo(1);
    }

    @Test
    void aiRevisesAfterTryAgainAndAnAdministratorCanStillDismiss() {
        GameSession game = game("counter-retry-ai", false);
        GameCardInstance target = game.getPlayerById(2).getBattlefield().getFirst();
        ai.process(2, """
                {"message":"Counters","actions":[{"type":"ADD_COUNTERS","data":{"cardIds":[%d],
                "counterType":"Charge","amount":3,"reasoning":"Add"}}]}
                """.formatted(target.getId()));
        CounterActionService.View request = counters.reviews(game.getSlotKey()).getFirst().action();
        counters.review(request.id(),
                new CounterActionService.Review(game.getSlotKey(), request.version(), false, "Only one", true));
        ai.process(2, """
                {"message":"Fixed","actions":[{"type":"COUNTER_REVISE","data":{"actionId":%d,"cardIds":[%d],
                "counterType":"Charge","amount":1,"reasoning":"Only one"}}]}
                """.formatted(request.id(), target.getId()));
        CounterActionService.View revised = counters.reviews(game.getSlotKey()).getFirst().action();
        assertThat(revised.state()).isEqualTo("PROPOSED");
        assertThat(revised.amount()).isEqualTo(1);

        counters.review(revised.id(),
                new CounterActionService.Review(game.getSlotKey(), revised.version(), false, "Again", true));
        CounterActionService.View returned = counters.reviews(game.getSlotKey()).getFirst().action();
        counters.review(returned.id(),
                new CounterActionService.Review(game.getSlotKey(), returned.version(), false, "No"));
        assertThat(actions.findById(request.id()).orElseThrow().getState()).isEqualTo(GameAction.State.DISMISSED);
        assertThat(counters.reviews(game.getSlotKey())).isEmpty();
        assertThat(target.getCounters()).isEmpty();
        assertThat(leases.count()).isZero();
    }

    @Test
    void tokenStackQuantitiesAreSavedAndShownInMessages() {
        GameSession game = game("counter-stacks", true);
        PlayerGameState player = game.getPlayerById(1);
        List<GameCardInstance> soldiers = java.util.stream.IntStream.range(0, 5).mapToObj(index -> {
            GameCardInstance token = card(player, "Soldier");
            token.setToken(true);
            return token;
        }).toList();
        entityManager.flush();
        CounterActionService.View result = counters.start(new CounterActionService.Start(game.getSlotKey(),
                game.getVersion(), List.of(soldiers.get(0).getId(), soldiers.get(1).getId()),
                "Charge", "Charge", 1, false));
        assertThat(result.stacks()).containsExactly(new CounterActionService.Stack("Soldier", 2, 5));
        assertThat(messages.findById(result.messageId()).orElseThrow().getText())
                .endsWith("Token stacks: 2 of 5 Soldier tokens.");
        assertThat(actions.findById(result.id()).orElseThrow().getCounterStacks()).contains("\"total\":5");
    }

    @Test
    void onlyALoggedInAdministratorMayAddCountersThroughTheStackEndpoint() {
        GameSession game = game("counter-stack-endpoint", true);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        target.setToken(true);
        entityManager.flush();
        assertThatThrownBy(() -> gameController.actOnStack(game.getSlotKey(), new StackActionRequest(target.getId(), 1,
                "add_counter", false, "Charge", "Charge", 1, null)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode().value()).isEqualTo(403));
        assertThat(target.getCounters()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void savedGamesKeepPendingCounterRequestsWorkingForTheAi(boolean autoSave) {
        GameSession game = game("counter-save", false);
        seatFourPlayers(game);
        GameCardInstance target = game.getPlayerById(2).getBattlefield().getFirst();
        for (int amount = 1; amount <= 2; amount++) {
            ai.process(2, """
                    {"message":"Counters","actions":[{"type":"ADD_COUNTERS","data":{"cardIds":[%d],
                    "counterType":"Charge","amount":%d,"reasoning":"Add"}}]}
                    """.formatted(target.getId(), amount));
            entityManager.flush();
            // Stands in for the 15 seconds the AI would have to wait between requests.
            entityManager.createQuery("update GameMessage m set m.rateCounted = false").executeUpdate();
        }
        List<CounterActionService.AdminView> open = counters.reviews(game.getSlotKey());
        CounterActionService.View leased = open.get(0).action();
        counters.review(leased.id(),
                new CounterActionService.Review(game.getSlotKey(), leased.version(), true, ""));
        CounterActionService.View returned = open.get(1).action();
        counters.review(returned.id(),
                new CounterActionService.Review(game.getSlotKey(), returned.version(), false, "Less", true));
        entityManager.flush();

        GameStateDto saved = autoSave
                ? gameStates.load(autoSaveCopier.restore(autoSaveCopier.copy(game.getId()).targetSlot()))
                : gameStates.createSave("Counter save", gameStates.load(game.getSlotKey()));
        entityManager.flush();
        entityManager.clear();

        GameSession copy = games.findBySlotKey(saved.slotKey()).orElseThrow();
        List<GameAction> copied = actions.findByGameSessionIdOrderByIdAsc(copy.getId());
        assertThat(copied).extracting(GameAction::getState)
                .containsExactly(GameAction.State.LEASED, GameAction.State.TRY_AGAIN);
        GameCardInstance copiedTarget = copy.getPlayerById(2).getBattlefield().getFirst();
        assertThat(copied).extracting(GameAction::getCounterTargetIds)
                .containsOnly(String.valueOf(copiedTarget.getId()));
        assertThat(messages.findById(copied.get(0).getResponseMessageId()).orElseThrow().getText())
                .contains("leaseId " + copied.get(0).getLeaseId() + ".");
        assertThat(messages.findById(copied.get(1).getResponseMessageId()).orElseThrow().getText())
                .contains("actionId " + copied.get(1).getId() + " ", "cards " + copiedTarget.getId() + ".");

        counters.useLease(2, copied.get(0).getLeaseId());
        assertThat(copiedTarget.getCounters()).singleElement()
                .satisfies(counter -> assertThat(counter.getAmount()).isEqualTo(1));
        ai.process(2, """
                {"message":"Fixed","actions":[{"type":"COUNTER_REVISE","data":{"actionId":%d,"cardIds":[%d],
                "counterType":"Charge","amount":1,"reasoning":"Less"}}]}
                """.formatted(copied.get(1).getId(), copiedTarget.getId()));
        CounterActionService.View revised = counters.reviews(saved.slotKey()).getFirst().action();
        counters.review(revised.id(),
                new CounterActionService.Review(saved.slotKey(), revised.version(), true, ""));
        assertThat(actions.findById(revised.id()).orElseThrow().getState()).isEqualTo(GameAction.State.LEASED);
    }

    @Test
    void savingToLatestReplacesItsEarlierPendingCounterRequests() {
        GameSession game = game("counter-latest", true);
        seatFourPlayers(game);
        GameCardInstance target = game.getPlayerById(1).getBattlefield().getFirst();
        counters.request(new CounterActionService.Request(game.getSlotKey(), game.getVersion(), 1,
                List.of(target.getId()), "Charge", "Charge", 1, "Effect", "Add"));
        entityManager.flush();

        gameStates.saveLatest(gameStates.load(game.getSlotKey()));
        entityManager.flush();
        gameStates.saveLatest(gameStates.load(game.getSlotKey()));
        entityManager.flush();

        GameSession latest = games.findBySlotKey(PlayerService.LAST_SAVED_SLOT).orElseThrow();
        assertThat(actions.findByGameSessionIdOrderByIdAsc(latest.getId())).hasSize(1);
        assertThat(requests.findByGameSessionIdOrderByCreatedAtDesc(latest.getId())).hasSize(1);
        assertThat(requests.count()).isEqualTo(2);
    }

    private GameSession game(String slot, boolean secondHuman) {
        seats.setHuman(1, true);
        seats.setHuman(2, secondHuman);
        GameSession game = new GameSession();
        game.setSlotKey(slot);
        for (int seat = 1; seat <= 2; seat++) {
            Player player = new Player();
            player.setName("Player " + seat);
            PlayerGameState state = new PlayerGameState();
            state.setGameSession(game);
            state.setPlayer(player);
            state.setPlayerId(seat);
            state.setDisplayName("Player " + seat);
            state.setHumanPlayer(seat == 1 || secondHuman);
            game.getPlayers().add(state);
        }
        game = games.saveAndFlush(game);
        card(game.getPlayerById(1), "First permanent");
        card(game.getPlayerById(2), "Second permanent");
        entityManager.flush();
        activeGames.activate(game);
        entityManager.flush();
        return game;
    }

    /** Named saves require a complete Commander table. */
    private void seatFourPlayers(GameSession game) {
        for (int seat = 3; seat <= 4; seat++) {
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

    private GameCardInstance card(PlayerGameState player, String name) {
        GameCardInstance card = new GameCardInstance();
        card.setOwner(player);
        card.setName(name);
        entityManager.persist(card);
        player.getBattlefield().add(card);
        return card;
    }
}
