package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.AccessLease;
import com.mtg.commander.model.AccessScope;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.AccessLeaseRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Spends approved leases: read scopes return their hidden payload exactly once, action scopes apply one
 * validated zone change. Every request is validated completely before the lease is spent or any card moves.
 */
@Service
public class AiLeaseService {
    private final ActiveGameService activeGameService;
    private final AccessRecordService accessRecords;
    private final AccessLeaseRepository leases;
    private final EntityManager entityManager;
    private final AiMemoryService memory;

    public AiLeaseService(ActiveGameService activeGameService, AccessRecordService accessRecords,
                          AccessLeaseRepository leases, EntityManager entityManager,
                          AiMemoryService memory) {
        this.activeGameService = activeGameService;
        this.accessRecords = accessRecords;
        this.leases = leases;
        this.entityManager = entityManager;
        this.memory = memory;
    }

    public record HiddenPayload(long leaseId, AccessScope scope, int targetSeat, String zone,
                                List<AiGameDtos.PrivateCard> cards) {
    }

    /** Card instance IDs the AI chose; which fields apply depends on the lease scope. */
    public record Resolution(Integer amount, List<Long> cardIds, List<Long> keepOnTop, List<Long> bottom,
                             List<Long> graveyard) {
    }

    private record Plan(int moved, Runnable apply) {
    }

    public record ResolutionResult(long leaseId, AccessScope scope, int cardsMoved, long gameVersion) {
    }

    @Transactional
    public HiddenPayload consumeRead(long leaseId, int requesterSeat) {
        AccessLease lease = leases.findById(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AiLeaseService::forbidden);
        if (lease.getScope().isAction()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "This lease changes the game; use the resolve endpoint.");
        }
        PlayerGameState target = requirePlayer(lease.getTargetSeat());
        List<GameCardInstance> visible = switch (lease.getScope()) {
            case HAND_VIEW -> List.copyOf(target.getHand());
            case LIBRARY_TOP_N -> target.getDeck().stream().limit(lease.getMaxAmount()).toList();
            default -> matching(target.getDeck(), lease).stream().limit(lease.getMaxAmount()).toList();
        };
        String zone = lease.getScope() == AccessScope.HAND_VIEW ? "HAND" : "LIBRARY";
        requireZone(lease, zone);

        accessRecords.consume(leaseId, requesterSeat);
        List<AiGameDtos.PrivateCard> cards = visible.stream().map(AiLeaseService::privateCard).toList();
        GameSession game = activeGameService.getActiveGame();
        memory.recordObservation(game, requesterSeat, lease.getTargetSeat(),
                accessRecords.getSourceCardName(lease.getRequestId()), zone, cards);
        return new HiddenPayload(leaseId, lease.getScope(), lease.getTargetSeat(), zone, cards);
    }

    @Transactional
    public ResolutionResult resolve(long leaseId, int requesterSeat, Resolution input) {
        AccessLease lease = leases.findByIdForUpdate(leaseId)
                .filter(found -> found.getRequesterSeat() == requesterSeat)
                .orElseThrow(AiLeaseService::forbidden);
        if (!lease.getScope().isAction()) {
            throw badRequest("This lease only reveals information; use the consume endpoint.");
        }
        GameSession game = activeGameService.getActiveGame();
        if (!game.getId().equals(lease.getGameSessionId())) {
            throw forbidden();
        }
        PlayerGameState target = requirePlayer(lease.getTargetSeat());
        Resolution request = input == null ? new Resolution(null, null, null, null, null) : input;

        Plan plan = switch (lease.getScope()) {
            case DRAW -> planDraw(lease, target, request);
            case DISCARD -> planDiscard(lease, target, request);
            case SCRY -> planScry(lease, target, request);
            case SURVEIL -> planSurveil(lease, target, request);
            case SEARCH_AND_MOVE -> planSearch(lease, target, request);
            default -> throw badRequest("Unsupported action scope.");
        };

        accessRecords.consume(leaseId, requesterSeat);
        plan.apply().run();
        entityManager.lock(game, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        entityManager.flush();
        return new ResolutionResult(leaseId, lease.getScope(), plan.moved(), game.getVersion());
    }

    private Plan planDraw(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "LIBRARY");
        int amount = request.amount() == null ? 1 : request.amount();
        if (amount < 1 || amount > lease.getMaxAmount() || amount > target.getDeck().size()) {
            throw badRequest("The draw amount exceeds the grant or the library.");
        }
        return new Plan(amount, () -> {
            for (int i = 0; i < amount; i++) {
                move(target.getDeck().remove(0), target.getHand());
            }
        });
    }

    private Plan planDiscard(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "HAND");
        List<GameCardInstance> chosen = select(target.getHand(), request.cardIds(), lease.getMaxAmount());
        return new Plan(chosen.size(), () -> chosen.forEach(card -> {
            target.getHand().remove(card);
            move(card, target.getGraveyard());
        }));
    }

    private Plan planScry(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "LIBRARY");
        List<GameCardInstance> keep = select(target.getDeck(), request.keepOnTop(), lease.getMaxAmount());
        List<GameCardInstance> bottom = select(target.getDeck(), request.bottom(), lease.getMaxAmount());
        requireExactTop(target, keep, bottom, lease.getMaxAmount());
        return new Plan(bottom.size(), () -> {
            target.getDeck().removeAll(bottom);
            target.getDeck().removeAll(keep);
            target.getDeck().addAll(0, keep);
            target.getDeck().addAll(bottom);
        });
    }

    private Plan planSurveil(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "LIBRARY");
        List<GameCardInstance> keep = select(target.getDeck(), request.keepOnTop(), lease.getMaxAmount());
        List<GameCardInstance> toGraveyard = select(target.getDeck(), request.graveyard(), lease.getMaxAmount());
        requireExactTop(target, keep, toGraveyard, lease.getMaxAmount());
        return new Plan(toGraveyard.size(), () -> {
            target.getDeck().removeAll(toGraveyard);
            target.getDeck().removeAll(keep);
            target.getDeck().addAll(0, keep);
            toGraveyard.forEach(card -> move(card, target.getGraveyard()));
        });
    }

    private Plan planSearch(AccessLease lease, PlayerGameState target, Resolution request) {
        requireZone(lease, "LIBRARY");
        List<GameCardInstance> allowed = matching(target.getDeck(), lease);
        List<GameCardInstance> chosen = select(allowed, request.cardIds(), lease.getMaxAmount());
        return new Plan(chosen.size(), () -> {
            chosen.forEach(card -> {
                target.getDeck().remove(card);
                move(card, target.getHand());
            });
            Collections.shuffle(target.getDeck());
        });
    }

    /** Scry/surveil may only reorder or move exactly the top N cards of the library. */
    private static void requireExactTop(PlayerGameState target, List<GameCardInstance> first,
                                        List<GameCardInstance> second, int maxAmount) {
        int count = first.size() + second.size();
        Set<GameCardInstance> distinct = new HashSet<>(first);
        distinct.addAll(second);
        if (count < 1 || count > maxAmount || distinct.size() != count || count > target.getDeck().size()
                || !new HashSet<>(target.getDeck().subList(0, count)).equals(distinct)) {
            throw badRequest("The cards must be exactly the top cards of the library, within the grant.");
        }
    }

    /** Resolves ids against one zone; unknown ids, duplicates or too many ids reject the whole request. */
    private static List<GameCardInstance> select(List<GameCardInstance> zone, List<Long> ids, int max) {
        if (ids == null) {
            return List.of();
        }
        if (ids.size() > max || new HashSet<>(ids).size() != ids.size()) {
            throw badRequest("Too many or duplicate card ids for this grant.");
        }
        List<GameCardInstance> result = new ArrayList<>();
        for (Long id : ids) {
            result.add(zone.stream().filter(card -> card.getId() != null && card.getId().equals(id)).findFirst()
                    .orElseThrow(() -> badRequest("A card id is not in the approved zone.")));
        }
        return result;
    }

    private static List<GameCardInstance> matching(List<GameCardInstance> zone, AccessLease lease) {
        String filter = lease.getCardFilter();
        if (filter == null || filter.isBlank()) {
            return List.copyOf(zone);
        }
        String needle = filter.toLowerCase(Locale.ROOT);
        return zone.stream().filter(card -> contains(card.getName(), needle) || contains(card.getTypeLine(), needle)
                || contains(card.getText(), needle)).toList();
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private static void move(GameCardInstance card, List<GameCardInstance> destination) {
        card.setFaceDown(false);
        destination.add(card);
    }

    private static void requireZone(AccessLease lease, String zone) {
        String allowed = lease.getAllowedZones();
        if (allowed != null && !allowed.isBlank()
                && java.util.Arrays.stream(allowed.split(",")).noneMatch(item -> item.trim().equals(zone))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The grant does not cover this zone.");
        }
    }

    private PlayerGameState requirePlayer(int seat) {
        return activeGameService.getActiveGame().getPlayers().stream()
                .filter(player -> player.getPlayerId() == seat)
                .findFirst()
                .orElseThrow(AiLeaseService::forbidden);
    }

    private static AiGameDtos.PrivateCard privateCard(GameCardInstance card) {
        return new AiGameDtos.PrivateCard(card.getId(), card.getName(), card.getText(), card.getManaCostString(),
                card.getTypeLine(), card.isFaceDown(), card.isForetold());
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "The lease cannot be used.");
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
