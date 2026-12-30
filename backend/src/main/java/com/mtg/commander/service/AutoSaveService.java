package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.model.AutoSaveHeartbeat;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AutoSaveHeartbeatRepository;
import com.mtg.commander.repository.GameSessionRepository;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Once a minute, copies the active game into its {@code <name>-auto} slot while a browser has auto-save switched on.
 * Failures are only written to the backend log; the next run tries again.
 */
@Service
public class AutoSaveService {
    /** Browsers report every few seconds; background tabs may be throttled to once a minute. */
    static final Duration BROWSER_TIMEOUT = Duration.ofMinutes(3);
    static final Duration BOARD_TIMEOUT = Duration.ofSeconds(150);
    private static final Logger LOG = LoggerFactory.getLogger(AutoSaveService.class);

    private final AutoSaveHeartbeatRepository heartbeats;
    private final GameSessionRepository sessions;
    private final AutoSaveSessionCopier copier;
    private final GameStateService gameStates;
    private final ObjectMapper mapper;
    private final LockingTaskExecutor locks;
    private final TransactionTemplate copyTransaction;
    private final TransactionTemplate boardTransaction;

    public AutoSaveService(AutoSaveHeartbeatRepository heartbeats, GameSessionRepository sessions,
            AutoSaveSessionCopier copier, GameStateService gameStates, ObjectMapper mapper,
            LockingTaskExecutor locks, PlatformTransactionManager transactions) {
        this.heartbeats = heartbeats;
        this.sessions = sessions;
        this.copier = copier;
        this.gameStates = gameStates;
        this.mapper = mapper;
        this.locks = locks;
        this.copyTransaction = new TransactionTemplate(transactions);
        this.copyTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        // One consistent snapshot of the source without locking out players.
        this.copyTransaction.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
        this.boardTransaction = new TransactionTemplate(transactions);
        this.boardTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Records that a browser wants auto saves; {@code board} holds its not yet saved moves, if any.
     * Only one browser at a time may do so, which makes its board the single source of truth.
     */
    @Transactional
    public void heartbeat(String client, GameStateDto board) {
        Optional<AutoSaveHeartbeat> current = heartbeats.findLocked(AutoSaveHeartbeat.SINGLETON_ID);
        if (current.filter(AutoSaveService::alive).map(AutoSaveHeartbeat::getHolder)
                .filter(holder -> !holder.equals(client)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Auto save is already on in another browser.");
        }
        AutoSaveHeartbeat heartbeat = current.orElseGet(AutoSaveHeartbeat::new);
        if (!client.equals(heartbeat.getHolder())) {
            heartbeat.setHolder(client);
            heartbeat.setBoardJson(null);
            heartbeat.setBoardAt(null);
        }
        heartbeat.setSeenAt(Instant.now());
        if (board != null) {
            try {
                heartbeat.setBoardJson(mapper.writeValueAsString(board));
                heartbeat.setBoardAt(heartbeat.getSeenAt());
            } catch (JsonProcessingException exception) {
                LOG.warn("Auto save could not store the browser board.", exception);
            }
        }
        heartbeats.save(heartbeat);
    }

    @Transactional
    public void stop(String client) {
        heartbeats.findLocked(AutoSaveHeartbeat.SINGLETON_ID)
                .filter(heartbeat -> heartbeat.getHolder() == null || heartbeat.getHolder().equals(client))
                .ifPresent(heartbeats::delete);
    }

    /** See {@link AutoSaveSessionCopier#restore}. */
    public String restore(String slot) {
        return copier.restore(slot);
    }

    /** Deletes an auto-save slot; returns false for any other slot. */
    @Transactional
    public boolean delete(String slot) {
        if (!slot.startsWith(AutoSaveSessionCopier.SLOT_PREFIX)) {
            return false;
        }
        copier.delete(sessions.findBySlotKey(slot).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Save slot not found: " + slot)).getId());
        return true;
    }

    @Scheduled(cron = "0 * * * * *")
    public void run() {
        try {
            if (browserHeartbeat().isEmpty()) {
                return;
            }
            locks.executeWithLock((Runnable) this::saveActiveGame, new LockConfiguration(Instant.now(),
                    "autoSaveActiveGame", Duration.ofMinutes(10), Duration.ofSeconds(30)));
        } catch (RuntimeException exception) {
            LOG.warn("Auto save could not run; it will be retried next minute.", exception);
        }
    }

    /** Returns the slot that was written, or empty when there is nothing to save or saving failed. */
    public Optional<String> saveActiveGame() {
        try {
            Optional<AutoSaveHeartbeat> heartbeat = browserHeartbeat();
            // An auto slot that is still running (loaded by an older version) is never written into itself.
            Optional<GameSession> active = sessions.findByActiveGameTrue()
                    .filter(game -> !game.isDefaultTemplate()
                            && !game.getSlotKey().startsWith(AutoSaveSessionCopier.SLOT_PREFIX));
            if (heartbeat.isEmpty() || active.isEmpty()) {
                return Optional.empty();
            }
            long started = System.nanoTime();
            long sourceId = active.get().getId();
            AutoSaveSessionCopier.Copy copy = copyTransaction.execute(status -> copier.copy(sourceId));
            applyBrowserBoard(heartbeat.get(), Objects.requireNonNull(copy));
            LOG.info("Auto save of game {} into slot {} took {} ms.", copy.sourceSlot(), copy.targetSlot(),
                    Duration.ofNanos(System.nanoTime() - started).toMillis());
            return Optional.of(copy.targetSlot());
        } catch (RuntimeException exception) {
            LOG.warn("Auto save failed; it will be retried next minute.", exception);
            return Optional.empty();
        }
    }

    private Optional<AutoSaveHeartbeat> browserHeartbeat() {
        return heartbeats.findById(AutoSaveHeartbeat.SINGLETON_ID).filter(AutoSaveService::alive);
    }

    private static boolean alive(AutoSaveHeartbeat heartbeat) {
        return heartbeat.getSeenAt().isAfter(Instant.now().minus(BROWSER_TIMEOUT));
    }

    /** Overlays unsaved browser moves on the auto slot. The database copy stays if this is not possible. */
    private void applyBrowserBoard(AutoSaveHeartbeat heartbeat, AutoSaveSessionCopier.Copy copy) {
        if (heartbeat.getBoardJson() == null
                || heartbeat.getBoardAt().isBefore(Instant.now().minus(BOARD_TIMEOUT))) {
            return;
        }
        try {
            JsonNode board = mapper.readTree(heartbeat.getBoardJson());
            boolean current = copy.sourceSlot().equals(board.path("slotKey").asText())
                    && copy.sourceVersion() == board.path("version").asLong(-1)
                    && (!board.hasNonNull("interactionKey") || board.path("interactionKey").asText()
                            .equals(copy.sourceId() + ":" + copy.sourceRevision()));
            if (!current) {
                return;
            }
            retarget(board, copy);
            ObjectNode root = (ObjectNode) board;
            root.put("slotKey", copy.targetSlot());
            root.remove("interactionKey");
            GameStateDto state = mapper.treeToValue(root, GameStateDto.class);
            boardTransaction.executeWithoutResult(status -> gameStates.overwriteSlot(
                    sessions.findById(copy.targetId()).orElseThrow(), state));
        } catch (JsonProcessingException | RuntimeException exception) {
            LOG.warn("Auto save kept the server state of slot {} because the unsaved browser moves "
                    + "could not be applied.", copy.targetSlot(), exception);
        }
    }

    private static void retarget(JsonNode node, AutoSaveSessionCopier.Copy copy) {
        if (node instanceof ObjectNode object && object.hasNonNull("gameInstanceId")) {
            Long id = copy.cardIds().get(object.path("gameInstanceId").asLong());
            if (id == null) {
                object.putNull("gameInstanceId");
            } else {
                object.put("gameInstanceId", id);
            }
        }
        node.forEach(child -> retarget(child, copy));
    }
}
