package com.mtg.commander.service;

import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class DecisionCopyService {
    private static final List<String> ACTIVE = List.of(DecisionQueueItem.STATUS_PENDING,
            DecisionQueueItem.STATUS_WAITING);
    private final DecisionQueueRepository decisions;
    private final AiAdminQueueItemRepository queue;

    public DecisionCopyService(DecisionQueueRepository decisions, AiAdminQueueItemRepository queue) {
        this.decisions = decisions;
        this.queue = queue;
    }

    public void validate(GameSession session) {
        if (session != null) {
            for (DecisionQueueItem decision : pending(session)) {
                delivery(decision);
            }
        }
    }

    public void clear(GameSession source, GameSession target) {
        if (sameSession(source, target)) {
            return;
        }
        List<DecisionQueueItem> previous = pending(target);
        for (DecisionQueueItem decision : previous) {
            delivery(decision);
        }
        decisions.deleteAll(previous);
        decisions.flush();
        for (DecisionQueueItem decision : previous) {
            if (decision.getMessageQueueItemId() != null) {
                queue.findByIdAndGameSessionId(decision.getMessageQueueItemId(), target.getId())
                        .ifPresent(queue::delete);
            }
        }
        queue.flush();
    }

    public void copy(GameSession source, GameSession target) {
        if (source == null || source.isDefaultTemplate() || sameSession(source, target)) {
            return;
        }
        for (DecisionQueueItem original : pending(source)) {
            AiAdminQueueItem oldMessage = delivery(original);
            DecisionQueueItem copy = new DecisionQueueItem();
            copy.setGameSessionId(target.getId());
            copy.setPlayerSeat(original.getPlayerSeat());
            copy.setDecisionType(original.getDecisionType());
            copy.setDecisionReason(original.getDecisionReason());
            copy.setCreatedAt(original.getCreatedAt());
            copy.setExpiresAt(original.getExpiresAt());
            copy.setChoiceOptions(original.getChoiceOptions());
            if (oldMessage != null && "DECISION".equals(oldMessage.getKind())) {
                AiAdminQueueItem newMessage = new AiAdminQueueItem();
                newMessage.setGameSessionId(target.getId());
                newMessage.setSenderSeat(oldMessage.getSenderSeat());
                newMessage.setKind(oldMessage.getKind());
                newMessage.setAdminMessage(oldMessage.getAdminMessage());
                newMessage.setStatus(AiAdminQueueItem.STATUS_PENDING);
                newMessage.setCreatedAt(oldMessage.getCreatedAt());
                copy.setMessageQueueItemId(queue.save(newMessage).getId());
                copy.setStatus(DecisionQueueItem.STATUS_WAITING);
            } else {
                copy.setStatus(DecisionQueueItem.STATUS_PENDING);
            }
            decisions.save(copy);
        }
    }

    private List<DecisionQueueItem> pending(GameSession session) {
        return decisions.findByGameSessionIdAndStatusInOrderByIdAsc(session.getId(), ACTIVE);
    }

    private AiAdminQueueItem delivery(DecisionQueueItem decision) {
        if (decision.getActionPayload() != null || decision.isStructuredResponse()
                || !(DecisionQueueItem.TYPE_ADMIN_REQUEST.equals(decision.getDecisionType())
                    || DecisionQueueItem.TYPE_CHOICE.equals(decision.getDecisionType()))) {
            throw conflict();
        }
        if (DecisionQueueItem.STATUS_PENDING.equals(decision.getStatus())
                && decision.getMessageQueueItemId() == null) {
            return null;
        }
        if (!DecisionQueueItem.STATUS_WAITING.equals(decision.getStatus())
                || decision.getMessageQueueItemId() == null) {
            throw conflict();
        }
        AiAdminQueueItem message = queue.findByIdAndGameSessionId(
                decision.getMessageQueueItemId(), decision.getGameSessionId()).orElseThrow(DecisionCopyService::conflict);
        if (!AiAdminQueueItem.STATUS_PENDING.equals(message.getStatus())
                || message.getSenderSeat() != decision.getPlayerSeat() || message.getAccessRequestId() != null
                || message.getDecision() != null || message.isHumanDirectMessage()
                || !("DECISION".equals(message.getKind()) || "MOVE".equals(message.getKind()))) {
            throw conflict();
        }
        return message;
    }

    private static boolean sameSession(GameSession source, GameSession target) {
        return source != null && Objects.equals(source.getId(), target.getId());
    }

    private static ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT,
                "This pending decision cannot yet be copied safely. Resolve it before copying the game.");
    }
}
