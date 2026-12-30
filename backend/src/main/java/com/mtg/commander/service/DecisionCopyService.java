package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class DecisionCopyService {
    private static final List<String> ACTIVE = List.of(DecisionQueueItem.STATUS_PENDING,
            DecisionQueueItem.STATUS_WAITING);
    private final DecisionQueueRepository decisions;
    private final AiAdminQueueItemRepository queue;
    private final ObjectMapper mapper;

    public DecisionCopyService(DecisionQueueRepository decisions, AiAdminQueueItemRepository queue,
            ObjectMapper mapper) {
        this.decisions = decisions;
        this.queue = queue;
        this.mapper = mapper;
    }

    public void validate(GameSession session) {
        if (session != null) {
            for (DecisionQueueItem decision : pending(session)) {
                delivery(decision);
            }
        }
    }

    /** Queue messages that belong to pending decisions and are copied together with them. */
    Set<Long> deliveryMessageIds(GameSession session) {
        return pending(session).stream().map(DecisionQueueItem::getMessageQueueItemId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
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

    public void copy(GameSession source, GameSession target, Map<Long, Long> cardIds) {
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
            ObjectNode payload = humanPayload(original);
            if (payload != null) {
                HumanInteractionService.Request request = request(payload, original);
                boolean complete = Stream.of(request.libraryIds(), request.handIds(), request.keepOnTop(),
                        request.toGraveyard(), request.newHandIds(), request.newLibraryIds())
                        .filter(Objects::nonNull).flatMap(List::stream).allMatch(cardIds::containsKey);
                if (!complete || !Objects.equals(request.gameVersion(), source.getVersion())
                        || source.getTurnNumber() != target.getTurnNumber()
                        || !Objects.equals(source.getCurrentPhase(), target.getCurrentPhase())
                        || (source.getCurrentPlayer() != null && (target.getCurrentPlayer() == null
                            || source.getCurrentPlayer().getPlayerId() != target.getCurrentPlayer().getPlayerId()))) {
                    payload.put("requiresResubmission", true);
                }
                // Unresolvable IDs remain historical data, guarded against execution by requiresResubmission.
                payload.set("request", mapper.valueToTree(new HumanInteractionService.Request(
                        target.getSlotKey(), target.getVersion(), request.seat(), request.action(),
                        request.amount(), request.commanderSourceSeat(),
                        complete ? remap(request.libraryIds(), cardIds) : request.libraryIds(),
                        complete ? remap(request.handIds(), cardIds) : request.handIds(),
                        complete ? remap(request.keepOnTop(), cardIds) : request.keepOnTop(),
                        complete ? remap(request.toGraveyard(), cardIds) : request.toGraveyard(),
                        complete ? remap(request.newHandIds(), cardIds) : request.newHandIds(),
                        complete ? remap(request.newLibraryIds(), cardIds) : request.newLibraryIds())));
                copy.setActionPayload(payload.toString());
            }
            ObjectNode cast = commanderCastPayload(original);
            if (cast != null) {
                Long mapped = cardIds.get(cast.path("cardInstanceId").longValue());
                if (mapped == null) {
                    cast.put("requiresResubmission", true);
                } else {
                    cast.put("cardInstanceId", mapped);
                }
                copy.setActionPayload(cast.toString());
            }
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
        boolean human = humanPayload(decision) != null;
        boolean commanderCast = commanderCastPayload(decision) != null;
        if ((!human && !commanderCast && decision.getActionPayload() != null) || decision.isStructuredResponse()
                || !(human || commanderCast || DecisionQueueItem.TYPE_ADMIN_REQUEST.equals(decision.getDecisionType())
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

    public void rebaseHumanInteractions(GameSession session, GameStateDto previousState, GameStateDto savedState) {
        if (previousState.turnNumber() == savedState.turnNumber()
                && Objects.equals(previousState.currentPhase(), savedState.currentPhase())
                && (previousState.currentPlayerId() == null
                    || Objects.equals(previousState.currentPlayerId(), savedState.currentPlayerId()))
                && Objects.equals(previousState.players(), savedState.players())
                && Objects.equals(previousState.rules(), savedState.rules())) {
            rebaseHumanInteractions(session, previousState.version());
        }
    }

    public void rebaseHumanInteractions(GameSession session, long previousVersion) {
        for (DecisionQueueItem decision : decisions.findByGameSessionIdAndStatusInAndActionPayloadContainingOrderByIdAsc(
                session.getId(), ACTIVE, "\"HUMAN_INTERACTION\"")) {
            ObjectNode payload = humanPayload(decision);
            if (payload == null || payload.path("requiresResubmission").asBoolean()) {
                continue;
            }
            HumanInteractionService.Request request = request(payload, decision);
            if (Objects.equals(request.slotKey(), session.getSlotKey())
                    && Objects.equals(request.gameVersion(), previousVersion)) {
                ObjectNode storedRequest = (ObjectNode) payload.required("request");
                storedRequest.put("gameVersion", session.getVersion());
                decision.setActionPayload(payload.toString());
            }
        }
    }

    private ObjectNode humanPayload(DecisionQueueItem decision) {
        ObjectNode payload = actionPayload(decision, "HUMAN_INTERACTION");
        if (payload != null) {
            request(payload, decision);
        }
        return payload;
    }

    private ObjectNode commanderCastPayload(DecisionQueueItem decision) {
        ObjectNode payload = actionPayload(decision, "CAST_SPELL");
        return payload != null && List.of("COMMAND_ZONE", "HAND").contains(payload.path("sourceZone").asText())
                && payload.path("cardInstanceId").canConvertToLong() && payload.path("cardInstanceId").asLong() > 0
                && payload.path("targetPermanentId").asText().isEmpty() ? payload : null;
    }

    private ObjectNode actionPayload(DecisionQueueItem decision, String action) {
        if (decision.getActionPayload() == null) {
            return null;
        }
        try {
            JsonNode payload = mapper.readTree(decision.getActionPayload());
            if (payload instanceof ObjectNode object && action.equals(object.path("action").asText())) {
                return object;
            }
            return null;
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not read the stored action proposal.", exception);
        }
    }

    private HumanInteractionService.Request request(ObjectNode payload, DecisionQueueItem decision) {
        if (!payload.path("request").isObject()) {
            throw new IllegalStateException("The stored human interaction request is missing.");
        }
        try {
            HumanInteractionService.Request request = mapper.treeToValue(payload.required("request"),
                    HumanInteractionService.Request.class);
            if (request.slotKey() == null || request.gameVersion() == null || request.action() == null
                    || request.seat() == null || request.seat() != decision.getPlayerSeat()) {
                throw new IllegalStateException("The stored human interaction request is invalid.");
            }
            return request;
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not read the stored human interaction request.", exception);
        }
    }

    private static List<Long> remap(List<Long> ids, Map<Long, Long> cardIds) {
        return ids == null ? null : ids.stream().map(cardIds::get).toList();
    }

    private static boolean sameSession(GameSession source, GameSession target) {
        return source != null && Objects.equals(source.getId(), target.getId());
    }

    private static ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT,
                "This pending decision cannot yet be copied safely. Resolve it before copying the game.");
    }
}
