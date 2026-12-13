package com.mtg.commander.service;

import com.mtg.commander.dto.OrchestratorDtos.*;
import com.mtg.commander.model.*;
import com.mtg.commander.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsible for assembling context for AI prompts.
 * Gathers game state, player information, memory, and recent events.
 */
@Service
public class ContextAssemblyService {
    private static final Logger LOG = LoggerFactory.getLogger(ContextAssemblyService.class);
    
    private final ActiveGameService activeGames;
    private final PlayerGameStateRepository playerGameStates;
    private final AiMemoryService aiMemoryService;
    private final AiConversationService aiConversationService;

    public ContextAssemblyService(ActiveGameService activeGames,
                                  PlayerGameStateRepository playerGameStates,
                                  AiMemoryService aiMemoryService,
                                  AiConversationService aiConversationService) {
        this.activeGames = activeGames;
        this.playerGameStates = playerGameStates;
        this.aiMemoryService = aiMemoryService;
        this.aiConversationService = aiConversationService;
    }

    /**
     * Assemble complete context for an AI player prompt.
     * 
     * @param currentDecision The decision being delivered
     * @return Complete prompt string for the AI
     */
    @Transactional(readOnly = true)
    public String assembleContext(DecisionView currentDecision) {
        int playerSeat = currentDecision.playerSeat();
        if (playerSeat < 1 || playerSeat > PlayerSeatService.SEAT_COUNT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid player seat.");
        }
        GameSession game = activeGames.getActiveGame();
        if (!game.getId().equals(currentDecision.gameSessionId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Decision does not belong to the active game.");
        }
        
        LOG.debug("Assembling context for player {} in game {}", playerSeat, game.getId());

        // Gather all context components
        GameOverview gameOverview = getGameOverview(game);
        List<BattlefieldCompact> battlefieldSummary = getBattlefieldSummary(game);
        List<RecentEvent> recentEvents = getRecentEvents(game);
        List<String> myHand = getMyHand(game, playerSeat);
        List<String> playableCards = getPlayableCards(game, playerSeat);
        String myManaBase = getMyManaBase(game, playerSeat);
        String longTermSummary = aiConversationService.getSummary(game.getId(), playerSeat);
        String privateNote = aiMemoryService.getNote(playerSeat).content();
        List<ConversationItem> recentConversation = aiConversationService.recentConversation(game.getId(), playerSeat);
        
        // Build the complete context object
        AiContext context = new AiContext(
                gameOverview,
                battlefieldSummary,
                recentEvents,
                myHand,
                playableCards,
                myManaBase,
                longTermSummary,
                privateNote,
                recentConversation,
                currentDecision
        );

        // Format as prompt string
        return formatPrompt(context, playerSeat, currentDecision.decisionReason());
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
    private List<BattlefieldCompact> getBattlefieldSummary(GameSession game) {
        return playerGameStates.findByGameSession_SlotKeyOrderBySeat(game.getSlotKey()).stream()
                .map(playerState -> {
                    // Count permanents by type on the battlefield
                    List<GameCardInstance> battlefield = getBattlefieldCards(playerState.getId());
                    
                    int creatures = 0;
                    int artifacts = 0;
                    int enchantments = 0;
                    int planeswalkers = 0;
                    int battles = 0;
                    
                    for (GameCardInstance card : battlefield) {
                        if (card.isFaceDown()) {
                            continue;
                        }
                        String typeLine = card.getTypeLine();
                        if (typeLine == null) {
                            continue;
                        }
                        
                        if (typeLine.contains("Creature")) {
                            creatures++;
                        }
                        if (typeLine.contains("Artifact")) {
                            artifacts++;
                        }
                        if (typeLine.contains("Enchantment")) {
                            enchantments++;
                        }
                        if (typeLine.contains("Planeswalker")) {
                            planeswalkers++;
                        }
                        if (typeLine.contains("Battle")) {
                            battles++;
                        }
                    }
                    
                    return new BattlefieldCompact(
                            playerState.getPlayerId(), // Note: getPlayerId() returns seat in this codebase
                            creatures,
                            artifacts,
                            enchantments,
                            planeswalkers,
                            battles
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * Get recent events from decision history.
     */
    private List<RecentEvent> getRecentEvents(GameSession game) {
        return List.of();
    }

    /**
     * Get the player's hand (self-scoped only).
     */
    private List<String> getMyHand(GameSession game, int playerSeat) {
        PlayerGameState playerState = playerGameStates.findByGameSession_SlotKeyOrderBySeat(game.getSlotKey())
                .stream().filter(state -> state.getPlayerId() == playerSeat).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "Player state is unavailable for seat " + playerSeat + "."));
        return playerState.getHand().stream().map(GameCardInstance::getName).toList();
    }

    /**
     * Get playable cards from hand (self-scoped only).
     */
    private List<String> getPlayableCards(GameSession game, int playerSeat) {
        // TODO: Implement logic to determine which cards are playable
        // based on mana available, legal targets, etc.
        return null;
    }

    /**
     * Get the player's mana base summary.
     */
    private String getMyManaBase(GameSession game, int playerSeat) {
        // TODO: Calculate mana availability from lands and other sources
        return "Unknown";
    }

    /**
     * Get battlefield cards for a player state.
     */
    private List<GameCardInstance> getBattlefieldCards(Long playerStateId) {
        return playerGameStates.findById(playerStateId)
                .orElseThrow(() -> new IllegalStateException("Player state not found: " + playerStateId))
                .getBattlefield();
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
        
        // Recent Events
        if (!context.recentEvents().isEmpty()) {
            prompt.append("=== RECENT EVENTS ===\n");
            for (RecentEvent event : context.recentEvents()) {
                prompt.append("- ").append(event.description()).append("\n");
            }
            prompt.append("\n");
        }
        
        // Private Information
        prompt.append("=== YOUR PRIVATE INFORMATION ===\n");
        String handStr = context.myHand().isEmpty() ? "[]" : context.myHand().toString();
        prompt.append("Your Hand: ").append(handStr).append("\n");
        
        String playableStr = context.playableCards() == null ? "Unknown" : context.playableCards().toString();
        prompt.append("Playable Cards: ").append(playableStr).append("\n");
        prompt.append("Your Mana Base: ").append(context.myManaBase()).append("\n\n");
        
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
}