package com.mtg.commander.webapp;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.dto.OrchestratorDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AiActionCallService;
import com.mtg.commander.service.ChoiceDecisions;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ai/v1/me/decisions")
public class HumanDecisionController {
    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final DecisionQueueRepository decisions;
    private final AiAdminQueueItemRepository messages;
    private final AiActionCallService actionCalls;
    private final EntityManager entityManager;

    public HumanDecisionController(ActiveGameService activeGames, PlayerSeatService seats,
                                   DecisionQueueRepository decisions, AiAdminQueueItemRepository messages,
                                   AiActionCallService actionCalls, EntityManager entityManager) {
        this.activeGames = activeGames;
        this.seats = seats;
        this.decisions = decisions;
        this.messages = messages;
        this.actionCalls = actionCalls;
        this.entityManager = entityManager;
    }

    @GetMapping("/pending")
    public List<OrchestratorDtos.DecisionView> pending(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey) {
        int seat = requireHumanSeat(apiKey);
        return pendingForSeat(seat);
    }

    @Transactional(readOnly = true)
    public List<OrchestratorDtos.DecisionView> pendingForSeat(int seat) {
        return pendingForSeat(seat, null);
    }

    @Transactional(readOnly = true)
    public List<OrchestratorDtos.DecisionView> pendingForSeat(int seat, String expectedSlot) {
        GameSession game = activeGames.getActiveGame();
        if (expectedSlot != null && !game.getSlotKey().equals(expectedSlot)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        return decisions.findByGameSessionIdAndPlayerSeatAndStatusInOrderByCreatedAtAscIdAsc(
                        game.getId(), seat, List.of(DecisionQueueItem.STATUS_PENDING,
                                DecisionQueueItem.STATUS_WAITING))
                .stream()
                .map(item -> new OrchestratorDtos.DecisionView(item.getId(), item.getGameSessionId(),
                        item.getPlayerSeat(), item.getDecisionType(), item.getDecisionReason(),
                        item.getStatus(), item.getCreatedAt(), item.getExpiresAt(),
                        item.getMessageQueueItemId(), item.getActionPayload() != null,
                        item.isStructuredResponse(), ChoiceDecisions.fromJson(item.getChoiceOptions())))
                .toList();
    }

    @PostMapping("/{decisionId}/respond")
    @Transactional
    public void respond(@RequestHeader(value = "X-Api-Key", required = false) String apiKey,
                        @PathVariable long decisionId,
                        @RequestBody(required = false) OrchestratorDtos.HumanDecisionResponse body) {
        int seat = requireHumanSeat(apiKey);
        GameSession game = activeGames.getActiveGame();
        if (body == null || body.slotKey() == null || !game.getSlotKey().equals(body.slotKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        if (body.choice() == null || body.choice().isBlank() || body.choice().length() > 255
                || (body.reasoning() != null && body.reasoning().length() > 4000)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A choice of at most 255 characters and optional reasoning are required.");
        }
        DecisionQueueItem decision = decisions.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Decision not found in the active game."));
        if (decision.getPlayerSeat() != seat) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This decision belongs to another player seat.");
        }
        if (!DecisionQueueItem.STATUS_WAITING.equals(decision.getStatus())
                || decision.getMessageQueueItemId() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This decision is not awaiting a human response.");
        }
        AiAdminQueueItem message = messages.findById(decision.getMessageQueueItemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "The decision message is missing."));
        if (!AiAdminQueueItem.STATUS_PENDING.equals(message.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This decision has already been answered.");
        }
        message.setDecision(new AiAdminQueueDtos.Decision(body.choice().trim(),
                body.reasoning() == null ? "" : body.reasoning().trim()));
        message.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
    }

    @Transactional
    public void respondStructured(int seat, long decisionId, String slotKey, String response) {
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        if (!game.isActiveGame() || slotKey == null || !game.getSlotKey().equals(slotKey)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        if (response == null || response.isBlank() || response.length() > 30000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A structured response is required.");
        }
        DecisionQueueItem decision = decisions.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Decision not found in the active game."));
        if (decision.getPlayerSeat() != seat) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This decision belongs to another player seat.");
        }
        if (!DecisionQueueItem.STATUS_WAITING.equals(decision.getStatus())
                || decision.getMessageQueueItemId() == null || decision.getActionPayload() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This decision is not awaiting a human response.");
        }
        AiAdminQueueItem message = messages.findById(decision.getMessageQueueItemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "The decision message is missing."));
        if (!AiAdminQueueItem.STATUS_PENDING.equals(message.getStatus())
                || !game.getId().equals(message.getGameSessionId()) || message.getSenderSeat() != seat
                || !"DECISION".equals(message.getKind())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This decision has already been answered.");
        }
        if (!response.trim().startsWith("{")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A structured JSON response is required.");
        }
        List<OrchestratorDtos.ChoiceOption> options = DecisionQueueItem.TYPE_CHOICE.equals(decision.getDecisionType())
                ? ChoiceDecisions.fromJson(decision.getChoiceOptions()) : List.of();
        if (DecisionQueueItem.TYPE_CHOICE.equals(decision.getDecisionType()) && options.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The decision has no choice options.");
        }
        AiActionCallService.ProcessedResponse processed = actionCalls.process(seat, response, options);
        decision.setStructuredResponse(processed.structured());
        message.setMove(new AiAdminQueueDtos.Move(List.of(), processed.text()));
        message.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
    }

    private int requireHumanSeat(String apiKey) {
        int seat = seats.findSeatByApiKey(apiKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "A valid X-Api-Key header is required."));
        boolean human = seats.listSeats().stream()
                .anyMatch(entry -> entry.seat() == seat && entry.human());
        if (!human) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The submitting seat is not human-controlled.");
        }
        return seat;
    }
}
