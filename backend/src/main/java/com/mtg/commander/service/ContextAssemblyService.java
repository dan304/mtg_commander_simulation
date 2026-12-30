package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.dto.OrchestratorDtos.*;
import com.mtg.commander.model.*;
import com.mtg.commander.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

/**
 * Service responsible for assembling context for AI prompts.
 * Gathers game state, player information, memory, and recent events.
 */
@Service
public class ContextAssemblyService {
    private static final Logger LOG = LoggerFactory.getLogger(ContextAssemblyService.class);
    
    private final ActiveGameService activeGames;
    private final AiGameInformationService gameInformation;
    private final DecisionHistoryRepository decisionHistory;
    private final AiMemoryService aiMemoryService;
    private final AiConversationService aiConversationService;
    private final PublicGameEventService publicEvents;
    private final ObjectMapper objectMapper;
    private final AiLeaseService leases;
    private final DiscardDecisionService discards;
    private final CommanderReturnService commanders;
    private final LifeActionService life;
    private final CounterActionService counters;

    public ContextAssemblyService(ActiveGameService activeGames,
                                  AiGameInformationService gameInformation,
                                  DecisionHistoryRepository decisionHistory,
                                  AiMemoryService aiMemoryService,
                                  AiConversationService aiConversationService,
                                  PublicGameEventService publicEvents,
                                  ObjectMapper objectMapper,
                                  AiLeaseService leases, DiscardDecisionService discards,
                                  CommanderReturnService commanders, LifeActionService life, CounterActionService counters) {
        this.activeGames = activeGames;
        this.gameInformation = gameInformation;
        this.decisionHistory = decisionHistory;
        this.aiMemoryService = aiMemoryService;
        this.aiConversationService = aiConversationService;
        this.publicEvents = publicEvents;
        this.objectMapper = objectMapper;
        this.leases = leases;
        this.discards = discards;
        this.commanders = commanders;
        this.life = life;
        this.counters = counters;
    }

    /**
     * Assemble complete context for an AI player prompt.
     * 
     * @param currentDecision The decision being delivered
     * @return Complete prompt string for the AI
     */
    @Transactional(readOnly = true)
    public String assembleContext(DecisionView currentDecision) {
        return assemble(currentDecision.gameSessionId(), currentDecision.playerSeat(),
                currentDecision.decisionReason(), currentDecision, null);
    }

    @Transactional(readOnly = true)
    public String assembleMessage(Long gameSessionId, int playerSeat, String message) {
        return assemble(gameSessionId, playerSeat, message, null, null);
    }

    @Transactional(readOnly = true)
    public String assembleMessage(Long gameSessionId, int playerSeat, String message, Long excludedMessageId) {
        return assemble(gameSessionId, playerSeat, message, null, excludedMessageId);
    }

    private String assemble(Long gameSessionId, int playerSeat, String message, DecisionView currentDecision,
                            Long excludedMessageId) {
        if (playerSeat < 1 || playerSeat > PlayerSeatService.SEAT_COUNT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid player seat.");
        }
        GameSession game = activeGames.getActiveGame();
        if (!game.getId().equals(gameSessionId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The request does not belong to the active game.");
        }
        
        LOG.debug("Assembling context for player {} in game {}", playerSeat, game.getId());

        // Gather all context components
        GameOverview gameOverview = getGameOverview(game);
        List<AiGameDtos.PublicPlayerState> publicPlayers = gameInformation.publicSnapshot(game);
        List<BattlefieldCompact> battlefieldSummary = getBattlefieldSummary(publicPlayers);
        List<AiGameDtos.PrivateCard> myHand = gameInformation.handForPlayer(game, playerSeat);
        List<AiGameDtos.PrivateCard> myForetold = gameInformation.foretoldForPlayer(game, playerSeat);
        List<PrivateObservation> observations = aiMemoryService.getRecentRevealedInformation(game.getId(), playerSeat)
                .stream().map(observation -> new PrivateObservation(observation.sourceCardName(),
                        observation.targetSeat(), observation.turnNumber(), observation.zone(), observation.cardName(),
                        observation.cardText(), observation.manaCost(), observation.typeLine(),
                        observation.observedAt())).toList();
        List<DecisionHistoryView> myDecisions = decisionHistory
                .findByGameSessionIdAndPlayerSeatOrderByResolvedAtDescIdDesc(game.getId(), playerSeat,
                        PageRequest.of(0, 10)).stream()
                .map(item -> new DecisionHistoryView(item.getId(), item.getGameSessionId(), item.getTurnNumber(),
                        item.getPhase(), item.getPlayerSeat(), item.getDecisionType(), item.getDecisionReason(),
                        item.getDecisionText(), item.getResult(), item.getRejectionReason(),
                        item.getCreatedAt(), item.getResolvedAt()))
                .toList();
        boolean usesMtgMana = "MTG".equalsIgnoreCase(gameOverview.manaRule());
        List<ManaPayment.ManaSource> myManaBase = usesMtgMana ? getMyManaBase(game, playerSeat) : List.of();
        String longTermSummary = aiConversationService.getSummary(game.getId(), playerSeat);
        String privateNote = aiMemoryService.getNote(game.getId(), playerSeat).content();
        List<ConversationItem> recentConversation = excludedMessageId == null
                ? aiConversationService.recentConversation(game.getId(), playerSeat)
                : aiConversationService.recentConversation(game.getId(), playerSeat, excludedMessageId);
        
        // Build the complete context object
        AiContext context = new AiContext(
                gameOverview,
                battlefieldSummary,
                publicEvents.recent(game.getId()),
                publicPlayers,
                myHand,
                myForetold,
                myDecisions,
                observations,
                usesMtgMana ? gameInformation.playableCardCandidatesForPlayer(game, playerSeat) : List.of(),
                myManaBase,
                longTermSummary,
                privateNote,
                recentConversation,
                currentDecision
        );

        // Format as prompt string
        return formatPrompt(context, playerSeat, message)
                + "\n=== YOUR ACTIVE LIBRARY PREVIEWS ===\n"
                + asJson(leases.libraryPreviews(game.getId(), playerSeat)) + "\n"
                + "=== YOUR PENDING SCRY ACTIONS ===\n"
                + asJson(leases.pendingScryActions(game.getId(), playerSeat)) + "\n"
                + "=== YOUR PENDING SURVEIL ACTIONS ===\n"
                + asJson(leases.pendingSurveilActions(game.getId(), playerSeat)) + "\n"
                + "=== YOUR PENDING DRAW OFFERS ===\n"
                + asJson(leases.pendingDrawActions(game.getId(), playerSeat)) + "\n"
                + "=== YOUR PENDING LIFE OFFERS ===\n"
                + asJson(life.pending(game.getSlotKey(), playerSeat)) + "\n"
                + "=== YOUR PENDING COUNTER OFFERS ===\n"
                + asJson(counters.pending(game.getSlotKey(), playerSeat)) + "\n"
                + "=== YOUR PENDING DISCARD ACTIONS ===\n"
                + asJson(discards.pending(game.getSlotKey(), playerSeat)) + "\n"
                + "=== YOUR PENDING COMMANDER RETURN ACTIONS ===\n"
                + asJson(commanders.pending(game.getSlotKey(), playerSeat)) + "\n"
                + "=== YOUR PENDING SEARCH ACTIONS ===\n"
                + asJson(leases.pendingSearchActions(game.getId(), playerSeat)) + "\n"
                + "=== YOUR ACTIVE SEARCH PREVIEWS ===\n"
                + asJson(leases.searchPreviews(game.getId(), playerSeat)) + "\n"
                + AiActionCallService.instructions(game, playerSeat);
    }

    /**
     * Get game overview information.
     */
    private GameOverview getGameOverview(GameSession game) {
        Integer activePlayerSeat = game.getCurrentPlayer() != null
                ? game.getCurrentPlayer().getPlayerId() : null;
        
        // TODO: Calculate stack size from actual stack state
        Integer stackSize = null;

        return new GameOverview(
                game.getTurnNumber(),
                activePlayerSeat,
                game.getCurrentPhase(),
                stackSize,
                game.getGameMode(),
                game.getPlayerCount(),
                game.getStartingLife(),
                game.getManaRule() == null || game.getManaRule().isBlank() ? "MTG" : game.getManaRule(),
                game.getPeaceTimeTurns()
        );
    }

    /**
     * Get compact battlefield summary for all players.
     */
    private List<BattlefieldCompact> getBattlefieldSummary(List<AiGameDtos.PublicPlayerState> players) {
        return players.stream().map(player -> new BattlefieldCompact(player.player().playerId(),
                countType(player.battlefield(), "creature"), countType(player.battlefield(), "artifact"),
                countType(player.battlefield(), "enchantment"), countType(player.battlefield(), "planeswalker"),
                countType(player.battlefield(), "battle"))).toList();
    }

    private int countType(List<AiGameDtos.Card> cards, String type) {
        return (int) cards.stream().filter(card -> !card.faceDown() && card.typeLine() != null
                && card.typeLine().toLowerCase(Locale.ROOT).contains(type)).count();
    }

    /**
     * Get the player's mana base summary.
     */
    private List<ManaPayment.ManaSource> getMyManaBase(GameSession game, int playerSeat) {
        PlayerGameState player = game.getPlayers().stream()
                .filter(state -> state.getPlayerId() == playerSeat)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found in game."));
        return ManaPayment.availableSources(player.getLands(), player.getBattlefield(), player.getLifePoints(),
                ManaPayment.commanderColours(player.getCommander()));
    }

    /**
     * Format the complete context as a prompt string.
     */
    private String formatPrompt(AiContext context, int playerSeat, String userMessage) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("You are Player ").append(playerSeat).append(".\n");
        prompt.append("You are participating in an MTG Commander game.\n\n");
        prompt.append("Propose your choice to the administrator. Do not execute actions; the administrator reviews them.\n\n");
        
        // Public Game State
        prompt.append("=== PUBLIC GAME STATE ===\n");
        prompt.append("Turn: ").append(context.gameOverview().turnNumber())
              .append(", Phase: ").append(context.gameOverview().currentPhase()).append("\n");
        prompt.append("Active Player: ").append(context.gameOverview().activePlayerSeat() == null
                ? "Unknown" : context.gameOverview().activePlayerSeat()).append("\n");
        prompt.append("Game mode: ").append(context.gameOverview().gameMode())
              .append(", Players: ").append(context.gameOverview().playerCount())
              .append(", Starting life: ").append(context.gameOverview().startingLife())
              .append(", Mana rule: ").append(context.gameOverview().manaRule())
              .append(", Peace time turns: ").append(context.gameOverview().peaceTimeTurns()).append("\n");
        prompt.append("Stack Size: ").append(context.gameOverview().stackSize() == null
                ? "Unknown" : context.gameOverview().stackSize()).append("\n\n");
        
        // Battlefield Summary
        prompt.append("=== BATTLEFIELD SUMMARY (face-down cards excluded) ===\n");
        for (BattlefieldCompact bf : context.battlefieldSummary()) {
            prompt.append("Player ").append(bf.playerSeat()).append(": ");
            prompt.append(bf.creatureCount()).append(" creatures, ");
            prompt.append(bf.artifactCount()).append(" artifacts, ");
            prompt.append(bf.enchantmentCount()).append(" enchantments");
            if (bf.planeswalkerCount() > 0) {
                prompt.append(", ").append(bf.planeswalkerCount()).append(" planeswalkers");
            }
            if (bf.battleCount() > 0) {
                prompt.append(", ").append(bf.battleCount()).append(" battles");
            }
            prompt.append("\n");
        }
        prompt.append("\n");

        prompt.append("=== PUBLIC SAVED GAME STATE ===\n");
        prompt.append("Each player's hand and library are represented by counts only. ")
                .append("Face-down cards are placeholders.\n");
        prompt.append(asJson(context.publicPlayers())).append("\n");
        prompt.append("=== RECENT PUBLIC EVENTS ===\n");
        prompt.append("Only recorded events are shown; manual game moves may be missing. ")
                .append("Admin entries are reports, not independently verified actions.\n");
        prompt.append(asJson(context.recentEvents())).append("\n\n");
        
        // Private Information
        prompt.append("=== YOUR PRIVATE INFORMATION ===\n");
        prompt.append("Your Hand: ").append(asJson(context.myHand())).append("\n");
        prompt.append("Your face-down foretold cards: ").append(asJson(context.myForetold())).append("\n");
        
        if ("MTG".equalsIgnoreCase(context.gameOverview().manaRule())) {
            prompt.append("Playable Cards (mana estimate, independently assessed): ")
                    .append(asJson(context.playableCards())).append("\n");
            prompt.append("These are estimates, not legal-action checks. Land drops, timing, additional and alternative ")
                    .append("costs, mana already in a pool and other unsupported abilities are not verified; ")
                    .append("X is estimated as zero and life is not paid for Phyrexian mana.\n");
            prompt.append("Your estimated available mana sources: ").append(asJson(context.myManaBase())).append("\n");
            prompt.append("Each source can be tapped once; its options are alternatives, not additive. ")
                    .append("lifeCost is damage from the source; creatureSpellOnly limits that option. ")
                    .append("Unrecognized abilities are omitted.\n\n");
        } else {
            prompt.append("Playable cards and mana availability: Unknown (mana rule is not supported by the estimator).\n\n");
        }

        prompt.append("=== YOUR PREVIOUSLY REVEALED INFORMATION ===\n");
        prompt.append("Historical observations only; cards may have moved or changed since they were revealed. "
                + "Memories become outdated and disappear after 4 turns.\n");
        for (PrivateObservation observation : context.myObservations()) {
            prompt.append("- Turn ").append(observation.turnNumber()).append(", player ")
                    .append(observation.targetSeat()).append(", zone ").append(asJson(observation.zone()))
                    .append(", source ").append(asJson(observation.sourceCardName()))
                    .append(", observed ").append(observation.observedAt())
                    .append("; card: ").append(asJson(observation.cardName()))
                    .append("; type: ").append(asJson(observation.typeLine()))
                    .append("; cost: ").append(asJson(observation.manaCost()))
                    .append("; text: ").append(asJson(observation.cardText())).append("\n");
        }
        prompt.append("\n");

        prompt.append("=== YOUR RECENT DECISION REVIEWS ===\n");
        prompt.append("These are review records, not evidence that game actions were executed.\n");
        for (DecisionHistoryView decision : context.myRecentDecisions()) {
            prompt.append("- Turn ").append(decision.turnNumber()).append(", ").append(decision.phase())
                    .append(", ").append(decision.decisionType()).append(", result ").append(decision.result())
                    .append("; request: ").append(asJson(decision.decisionReason()))
                    .append("; response: ").append(asJson(decision.decisionText()))
                    .append("; rejection reason: ").append(asJson(decision.rejectionReason()))
                    .append("; resolved: ").append(decision.resolvedAt()).append("\n");
        }
        prompt.append("\n");
        
        // Memory
        prompt.append("=== YOUR MEMORY ===\n");
        if (context.longTermSummary() != null && !context.longTermSummary().isEmpty()) {
            prompt.append("Long-term Strategy:\n").append(context.longTermSummary()).append("\n\n");
        }
        if (context.privateNote() != null && !context.privateNote().isEmpty()) {
            prompt.append("Private Note:\n").append(context.privateNote()).append("\n\n");
        }
        
        // Recent Conversation
        if (!context.recentConversation().isEmpty()) {
            prompt.append("=== RECENT CONVERSATION ===\n");
            for (ConversationItem item : context.recentConversation()) {
                prompt.append(item.sender()).append(": ").append(item.message()).append("\n");
            }
            prompt.append("\n");
        }
        
        // Current Decision
        if (context.currentDecision() != null) {
            prompt.append("=== CURRENT DECISION ===\n");
            prompt.append("Type: ").append(context.currentDecision().decisionType()).append("\n");
            prompt.append("Reason: ").append(context.currentDecision().decisionReason()).append("\n");
            if (context.currentDecision().choiceOptions() != null
                    && !context.currentDecision().choiceOptions().isEmpty()) {
                prompt.append("Choose exactly ONE of these options. Respond with exactly two actions: "
                        + "CHOOSE_OPTION {\"optionNumber\":N,\"reasoning\":\"why\"} and the request the option names, "
                        + "using exactly the option's values.\n")
                        .append(ChoiceDecisions.describe(context.currentDecision().choiceOptions()));
            }
            prompt.append("\n");
        }
        
        // User Message
        prompt.append("Admin: ").append(userMessage).append("\n");
        prompt.append("You: ");
        
        return prompt.toString();
    }

    private String asJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize AI decision context.", e);
        }
    }
}