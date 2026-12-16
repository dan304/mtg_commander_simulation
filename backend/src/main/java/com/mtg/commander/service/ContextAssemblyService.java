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
import java.util.Map;
import java.util.LinkedHashMap;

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
    private final ObjectMapper objectMapper;

    public ContextAssemblyService(ActiveGameService activeGames,
                                  AiGameInformationService gameInformation,
                                  DecisionHistoryRepository decisionHistory,
                                  AiMemoryService aiMemoryService,
                                  AiConversationService aiConversationService,
                                  ObjectMapper objectMapper) {
        this.activeGames = activeGames;
        this.gameInformation = gameInformation;
        this.decisionHistory = decisionHistory;
        this.aiMemoryService = aiMemoryService;
        this.aiConversationService = aiConversationService;
        this.objectMapper = objectMapper;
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
                currentDecision.decisionReason(), currentDecision);
    }

    @Transactional(readOnly = true)
    public String assembleMessage(Long gameSessionId, int playerSeat, String message) {
        return assemble(gameSessionId, playerSeat, message, null);
    }

    private String assemble(Long gameSessionId, int playerSeat, String message, DecisionView currentDecision) {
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
        List<String> playableCards = getPlayableCards(game, playerSeat);
        String myManaBase = getMyManaBase(game, playerSeat);
        String longTermSummary = aiConversationService.getSummary(game.getId(), playerSeat);
        String privateNote = aiMemoryService.getNote(game.getId(), playerSeat).content();
        List<ConversationItem> recentConversation = aiConversationService.recentConversation(game.getId(), playerSeat);
        
        // Build the complete context object
        AiContext context = new AiContext(
                gameOverview,
                battlefieldSummary,
                List.of(),
                publicPlayers,
                myHand,
                myForetold,
                myDecisions,
                observations,
                playableCards,
                myManaBase,
                longTermSummary,
                privateNote,
                recentConversation,
                currentDecision
        );

        // Format as prompt string
        return formatPrompt(context, playerSeat, message);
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
                stackSize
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
     * Get playable cards from hand (self-scoped only).
     */
    private List<String> getPlayableCards(GameSession game, int playerSeat) {
        PlayerGameState player = game.getPlayers().stream()
                .filter(state -> state.getPlayerId() == playerSeat)
                .findFirst()
                .orElse(null);
        if (player == null) {
            return List.of();
        }
        Map<String, Integer> available = untappedMana(player);
        java.util.List<String> playable = new java.util.ArrayList<>();
        for (GameCardInstance card : player.getHand()) {
            if (card.isFaceDown() || card.getName() == null) {
                continue;
            }
            if (canAffordManaCost(card.getManaCostString(), available, card.isCommander()
                    ? card.getCommanderManaTax() : 0)) {
                playable.add(card.getName());
            }
        }
        return playable;
    }

    /**
     * Get the player's mana base summary.
     */
    private String getMyManaBase(GameSession game, int playerSeat) {
        PlayerGameState player = game.getPlayers().stream()
                .filter(state -> state.getPlayerId() == playerSeat)
                .findFirst()
                .orElse(null);
        if (player == null) {
            return "{}";
        }
        Map<String, Integer> mana = untappedMana(player);
        return asJson(mana);
    }

    private Map<String, Integer> untappedMana(PlayerGameState player) {
        Map<String, Integer> mana = new LinkedHashMap<>();
        for (GameCardInstance land : player.getLands()) {
            if (land.isTapped() || land.isFaceDown()) {
                continue;
            }
            String line = (land.getName() == null ? "" : land.getName()).toLowerCase(Locale.ROOT)
                    + " " + (land.getText() == null ? "" : land.getText()).toLowerCase(Locale.ROOT);
            if (line.contains("plains") || line.contains("{w}") || line.contains("white")) {
                mana.merge("W", 1, Integer::sum);
            } else if (line.contains("island") || line.contains("{u}") || line.contains("blue")) {
                mana.merge("U", 1, Integer::sum);
            } else if (line.contains("swamp") || line.contains("{b}") || line.contains("black")) {
                mana.merge("B", 1, Integer::sum);
            } else if (line.contains("mountain") || line.contains("{r}") || line.contains("red")) {
                mana.merge("R", 1, Integer::sum);
            } else if (line.contains("forest") || line.contains("{g}") || line.contains("green")) {
                mana.merge("G", 1, Integer::sum);
            } else if (line.contains("any color") || line.contains("any colour")) {
                mana.merge("ANY", 1, Integer::sum);
            } else if (line.contains("add {c}") || line.contains("colorless")) {
                mana.merge("C", 1, Integer::sum);
            } else {
                mana.merge("ANY", 1, Integer::sum);
            }
        }
        return mana;
    }

    private boolean canAffordManaCost(String manaCost, Map<String, Integer> available, int commanderTax) {
        if (manaCost == null || manaCost.isBlank()) {
            return true;
        }
        Map<String, Integer> required = new LinkedHashMap<>();
        int generic = 0;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\{([^}]+)}")
                .matcher(manaCost);
        while (matcher.find()) {
            String symbol = matcher.group(1).trim().toUpperCase(Locale.ROOT);
            if (symbol.matches("\\d+")) {
                generic += Integer.parseInt(symbol);
            } else if (symbol.matches("[WUBRGC]")) {
                required.merge(symbol, 1, Integer::sum);
            } else if (symbol.length() == 1) {
                generic++;
            }
        }
        generic += commanderTax;
        int usableColoredAndColorless = available.values().stream().mapToInt(Integer::intValue).sum();
        for (Map.Entry<String, Integer> entry : required.entrySet()) {
            int source = available.getOrDefault(entry.getKey(), 0)
                    + available.getOrDefault("ANY", 0);
            if (source < entry.getValue()) {
                return false;
            }
        }
        int requiredColored = required.values().stream().mapToInt(Integer::intValue).sum();
        return usableColoredAndColorless >= requiredColored + generic;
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
        prompt.append("Recent public game events: Unknown (not recorded).\n\n");
        
        // Private Information
        prompt.append("=== YOUR PRIVATE INFORMATION ===\n");
        prompt.append("Your Hand: ").append(asJson(context.myHand())).append("\n");
        prompt.append("Your face-down foretold cards: ").append(asJson(context.myForetold())).append("\n");
        
        String playableStr = context.playableCards() == null ? "Unknown" : context.playableCards().toString();
        prompt.append("Playable Cards: ").append(playableStr).append("\n");
        prompt.append("Your Mana Base: ").append(context.myManaBase()).append("\n\n");

        prompt.append("=== YOUR PREVIOUSLY REVEALED INFORMATION ===\n");
        prompt.append("Historical observations only; cards may have moved or changed since they were revealed.\n");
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
            prompt.append("Reason: ").append(context.currentDecision().decisionReason()).append("\n\n");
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