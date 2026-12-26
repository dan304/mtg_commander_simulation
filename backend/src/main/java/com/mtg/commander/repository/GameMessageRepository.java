package com.mtg.commander.repository;

import com.mtg.commander.model.GameMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface GameMessageRepository extends JpaRepository<GameMessage, Long> {
    Optional<GameMessage> findByIdAndGameSessionId(Long id, Long gameSessionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select message from GameMessage message where message.id = :id and message.gameSessionId = :sessionId")
    Optional<GameMessage> findForUpdate(@Param("id") Long id, @Param("sessionId") Long sessionId);

    List<GameMessage> findByAiResponseStatus(GameMessage.AiResponseStatus status);

    List<GameMessage> findByGameSessionIdOrderByIdAsc(Long gameSessionId);

    Optional<GameMessage> findFirstByGameSessionIdAndParentIdAndSenderOrderByIdDesc(
            Long gameSessionId, Long parentId, GameMessage.Participant sender);

    @Query("select message from GameMessage message where message.gameSessionId = :sessionId "
            + "and (message.sender = :player or message.recipient = :player) "
            + "and message.status in :statuses and message.id <> :excludedId "
            + "order by message.sentAt desc, message.id desc")
    List<GameMessage> findRecentConversation(@Param("sessionId") Long sessionId,
                                             @Param("player") GameMessage.Participant player,
                                             @Param("statuses") List<GameMessage.Status> statuses,
                                             @Param("excludedId") Long excludedId,
                                             Pageable pageable);

    long countBySenderAndRateCountedTrueAndSentAtAfter(GameMessage.Participant sender, Instant sentAt);

    Optional<GameMessage> findFirstBySenderAndRateCountedTrueOrderBySentAtDescIdDesc(
            GameMessage.Participant sender);

    @Modifying
    @Query("delete from GameMessage message where message.gameSessionId = :sessionId")
    void deleteForSession(@Param("sessionId") Long sessionId);
}
