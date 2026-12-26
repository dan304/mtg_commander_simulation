package com.mtg.commander.service;

import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameSessionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

@Service
public class ActiveSessionEvents {
    public record State(String interactionKey, String slotKey, Long gameVersion) {
        public State(String interactionKey, String slotKey) {
            this(interactionKey, slotKey, null);
        }
    }
    private record Changed() {}
    private final GameSessionRepository games;
    private final ApplicationEventPublisher publisher;
    private final TransactionTemplate reads;
    private final Set<Consumer<State>> listeners = new HashSet<>();

    public ActiveSessionEvents(GameSessionRepository games, ApplicationEventPublisher publisher,
            TransactionTemplate transactions) {
        this.games = games;
        this.publisher = publisher;
        this.reads = new TransactionTemplate(transactions.getTransactionManager());
        this.reads.setReadOnly(true);
        this.reads.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public static String key(GameSession game) {
        return game.getId() + ":" + game.getInteractionRevision();
    }

    public void changed() {
        publisher.publishEvent(new Changed());
    }

    public synchronized void subscribe(Consumer<State> listener) {
        listeners.add(listener);
        listener.accept(current());
    }

    public synchronized void unsubscribe(Consumer<State> listener) {
        listeners.remove(listener);
    }

    private State current() {
        return reads.execute(status -> games.findByActiveGameTrue()
                .filter(game -> !game.isDefaultTemplate())
                .map(game -> new State(key(game), game.getSlotKey(), game.getVersion())).orElse(new State(null, null)));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void committed(Changed event) {
        heartbeat();
    }

    @Scheduled(fixedDelay = 25000)
    public synchronized void heartbeat() {
        if (listeners.isEmpty()) {
            return;
        }
        State state = current();
        for (Consumer<State> listener : Set.copyOf(listeners)) {
            listener.accept(state);
        }
    }
}
