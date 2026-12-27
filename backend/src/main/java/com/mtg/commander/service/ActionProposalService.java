package com.mtg.commander.service;

import com.mtg.commander.dto.OrchestratorDtos.*;
import com.mtg.commander.model.DecisionQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.ManaPayment;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.dto.BattlefieldFeatureDtos.CreateTokenRequest;
import com.mtg.commander.repository.DecisionQueueRepository;
import com.mtg.commander.repository.AiAdminQueueItemRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Service for handling action proposals from AI players.
 * Actions are proposed but require admin approval before execution.
 */
@Service
public class ActionProposalService {
    private static final Logger LOG = LoggerFactory.getLogger(ActionProposalService.class);

    private final ActiveGameService activeGames;
    private final OrchestratorService orchestratorService;
    private final DecisionQueueRepository decisionQueueRepository;
    private final Clock clock;
    private final AiAdminQueueItemRepository queueItems;
    private final ObjectMapper objectMapper;
    private final EntityManager entityManager;
    private final PublicGameEventService publicEvents;
    private final BattlefieldFeatureService battlefield;
    private final AiLeaseService leases;
    private final HumanInteractionService humanInteractions;
    private final DiscardDecisionService discards;

    public ActionProposalService(ActiveGameService activeGames,
                                 OrchestratorService orchestratorService,
                                 DecisionQueueRepository decisionQueueRepository,
                                 AiAdminQueueItemRepository queueItems,
                                 Clock clock,
                                 ObjectMapper objectMapper, EntityManager entityManager,
                                 PublicGameEventService publicEvents, BattlefieldFeatureService battlefield,
                                 AiLeaseService leases, HumanInteractionService humanInteractions,
                                 DiscardDecisionService discards) {
        this.activeGames = activeGames;
        this.orchestratorService = orchestratorService;
        this.decisionQueueRepository = decisionQueueRepository;
        this.queueItems = queueItems;
        this.clock = clock;
        this.objectMapper = objectMapper;
        this.entityManager = entityManager;
        this.publicEvents = publicEvents;
        this.battlefield = battlefield;
        this.leases = leases;
        this.humanInteractions = humanInteractions;
        this.discards = discards;
    }

    /**
     * Propose casting a spell.
     */
    @Transactional
    public ActionProposalResponse proposeCastSpell(int playerSeat, ProposeCastSpellRequest request) {
        if (request == null || (request.cardName() != null && request.cardName().length() > 255)
                || (request.reasoning() != null && request.reasoning().length() > 4000)) {
            throw badRequest("Invalid cast proposal.");
        }
        GameSession game = activeGames.getActiveGame();
        PlayerGameState owner = requirePlayer(game, playerSeat);
        String source = request.sourceZone() == null ? "HAND" : request.sourceZone().trim().toUpperCase(Locale.ROOT);
        GameCardInstance proposed = findCastCard(owner, request.cardName(), request.cardInstanceId(), source,
                HttpStatus.BAD_REQUEST, false);
        if (request.targetPermanentId() != null) {
            boolean battlefieldTarget = game.getPlayers().stream()
                    .flatMap(player -> player.getBattlefield().stream())
                    .anyMatch(card -> request.targetPermanentId().equals(card.getId()));
            if (!battlefieldTarget) {
                throw badRequest("The proposed target is not on any battlefield.");
            }
        }
        
        LOG.info("Player {} proposes casting {}", playerSeat, proposed.getName());

        // Create a decision for admin review
        CreateDecisionRequest decisionRequest = new CreateDecisionRequest(
                playerSeat,
                DecisionQueueItem.TYPE_PLAYER_ACTION,
                String.format("Cast %s%s", 
                        proposed.getName(),
                        request.targetPermanentId() != null ? 
                                " targeting permanent " + request.targetPermanentId() : "")
        );

        CreateDecisionResponse response = orchestratorService.createDecision(decisionRequest);
        Map<String, Object> payload = new HashMap<>();
        payload.put("action", "CAST_SPELL");
        payload.put("cardName", proposed.getName());
        payload.put("sourceZone", source);
        if (request.cardInstanceId() != null) {
            payload.put("cardInstanceId", request.cardInstanceId());
        }
        payload.put("targetPermanentId", request.targetPermanentId() == null
                ? "" : request.targetPermanentId().toString());
        payload.put("reasoning", request.reasoning() == null ? "" : request.reasoning().trim());
        setActionPayload(response.decisionId(), payload);

        return new ActionProposalResponse(
                response.decisionId(),
                "PENDING_ADMIN_REVIEW",
                "Spell cast proposal submitted for admin review",
                response.createdAt()
        );
    }

    /**
     * Propose an attack.
     */
    @Transactional
    public ActionProposalResponse proposeAttack(int playerSeat, ProposeAttackRequest request) {
        if (request == null || request.attackerCardIds() == null || request.attackerCardIds().isEmpty()
                || request.attackerCardIds().size() > 99
                || request.attackerCardIds().stream().anyMatch(id -> id == null)
                || request.attackerCardIds().stream().distinct().count() != request.attackerCardIds().size()
                || request.targetPlayerSeat() == null
                || request.targetPlayerSeat() < 1 || request.targetPlayerSeat() > PlayerSeatService.SEAT_COUNT
                || request.targetPlayerSeat() == playerSeat
                || (request.reasoning() != null && request.reasoning().length() > 4000)) {
            throw badRequest("A valid unique attacker list and opposing target seat are required.");
        }
        GameSession game = activeGames.getActiveGame();
        PlayerGameState owner = requirePlayer(game, playerSeat);
        Set<Long> ownedBattlefieldIds = owner.getBattlefield().stream()
                .filter(card -> card.getId() != null)
                .map(GameCardInstance::getId)
                .collect(java.util.stream.Collectors.toSet());
        if (!ownedBattlefieldIds.containsAll(request.attackerCardIds())) {
            throw badRequest("Every attacker must be a creature owned by the proposing player.");
        }
        boolean allCreatures = owner.getBattlefield().stream()
                .filter(card -> request.attackerCardIds().contains(card.getId()))
                .allMatch(card -> card.getTypeLine() != null
                        && card.getTypeLine().toLowerCase(Locale.ROOT).contains("creature"));
        if (!allCreatures) {
            throw badRequest("Every attacker must be a creature.");
        }
        
        LOG.info("Player {} proposes attacking player {} with {} creatures", 
                playerSeat, request.targetPlayerSeat(), request.attackerCardIds().size());

        // Validate that all attacker cards belong to this player
        // TODO: Implement validation logic

        String reason = String.format("Attack with %d creatures targeting player %d",
                request.attackerCardIds().size(),
                request.targetPlayerSeat());

        CreateDecisionRequest decisionRequest = new CreateDecisionRequest(
                playerSeat,
                DecisionQueueItem.TYPE_PLAYER_ACTION,
                reason
        );

        CreateDecisionResponse response = orchestratorService.createDecision(decisionRequest);
        setActionPayload(response.decisionId(), Map.of(
                "action", "ATTACK",
                "attackerCardIds", request.attackerCardIds().toString(),
                "targetPlayerSeat", request.targetPlayerSeat().toString(),
                "reasoning", request.reasoning() == null ? "" : request.reasoning().trim()));

        return new ActionProposalResponse(
                response.decisionId(),
                "PENDING_ADMIN_REVIEW",
                "Attack proposal submitted for admin review",
                response.createdAt()
        );
    }

    /**
     * Propose advancing to the next phase.
     */
    @Transactional
    public ActionProposalResponse proposePhaseAdvance(int playerSeat, ProposePhaseAdvanceRequest request) {
        if (request == null || request.targetPhase() == null
                || !Set.of("BEGINNING", "UPKEEP", "DRAW", "MAIN_PHASE_1", "BEGINNING_COMBAT",
                        "DECLARE_ATTACKERS", "DECLARE_BLOCKERS", "COMBAT_DAMAGE", "END_COMBAT",
                        "MAIN_PHASE_2", "END_STEP", "CLEANUP").contains(request.targetPhase().toUpperCase(Locale.ROOT))
                || (request.reasoning() != null && request.reasoning().length() > 4000)) {
            throw badRequest("A supported target phase is required.");
        }
        GameSession game = activeGames.getActiveGame();
        
        LOG.info("Player {} proposes advancing to phase {}", playerSeat, request.targetPhase());

        String reason = String.format("Advance to phase: %s", request.targetPhase());

        CreateDecisionRequest decisionRequest = new CreateDecisionRequest(
                playerSeat,
                DecisionQueueItem.TYPE_PHASE_CHANGE,
                reason
        );

        CreateDecisionResponse response = orchestratorService.createDecision(decisionRequest);
        setActionPayload(response.decisionId(), Map.of(
                "action", "PHASE_ADVANCE",
                "targetPhase", request.targetPhase().toUpperCase(Locale.ROOT),
                "reasoning", request.reasoning() == null ? "" : request.reasoning().trim()));

        return new ActionProposalResponse(
                response.decisionId(),
                "PENDING_ADMIN_REVIEW",
                "Phase advance proposal submitted for admin review",
                response.createdAt()
        );
    }

    /**
     * Propose a choice (e.g., land from Path to Exile).
     */
    @Transactional
    public ActionProposalResponse proposeChoice(int playerSeat, ProposeChoiceRequest request) {
        if (request == null || request.choiceId() == null
                || request.selectedOption() == null || request.selectedOption().isBlank()
                || request.selectedOption().length() > 255
                || (request.reasoning() != null && request.reasoning().length() > 4000)) {
            throw badRequest("A choice ID and selected option are required.");
        }
        GameSession game = activeGames.getActiveGame();
        
        LOG.info("Player {} makes choice {} for decision {}", 
                playerSeat, request.selectedOption(), request.choiceId());

        // For choices, we might resolve immediately if it's a simple selection
        // Or create a decision for admin review if it's complex
        
        String reason = String.format("Choice: %s (ID: %d)", 
                request.selectedOption(), 
                request.choiceId());

        CreateDecisionRequest decisionRequest = new CreateDecisionRequest(
                playerSeat,
                DecisionQueueItem.TYPE_CARD_TRIGGER,
                reason
        );

        CreateDecisionResponse response = orchestratorService.createDecision(decisionRequest);
        setActionPayload(response.decisionId(), Map.of(
                "action", "CHOICE",
                "choiceId", request.choiceId().toString(),
                "selectedOption", request.selectedOption().trim(),
                "reasoning", request.reasoning() == null ? "" : request.reasoning().trim()));

        return new ActionProposalResponse(
                response.decisionId(),
                "PENDING_ADMIN_REVIEW",
                "Choice proposal submitted for admin review",
                response.createdAt()
        );
    }

    @Transactional
    public ActionProposalResponse proposeTokens(int playerSeat, ProposeTokenRequest request) {
        if (request == null || request.token() == null || request.token().playerSeatId() != playerSeat
                || request.token().quantity() < 1 || request.token().quantity() > 99
                || request.token().name() == null || request.token().name().isBlank()
                || request.token().name().length() > 255 || request.token().copySourceInstanceId() != null
                || request.token().power() == null || !request.token().power().matches("[0-9]{1,40}")
                || request.token().toughness() == null || !request.token().toughness().matches("[0-9]{1,40}")
                || request.token().types() == null || request.token().types().isEmpty()
                || request.token().types().stream().anyMatch(type -> type == null || type.isBlank() || type.length() > 50)
                || String.join(" ", request.token().types()).length() > 245
                || request.token().colours() == null || request.token().colours().stream().anyMatch(
                        colour -> colour == null || !List.of("White", "Blue", "Black", "Red", "Green", "Colourless").contains(colour))
                || request.token().keywords() == null || request.token().keywords().stream().anyMatch(
                        keyword -> keyword == null || keyword.isBlank() || keyword.length() > 100)
                || String.join(", ", request.token().keywords()).length() > 4000
                || (request.reasoning() != null && request.reasoning().length() > 4000)) {
            throw badRequest("Valid token details, player seat, and quantity from 1 to 99 are required.");
        }
        requirePlayer(activeGames.getActiveGame(), playerSeat);
        CreateTokenRequest token = request.token();
        CreateDecisionResponse response = orchestratorService.createDecision(new CreateDecisionRequest(
                playerSeat, DecisionQueueItem.TYPE_PLAYER_ACTION, "Create " + token.quantity()
                        + " " + token.name().trim() + " token(s); type " + String.join(", ", token.types())
                        + ", " + token.power() + "/" + token.toughness()
                        + ", abilities " + String.join(", ", token.keywords())
                        + ", colours " + String.join(", ", token.colours())
                        + ", legendary: " + token.legendary() + ", temporary: " + token.temporary()
                        + ". Reason: " + (request.reasoning() == null ? "" : request.reasoning().trim())));
        setActionPayload(response.decisionId(), Map.of("action", "CREATE_TOKENS", "token", token,
                "reasoning", request.reasoning() == null ? "" : request.reasoning().trim()));
        return new ActionProposalResponse(response.decisionId(), "PENDING_ADMIN_REVIEW",
                "Token proposal submitted for admin review", response.createdAt());
    }

    @Transactional
    public ActionProposalResponse proposeCounters(int playerSeat, long cardInstanceId, String counterType,
                                                  int amount, String reasoning) {
        if (counterType == null || counterType.isBlank() || counterType.trim().length() > 40
                || amount < 1 || amount > 99 || (reasoning != null && reasoning.length() > 4000)) {
            throw badRequest("A counter type of at most 40 characters and an amount from 1 to 99 are required.");
        }
        GameSession game = activeGames.getActiveGame();
        requirePlayer(game, playerSeat);
        GameCardInstance target = game.getPlayers().stream()
                .flatMap(player -> java.util.stream.Stream.concat(player.getBattlefield().stream(),
                        player.getLands().stream()))
                .filter(card -> card.getId() != null && card.getId() == cardInstanceId)
                .findFirst()
                .orElseThrow(() -> badRequest("The counter target is not on any battlefield."));
        CreateDecisionResponse response = orchestratorService.createDecision(new CreateDecisionRequest(
                playerSeat, DecisionQueueItem.TYPE_PLAYER_ACTION, "Add " + amount + " " + counterType.trim()
                + " counter(s) to " + target.getName() + " (" + cardInstanceId + "). Reason: "
                + (reasoning == null ? "" : reasoning.trim())));
        setActionPayload(response.decisionId(), Map.of("action", "ADD_COUNTERS", "cardInstanceId", cardInstanceId,
                "counterType", counterType.trim(), "amount", amount));
        return new ActionProposalResponse(response.decisionId(), "PENDING_ADMIN_REVIEW",
                "Counter proposal submitted for admin review", response.createdAt());
    }

    @Transactional
    public ActionProposalResponse proposeLibraryChoice(int playerSeat, long leaseId,
                                                       List<Long> keep, List<Long> other) {
        int use = leases.validateLibraryChoice(leaseId, playerSeat, keep, other);
        GameSession game = activeGames.getActiveGame();
        AiLeaseService.LibraryPreview preview = leases.libraryPreviews(game.getId(), playerSeat).stream()
                .filter(item -> item.leaseId() == leaseId).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "The library preview is unavailable."));
        String cards = preview.cards().stream().map(card -> card.instanceId() + ": " + card.name())
                .collect(java.util.stream.Collectors.joining(", "));
        CreateDecisionResponse response = orchestratorService.createDecision(new CreateDecisionRequest(
                playerSeat, DecisionQueueItem.TYPE_PLAYER_ACTION, preview.scope() + " for player "
                + preview.targetSeat() + "; preview: " + cards + "; keep on top (in order): " + keep
                + (preview.scope() == com.mtg.commander.model.AccessScope.SCRY ? "; bottom: " : "; graveyard: ")
                + other));
        setActionPayload(response.decisionId(), Map.of("action", "LIBRARY_CHOICE", "leaseId", leaseId,
                "use", use, "keep", keep, "other", other));
        return new ActionProposalResponse(response.decisionId(), "PENDING_ADMIN_REVIEW",
                "Library choice submitted for admin review", response.createdAt());
    }

    @Transactional
    public ActionProposalResponse proposeSearchChoice(int playerSeat, long leaseId, List<Long> cardIds) {
        AiLeaseService.SearchChoice choice = leases.validateSearchChoice(leaseId, playerSeat, cardIds);
        String cards = choice.cards().stream().map(card -> card.instanceId() + ": " + card.name())
                .collect(java.util.stream.Collectors.joining(", "));
        CreateDecisionResponse response = orchestratorService.createSearchDecision(new CreateDecisionRequest(
                playerSeat, DecisionQueueItem.TYPE_PLAYER_ACTION, "Search player " + choice.targetSeat()
                + "'s library; destination: " + choice.options().destination()
                + "; reveal: " + choice.options().reveal() + "; shuffle: " + choice.options().shuffle()
                + "; tapped: " + choice.options().tapped() + "; selected in order: " + cards));
        setActionPayload(response.decisionId(), Map.of("action", "SEARCH_CHOICE", "leaseId", leaseId,
                "use", choice.use(), "cards", cardIds));
        return new ActionProposalResponse(response.decisionId(), "PENDING_ADMIN_REVIEW",
                "Search choice submitted for admin review", response.createdAt());
    }

    /**
     * Approve an action proposal (called by admin).
     */
    @Transactional
    public void approveActionProposal(long decisionId) {
        GameSession game = activeGames.getActiveGame();
        entityManager.refresh(game, LockModeType.PESSIMISTIC_WRITE);
        
        DecisionQueueItem item = decisionQueueRepository.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Decision not found"));
        if (!DecisionQueueItem.STATUS_PENDING.equals(item.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Decision is already resolved.");
        }

        if (item.getActionPayload() == null) {
            throw badRequest("This decision is not an executable action proposal.");
        }
        JsonNode payload;
        try {
            payload = objectMapper.readTree(item.getActionPayload());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not read the stored action proposal.", exception);
        }
        if (payload == null || !payload.isObject() || !payload.path("action").isTextual()) {
            throw new IllegalStateException("The stored action proposal is invalid.");
        }
        if (!"HUMAN_INTERACTION".equals(payload.path("action").asText())
                && payload.path("requiresResubmission").asBoolean()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This saved action requires resubmission.");
        }
        if ("HUMAN_INTERACTION".equals(payload.path("action").asText())) {
            if (!DecisionQueueItem.STATUS_PENDING.equals(item.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Decision is already resolved.");
            }
            if (payload.path("requiresResubmission").asBoolean()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "This saved interaction is stale or references missing cards. Resubmit it before approval.");
            }
            try {
                HumanInteractionService.Request request = objectMapper.treeToValue(payload.required("request"),
                        HumanInteractionService.Request.class);
                if (request.seat() == null || request.seat() != item.getPlayerSeat()) {
                    throw new IllegalStateException("The stored interaction seat is invalid.");
                }
                humanInteractions.approve(request);
            } catch (JsonProcessingException exception) {
                throw new IllegalStateException("The stored interaction is invalid.", exception);
            }
            orchestratorService.resolveExecutedAction(decisionId);
            sendHumanInteractionOutcome(game.getId(), item.getPlayerSeat(),
                    "Your interaction was approved. Reload the game to see the updated state.");
            entityManager.flush();
            return;
        }
        entityManager.lock(game, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        PlayerGameState player = requirePlayer(game, item.getPlayerSeat());
        String action = payload.path("action").asText();
        switch (action) {
            case "CAST_SPELL" -> executeCast(game, player, payload);
            case "ATTACK" -> executeAttack(game, player, payload);
            case "PHASE_ADVANCE" -> executePhase(game, player, payload);
            case "CREATE_TOKENS" -> executeTokens(game, player, payload);
            case "LIBRARY_CHOICE" -> {
                try {
                    long leaseId = payload.required("leaseId").longValue();
                    int use = payload.required("use").intValue();
                    List<Long> keep = objectMapper.readerForListOf(Long.class).readValue(payload.required("keep"));
                    List<Long> other = objectMapper.readerForListOf(Long.class).readValue(payload.required("other"));
                    leases.executeLibraryChoice(leaseId, player.getPlayerId(), use, keep, other);
                } catch (IOException | IllegalArgumentException exception) {
                    throw new IllegalStateException("The stored library choice is invalid.", exception);
                }
            }
            case "SEARCH_CHOICE" -> {
                try {
                    long leaseId = payload.required("leaseId").longValue();
                    int use = payload.required("use").intValue();
                    List<Long> cards = objectMapper.readerForListOf(Long.class).readValue(payload.required("cards"));
                    leases.executeSearchChoice(leaseId, player.getPlayerId(), use, cards);
                } catch (IOException | IllegalArgumentException exception) {
                    throw new IllegalStateException("The stored search choice is invalid.", exception);
                }
            }
            case "ADD_COUNTERS" -> battlefield.addCountersToCard(game.getSlotKey(),
                    payload.path("cardInstanceId").asLong(), payload.path("counterType").asText(),
                    payload.path("amount").asInt());
            case "CHOICE" -> throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                    "This generic choice has no defined game action; it remains pending.");
            default -> throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                    "This action is not supported; the proposal remains pending.");
        }
        orchestratorService.resolveExecutedAction(decisionId);
        entityManager.flush();
    }

    private void executeTokens(GameSession game, PlayerGameState player, JsonNode payload) {
        CreateTokenRequest request;
        try {
            request = objectMapper.treeToValue(payload.path("token"), CreateTokenRequest.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("The stored token proposal is invalid.", exception);
        }
        if (request == null || request.playerSeatId() != player.getPlayerId() || request.copySourceInstanceId() != null) {
            throw new IllegalStateException("The stored token proposal has an invalid owner.");
        }
        battlefield.createTokens(game.getSlotKey(), request);
    }

    private void executeCast(GameSession game, PlayerGameState player, JsonNode payload) {
        String name = requiredText(payload, "cardName");
        String source = payload.has("sourceZone") ? requiredText(payload, "sourceZone") : "HAND";
        Long instanceId = null;
        if (payload.has("cardInstanceId")) {
            if (!payload.get("cardInstanceId").canConvertToLong()) {
                throw new IllegalStateException("The stored card instance ID is invalid.");
            }
            instanceId = payload.get("cardInstanceId").longValue();
        }
        GameCardInstance card = findCastCard(player, name, instanceId, source, HttpStatus.CONFLICT, true);
        String target = requiredTextAllowEmpty(payload, "targetPermanentId");
        if (!target.isEmpty()) {
            long id;
            try {
                id = Long.parseLong(target);
            } catch (NumberFormatException exception) {
                throw new IllegalStateException("The stored target ID is invalid.", exception);
            }
            if (game.getPlayers().stream().flatMap(state -> state.getBattlefield().stream())
                    .noneMatch(candidate -> Long.valueOf(id).equals(candidate.getId()))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The proposed target is no longer on the battlefield.");
            }
        }
        String type = card.getTypeLine() == null ? "" : card.getTypeLine().toLowerCase(Locale.ROOT);
        if (type.isBlank() || type.contains("land")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The proposed card is not a supported spell.");
        }
        ManaPayment.Payment payment = ManaPayment.findPayment(card.getManaCost(), player.getLands(),
                player.getBattlefield(), player.getLifePoints(), true,
                ManaPayment.commanderColours(player.getCommander()), ManaPayment.isCreature(card), player.getFloatingMana());
        if (payment == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The spell's mana cost can no longer be paid.");
        }
        for (GameCardInstance sourceCard : payment.sources()) {
            sourceCard.setTapped(true);
        }
        player.setLifePoints(player.getLifePoints() - payment.lifeCost());
        player.setFloatingMana(payment.floatingManaRemaining());
        ("COMMAND_ZONE".equals(source) ? player.getCommandZone() : player.getHand()).remove(card);
        card.setFaceDown(false);
        if (type.contains("instant") || type.contains("sorcery")) {
            player.getGraveyard().add(card);
        } else {
            player.getBattlefield().add(card);
            card.setSummoningSick(true);
        }
        publicEvents.recordAutomatic(game, "Player " + player.getPlayerId() + " played " + card.getName()
                + "; mana spent: " + FloatingManaService.describe(payment.manaSpent())
                + "; life paid: " + payment.lifeCost()
                + "; floating mana remaining: " + FloatingManaService.describe(player.getFloatingMana())
                + ". Spell effects require manual resolution.");
    }

    public static GameCardInstance validateCommanderCast(PlayerGameState player, long cardInstanceId) {
        return findCastCard(player, null, cardInstanceId, "COMMAND_ZONE", HttpStatus.CONFLICT, true);
    }

    private static GameCardInstance findCastCard(PlayerGameState player, String name, Long instanceId, String source,
                                                  HttpStatus status, boolean requireUnique) {
        if (!"HAND".equals(source) && !"COMMAND_ZONE".equals(source)) {
            throw new ResponseStatusException(status, "Unsupported spell source zone.");
        }
        if ("COMMAND_ZONE".equals(source) && instanceId == null) {
            throw new ResponseStatusException(status, "A command-zone cast requires a card instance ID.");
        }
        if (instanceId == null && (name == null || name.isBlank())) {
            throw new ResponseStatusException(status, "A card name or instance ID is required.");
        }
        List<GameCardInstance> zone = "COMMAND_ZONE".equals(source) ? player.getCommandZone() : player.getHand();
        List<GameCardInstance> matching = zone.stream()
                .filter(card -> instanceId != null ? instanceId.equals(card.getId())
                        : card.getName() != null && card.getName().equalsIgnoreCase(name.trim()))
                .toList();
        if (matching.isEmpty() || (requireUnique && matching.size() != 1)
                || (instanceId != null && matching.size() != 1)) {
            throw new ResponseStatusException(status, "The proposed card is missing or ambiguous in its source zone.");
        }
        GameCardInstance card = matching.get(0);
        if (card.getName() == null || card.getName().isBlank()) {
            throw new ResponseStatusException(status, "The proposed card has no name.");
        }
        if ("COMMAND_ZONE".equals(source) && (!card.isCommander() || card.isFaceDown()
                || (card.getOwner() != null && card.getOwner().getPlayerId() != player.getPlayerId())
                || card.getTypeLine() == null || card.getTypeLine().isBlank() || ManaPayment.isLand(card)
                || !ManaPayment.canPay(card.getManaCost(), player.getLands(), player.getBattlefield(),
                player.getLifePoints(), true, ManaPayment.commanderColours(player.getCommander()),
                ManaPayment.isCreature(card), player.getFloatingMana()))) {
            throw new ResponseStatusException(status, "The command-zone commander cannot be cast.");
        }
        return card;
    }

    private void executeAttack(GameSession game, PlayerGameState player, JsonNode payload) {
        int target;
        List<Long> ids;
        try {
            target = Integer.parseInt(requiredText(payload, "targetPlayerSeat"));
            JsonNode array = objectMapper.readTree(requiredText(payload, "attackerCardIds"));
            if (array == null || !array.isArray()) {
                throw new IllegalStateException("The stored attacker list is invalid.");
            }
            ids = new ArrayList<>();
            for (JsonNode value : array) {
                if (!value.canConvertToLong()) {
                    throw new IllegalStateException("The stored attacker ID is invalid.");
                }
                ids.add(value.longValue());
            }
        } catch (JsonProcessingException | NumberFormatException exception) {
            throw new IllegalStateException("The stored attack proposal is invalid.", exception);
        }
        if (game.getCurrentPlayer() == null || game.getCurrentPlayer().getPlayerId() != player.getPlayerId()
                || ids.isEmpty() || ids.size() > 99 || ids.stream().distinct().count() != ids.size()
                || target == player.getPlayerId() || game.getPlayerById(target) == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The attack proposal is no longer valid.");
        }
        List<GameCardInstance> attackers = player.getBattlefield().stream()
                .filter(card -> ids.contains(card.getId())).toList();
        if (attackers.size() != ids.size() || attackers.stream().anyMatch(card -> card.isFaceDown()
                || card.isTapped() || !com.mtg.commander.model.ManaPayment.isCreature(card)
                || (card.isSummoningSick() && !hasKeyword(card, "haste")))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An attacker is no longer an available creature.");
        }
        attackers.stream().filter(card -> !hasKeyword(card, "vigilance"))
                .forEach(card -> card.setTapped(true));
        publicEvents.recordAutomatic(game, "Player " + player.getPlayerId() + " declared " + ids.size()
                + " attacker(s) against player " + target + "; combat requires manual resolution.");
    }

    private static boolean hasKeyword(GameCardInstance card, String keyword) {
        return card.getText() != null && java.util.regex.Pattern.compile(
                "(?im)^\\s*(?:[a-z ]+,\\s*)*" + keyword
                        + "(?:\\s*,[^.\\n]*)?(?:\\s*\\([^\\n]*\\))?\\s*$").matcher(card.getText()).find();
    }

    private void executePhase(GameSession game, PlayerGameState player, JsonNode payload) {
        if (game.getCurrentPlayer() == null || game.getCurrentPlayer().getPlayerId() != player.getPlayerId()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only the active player can request a phase change.");
        }
        String phase = switch (requiredText(payload, "targetPhase")) {
            case "UPKEEP" -> "Upkeep";
            case "DRAW" -> "Draw";
            case "MAIN_PHASE_1" -> "Main";
            case "BEGINNING_COMBAT" -> "Combat";
            case "MAIN_PHASE_2" -> "Main 2";
            case "END_STEP" -> "End Step";
            case "CLEANUP" -> "Cleanup";
            default -> throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
                    "The game does not represent that phase; the proposal remains pending.");
        };
        discards.requireCleanupResolved(game, phase, game.getTurnNumber(), player.getPlayerId());
        game.setCurrentPhase(phase);
        discards.ensureCleanup(game);
        publicEvents.recordAutomatic(game, "Player " + player.getPlayerId() + " advanced to " + phase + ".");
    }

    private static String requiredText(JsonNode payload, String field) {
        String value = requiredTextAllowEmpty(payload, field);
        if (value.isBlank()) {
            throw new IllegalStateException("The stored action is missing " + field + ".");
        }
        return value;
    }

    private static String requiredTextAllowEmpty(JsonNode payload, String field) {
        if (!payload.path(field).isTextual()) {
            throw new IllegalStateException("The stored action is missing " + field + ".");
        }
        return payload.path(field).asText();
    }
    /**
     * Reject an action proposal (called by admin).
     */
    @Transactional
    public void rejectActionProposal(long decisionId, String rejectionReason) {
        if (rejectionReason == null || rejectionReason.isBlank() || rejectionReason.length() > 4000) {
            throw badRequest("A rejection reason of at most 4000 characters is required.");
        }
        GameSession game = activeGames.getActiveGame();
        
        DecisionQueueItem item = decisionQueueRepository.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Decision not found"));

        boolean humanInteraction = isHumanInteraction(item);
        if (item.getActionPayload() != null) {
            try {
                JsonNode payload = objectMapper.readTree(item.getActionPayload());
                if ("LIBRARY_CHOICE".equals(payload.path("action").asText())) {
                    leases.rejectLibraryChoice(payload.required("leaseId").longValue(), item.getPlayerSeat(),
                            objectMapper.readerForListOf(Long.class).readValue(payload.required("keep")),
                            objectMapper.readerForListOf(Long.class).readValue(payload.required("other")),
                            rejectionReason.trim());
                }
            } catch (IOException | IllegalArgumentException exception) {
                throw new IllegalStateException("The stored library choice is invalid.", exception);
            }
        }
        LOG.info("Admin rejected action proposal {}: {}", decisionId, rejectionReason);

        // Resolve the decision as rejected
        ResolveDecisionRequest resolveRequest = new ResolveDecisionRequest(
                "REJECTED",
                rejectionReason,
                null
        );

        orchestratorService.resolveDecision(decisionId, resolveRequest);
        if (humanInteraction) {
            return;
        }
        AiAdminQueueItem feedback = new AiAdminQueueItem();
        feedback.setGameSessionId(game.getId());
        feedback.setSenderSeat(item.getPlayerSeat());
        feedback.setKind("MOVE");
        String text = "Action rejected by administrator: " + rejectionReason.trim();
        feedback.setMove(new AiAdminQueueDtos.Move(List.of(), text));
        feedback.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
        feedback.setCreatedAt(clock.instant());
        queueItems.save(feedback);
    }

    private boolean isHumanInteraction(DecisionQueueItem item) {
        if (item.getActionPayload() == null) {
            return false;
        }
        try {
            JsonNode payload = objectMapper.readTree(item.getActionPayload());
            return payload != null && "HUMAN_INTERACTION".equals(payload.path("action").asText());
        } catch (JsonProcessingException exception) {
            return false;
        }
    }

    private void sendHumanInteractionOutcome(Long gameId, int seat, String text) {
        AiAdminQueueItem message = new AiAdminQueueItem();
        message.setGameSessionId(gameId);
        message.setSenderSeat(seat);
        message.setKind("MOVE");
        message.setMove(new AiAdminQueueDtos.Move(List.of(), text));
        message.setAdminMessage(text);
        message.setHumanDirectMessage(true);
        message.setStatus(AiAdminQueueItem.STATUS_COMPLETED);
        message.setCreatedAt(clock.instant());
        queueItems.save(message);
    }

    private void setActionPayload(long decisionId, Map<String, ?> payload) {
        GameSession game = activeGames.getActiveGame();
        DecisionQueueItem item = decisionQueueRepository.findByIdAndGameSessionId(decisionId, game.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Decision not found"));
        try {
            item.setActionPayload(objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize action proposal.", exception);
        }
    }

    private static PlayerGameState requirePlayer(GameSession game, int playerSeat) {
        return game.getPlayers().stream()
                .filter(player -> player.getPlayerId() == playerSeat)
                .findFirst()
                .orElseThrow(() -> badRequest("The proposing player seat does not exist."));
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}