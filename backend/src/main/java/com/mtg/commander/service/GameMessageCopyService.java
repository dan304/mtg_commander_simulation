package com.mtg.commander.service;

import com.mtg.commander.model.GameMessage;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameMessageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;

@Service
public class GameMessageCopyService {
    private final GameMessageRepository messages;

    void completeCopiedPrompt(GameSession target, long id) {
        messages.findForUpdate(id, target.getId()).orElseThrow(
                () -> new IllegalStateException("A copied commander prompt is missing."))
                .setStatus(GameMessage.Status.ANSWERED);
    }

    void rewriteCopiedText(GameSession target, long id, UnaryOperator<String> change) {
        GameMessage message = messages.findForUpdate(id, target.getId()).orElseThrow(
                () -> new IllegalStateException("A copied action prompt is missing."));
        message.setText(change.apply(message.getText()));
    }

    public GameMessageCopyService(GameMessageRepository messages) {
        this.messages = messages;
    }

    @Transactional
    public Map<Long, Long> copy(GameSession source, GameSession target) {
        if (source != null && Objects.equals(source.getId(), target.getId())) {
            return Map.of();
        }
        messages.deleteForSession(target.getId());
        if (source == null || source.isDefaultTemplate()) {
            return Map.of();
        }
        Map<Long, Long> copiedIds = new HashMap<>();
        for (GameMessage original : messages.findByGameSessionIdOrderByIdAsc(source.getId())) {
            if (original.getClass() != GameMessage.class) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "This message type cannot yet be copied into a save.");
            }
            Long parentId = original.getParentId();
            if (parentId != null && !copiedIds.containsKey(parentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "A message thread cannot be copied because its parent is missing.");
            }
            GameMessage copy = new GameMessage();
            copy.setGameSessionId(target.getId());
            copy.setText(original.getText());
            copy.setSender(original.getSender());
            copy.setRecipient(original.getRecipient());
            copy.setRecipientPlayerId(original.getRecipientPlayerId());
            copy.setSentAt(original.getSentAt());
            copy.setStatus(original.getStatus());
            copy.setParentId(parentId == null ? null : copiedIds.get(parentId));
            copy.setRateCounted(false);
            if (original.getAiResponseStatus() == GameMessage.AiResponseStatus.PENDING) {
                copy.setAiResponseStatus(GameMessage.AiResponseStatus.FAILED);
                copy.setAiResponseError("The AI response was not copied while in progress. Retry it in this save.");
            } else {
                copy.setAiResponseStatus(original.getAiResponseStatus());
                copy.setAiResponseError(original.getAiResponseError());
            }
            copy.setResponseRequired(original.isResponseRequired());
            copy.setRecipientAcknowledged(original.isRecipientAcknowledged());
            copiedIds.put(original.getId(), messages.save(copy).getId());
        }
        return copiedIds;
    }
}
