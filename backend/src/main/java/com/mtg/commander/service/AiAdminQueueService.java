package com.mtg.commander.service;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.AiAdminQueueReply;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.AccessRequest;
import com.mtg.commander.model.AccessRequestStatus;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.mtg.commander.repository.AiAdminQueueReplyRepository;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.AccessRequestRepository;
import com.mtg.commander.model.DecisionQueueItem;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AiAdminQueueService {
    private final ActiveGameService activeGames;
    private final PlayerSeatService seats;
    private final AiAdminQueueItemRepository items;
    private final AiAdminQueueReplyRepository replies;
    private final DecisionQueueRepository decisions;
    private final AccessRequestRepository accessRequests;
    private final Clock clock;

    public AiAdminQueueService(ActiveGameService activeGames, PlayerSeatService seats,
                               AiAdminQueueItemRepository items, AiAdminQueueReplyRepository replies,
                               DecisionQueueRepository decisions, AccessRequestRepository accessRequests, Clock clock) {
        this.activeGames = activeGames;
        this.seats = seats;
        this.items = items;
        this.replies = replies;
        this.decisions = decisions;
        this.accessRequests = accessRequests;
        this.clock = clock;
    }

    @Transactional
    public AiAdminQueueDtos.Receipt submit(int seat, AiAdminQueueDtos.Submission body) {
        if (body == null || !validText(body.slotKey(), 30)) {
            throw badRequest("A saved game slot and message are required.");
        }
        GameSession game = activeGames.getActiveGame();
        if (!game.getSlotKey().equals(body.slotKey())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The active game has changed.");
        }
        if (seats.listSeats().stream().noneMatch(entry -> entry.seat() == seat && !entry.human())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The submitting seat is not AI-controlled.");
        }
        validateSubmission(body);
        AiAdminQueueItem item = new AiAdminQueueItem();
        item.setGameSessionId(game.getId());
        item.setSenderSeat(seat);
        item.setKind(body.kind());
        item.setMove(body.move());
        item.setDecision(body.decision());
        item.setCreatedAt(clock.instant());
        return new AiAdminQueueDtos.Receipt(items.save(item).getId());
    }

    @Transactional(readOnly = true)
    public AiAdminQueueDtos.Queue list() {
        GameSession game = activeGames.getActiveGame();
        List<AiAdminQueueItem> found = items.findByGameSessionIdOrderByIdDesc(game.getId());
        Map<Long, List<AiAdminQueueReply>> byItem = found.isEmpty() ? Map.of()
                : replies.findByQueueItemIdInOrderByIdAsc(found.stream().map(AiAdminQueueItem::getId).toList())
                        .stream().collect(Collectors.groupingBy(AiAdminQueueReply::getQueueItemId));
        List<Long> requestIds = found.stream().map(AiAdminQueueItem::getAccessRequestId)
                .filter(java.util.Objects::nonNull).toList();
        Map<Long, AccessRequest> byRequest = requestIds.isEmpty() ? Map.of()
                : accessRequests.findAllById(requestIds).stream()
                .filter(request -> game.getId().equals(request.getGameSessionId()))
                .collect(Collectors.toMap(AccessRequest::getId, request -> request));
        Instant now = clock.instant();
        return new AiAdminQueueDtos.Queue(game.getSlotKey(), game.getTurnNumber(), found.stream()
                .map(item -> toItem(item, byItem.getOrDefault(item.getId(), List.of()), game.getTurnNumber(),
                        byRequest, now)).toList());
    }

    @Transactional
    public void acknowledge(long id) {
        AiAdminQueueItem item = activeItem(id);
        item.setAcknowledged(true);
    }

    @Transactional
    public void deleteAll() {
        GameSession game = activeGames.getActiveGame();
        // Delete all replies first (due to foreign key constraints)
        List<AiAdminQueueItem> itemsToDelete = items.findByGameSessionIdOrderByIdDesc(game.getId());
        if (!itemsToDelete.isEmpty()) {
            List<Long> itemIds = itemsToDelete.stream().map(AiAdminQueueItem::getId).toList();
            for (DecisionQueueItem decision : decisions.findByMessageQueueItemIdIn(itemIds)) {
                decision.setMessageQueueItemId(null);
                if (DecisionQueueItem.STATUS_WAITING.equals(decision.getStatus())) {
                    decision.setStatus(DecisionQueueItem.STATUS_PENDING);
                }
            }
            replies.deleteByQueueItemIdIn(itemIds);
        }
        // Delete all queue items
        items.deleteAll(itemsToDelete);
    }

    @Transactional
    public AiAdminQueueDtos.Reply reply(long id, AiAdminQueueDtos.ReplyBody body) {
        if (body == null || !validText(body.message(), 4000) || body.recipientSeats() == null
                || body.recipientSeats().isEmpty() || body.recipientSeats().size() > PlayerSeatService.SEAT_COUNT
                || body.recipientSeats().stream().anyMatch(seat -> seat == null || seat < 1 || seat > 4)
                || new HashSet<>(body.recipientSeats()).size() != body.recipientSeats().size()) {
            throw badRequest("A message and distinct recipient seats are required.");
        }
        AiAdminQueueItem item = activeItem(id);
        Set<Integer> aiSeats = seats.listSeats().stream().filter(seat -> !seat.human())
                .map(seat -> seat.seat()).collect(Collectors.toSet());
        if (!aiSeats.containsAll(body.recipientSeats())) {
            throw badRequest("All recipients must be AI-controlled seats.");
        }
        AiAdminQueueReply reply = new AiAdminQueueReply();
        reply.setQueueItemId(item.getId());
        reply.setRecipientSeats(List.copyOf(body.recipientSeats()));
        reply.setMessage(body.message());
        reply.setCreatedAt(clock.instant());
        item.setAcknowledged(true);
        return toReply(replies.save(reply));
    }

    private AiAdminQueueItem activeItem(long id) {
        Long gameId = activeGames.getActiveGame().getId();
        AiAdminQueueItem item = items.findByIdAndGameSessionId(id, gameId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue item not found in the active game."));
        if (AiAdminQueueItem.STATUS_PENDING.equals(item.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The AI response is still pending.");
        }
        return item;
    }

    private static void validateSubmission(AiAdminQueueDtos.Submission body) {
        if ("MOVE".equals(body.kind()) && body.move() != null && body.decision() == null) {
            AiAdminQueueDtos.Move move = body.move();
            if (!validText(move.comment(), 4000) || move.cards() == null || move.cards().size() > 40
                    || move.cards().stream().anyMatch(card -> card == null || !validText(card.cardName(), 255)
                    || card.targets() == null || card.targets().size() > 20
                    || card.targets().stream().anyMatch(target -> !validText(target, 255)))) {
                throw badRequest("A move needs a comment and valid cards and targets.");
            }
        } else if ("DECISION".equals(body.kind()) && body.decision() != null && body.move() == null) {
            if (!validText(body.decision().choice(), 255) || !validText(body.decision().reasoning(), 4000)) {
                throw badRequest("A decision needs a choice and reasoning.");
            }
        } else {
            throw badRequest("Specify either a MOVE or a DECISION with its matching content.");
        }
    }

    private static boolean validText(String text, int maxLength) {
        return text != null && !text.isBlank() && text.length() <= maxLength;
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static AiAdminQueueDtos.Item toItem(AiAdminQueueItem item, List<AiAdminQueueReply> replies, int turnNumber,
                                                Map<Long, AccessRequest> requests, Instant now) {
        AiAdminQueueDtos.AccessRequestView access = null;
        if (item.getAccessRequestId() != null) {
            AccessRequest request = requests.get(item.getAccessRequestId());
            if (request == null || request.getRequesterSeat() != item.getSenderSeat()) {
                throw new IllegalStateException("Invalid access request linked to queue item " + item.getId());
            }
            String requestStatus = request.getStatus() == AccessRequestStatus.PENDING
                    && !request.getExpiresAt().isAfter(now)
                    ? AccessRequestStatus.EXPIRED.name() : request.getStatus().name();
            access = new AiAdminQueueDtos.AccessRequestView(request.getId(), request.getTargetSeat(),
                    request.getScope().name(), request.getSourceCardName(), request.getReason(),
                    request.getRequestedAmount(), request.getCardFilter(), requestStatus,
                    request.getTurnNumber(), request.getExpiresAt(), request.getDecisionReason());
        }
        return new AiAdminQueueDtos.Item(item.getId(), item.getSenderSeat(), item.getKind(), item.getMove(),
                item.getDecision(), item.isAcknowledged(), item.getStatus(), item.getErrorMessage(), item.getCreatedAt(),
                replies.stream().map(AiAdminQueueService::toReply).toList(), turnNumber, item.getAdminMessage(), access);
    }

    private static AiAdminQueueDtos.Reply toReply(AiAdminQueueReply reply) {
        return new AiAdminQueueDtos.Reply(reply.getId(), reply.getRecipientSeats(), reply.getMessage(), reply.getCreatedAt());
    }
}
