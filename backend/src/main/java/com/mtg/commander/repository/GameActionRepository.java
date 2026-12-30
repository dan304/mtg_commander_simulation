package com.mtg.commander.repository;

import com.mtg.commander.model.GameAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface GameActionRepository extends JpaRepository<GameAction, Long> {
    Optional<GameAction> findFirstByGameSessionIdAndCounterRequestIdOrderByIdAsc(Long gameSessionId, Long counterRequestId);
    List<GameAction.State> ACTIVE_STATES = List.of(GameAction.State.LEASED,
            GameAction.State.RESPONDED, GameAction.State.TRY_AGAIN);

    List<GameAction> findByGameSessionIdOrderByIdAsc(Long gameSessionId);

    Optional<GameAction> findFirstByGameSessionIdAndSearchRequestIdOrderByIdAsc(Long gameSessionId, Long requestId);

    Optional<GameAction> findFirstByGameSessionIdAndLifeRequestIdOrderByIdAsc(Long gameSessionId, Long requestId);

    Optional<GameAction> findByGameSessionIdAndLeaseIdAndLeaseUse(Long gameSessionId, Long leaseId, Integer leaseUse);

    List<GameAction> findByGameSessionIdAndPlayerSeatAndTypeAndStateInOrderByIdAsc(
            Long gameSessionId, int seat, GameAction.Type type, List<GameAction.State> states);

    boolean existsByGameSessionIdAndPlayerSeatAndTypeAndStateIn(
            Long gameSessionId, int seat, GameAction.Type type, List<GameAction.State> states);

    Optional<GameAction> findByIdAndGameSessionIdAndPlayerSeatAndTypeAndStateIn(
            Long id, Long gameSessionId, int seat, GameAction.Type type, List<GameAction.State> states);

    default List<GameAction> pendingScries(Long gameSessionId, int seat) {
        return findAvailableScries(
                gameSessionId, seat, GameAction.Type.SCRY, ACTIVE_STATES);
    }

    default boolean hasPendingScry(Long gameSessionId, int seat) {
        return !pendingScries(gameSessionId, seat).isEmpty();
    }

    default boolean hasPendingLibraryAction(Long gameSessionId, int seat) {
        return hasPendingScry(gameSessionId, seat)
                || !pendingLibraryActions(gameSessionId, seat, GameAction.Type.SURVEIL).isEmpty()
                || !pendingLibraryActions(gameSessionId, seat, GameAction.Type.SEARCH_IN_DECK).isEmpty()
                || hasPendingDraw(gameSessionId, seat);
    }

    default List<GameAction> pendingLibraryActions(Long gameSessionId, int seat, GameAction.Type type) {
        return findAvailableScries(gameSessionId, seat, type, ACTIVE_STATES);
    }

    default Optional<GameAction> pendingLibraryAction(Long id, Long gameSessionId, int seat, GameAction.Type type) {
        return findByIdAndGameSessionIdAndPlayerSeatAndTypeAndStateIn(id, gameSessionId, seat, type, ACTIVE_STATES);
    }

    default Optional<GameAction> pendingScry(Long id, Long gameSessionId, int seat) {
        return findByIdAndGameSessionIdAndPlayerSeatAndTypeAndStateIn(
                id, gameSessionId, seat, GameAction.Type.SCRY, ACTIVE_STATES);
    }

    default List<GameAction> pendingDraws(Long gameSessionId, int seat) {
        return findByGameSessionIdAndPlayerSeatAndTypeAndStateInOrderByIdAsc(
                gameSessionId, seat, GameAction.Type.DRAW, List.of(GameAction.State.LEASED));
    }

    default List<GameAction> pendingSearches(Long gameSessionId, int seat) {
        return findByGameSessionIdAndPlayerSeatAndTypeAndStateInOrderByIdAsc(
                gameSessionId, seat, GameAction.Type.SEARCH_IN_DECK, ACTIVE_STATES);
    }

    default boolean hasPendingDraw(Long gameSessionId, int seat) {
        return !pendingDraws(gameSessionId, seat).isEmpty();
    }

    default List<GameAction> unacknowledgedDrawResults(Long gameSessionId, int seat) {
        return findUnacknowledgedDrawResults(gameSessionId, seat, GameAction.Type.DRAW, GameAction.State.COMPLETED);
    }

    @Query("select a from GameAction a where a.gameSessionId = :gameSessionId and a.playerSeat = :seat "
            + "and a.type = :type and a.state in :states and (a.leaseId is null or exists "
            + "(select l.id from AccessLease l where l.id = a.leaseId and l.gameSessionId = a.gameSessionId "
            + "and l.status = com.mtg.commander.model.AccessLeaseStatus.ACTIVE "
            + "and l.expiresAt > CURRENT_TIMESTAMP and l.usesConsumed = a.leaseUse "
            + "and l.usesConsumed < l.maxUses)) order by a.id")
    List<GameAction> findAvailableScries(Long gameSessionId, int seat, GameAction.Type type,
            List<GameAction.State> states);

    @Query("select a from GameAction a where a.gameSessionId = :gameSessionId and a.playerSeat = :seat "
            + "and a.type = :type and a.state = :state and a.drawResultAcknowledged = false order by a.id")
    List<GameAction> findUnacknowledgedDrawResults(Long gameSessionId, int seat, GameAction.Type type,
            GameAction.State state);
}
