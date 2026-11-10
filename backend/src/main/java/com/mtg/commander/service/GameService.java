package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.DeckManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameService {
    
    private final DeckManager deckManager;
    
    @Autowired
    public GameService(DeckManager deckManager) {
        this.deckManager = deckManager;
    }
    
    /**
     * Initializes a player's deck with cards from a file
     * @param playerId The player ID (1-4)
     * @param deckFilePath Path to the deck file
     */
    public void loadDeck(int playerId, String deckFilePath) {
        // In a real implementation, this would read from a file
        // and populate the deck with Card objects
        System.out.println("Loading deck for player " + playerId + " from: " + deckFilePath);
    }
    
    /**
     * Shuffles a player's deck
     * @param playerId The player ID (1-4)
     */
    public void shuffleDeck(int playerId) {
        deckManager.shuffleDeck(playerId);
    }
    
    /**
     * Draws a card from a player's deck
     * @param playerId The player ID (1-4)
     * @return The drawn card or null if deck is empty
     */
    public Card drawCard(int playerId) {
        return deckManager.drawFromDeck(playerId);
    }
    
    /**
     * Gets the size of a player's deck
     * @param playerId The player ID (1-4)
     * @return Number of cards in the deck
     */
    public int getDeckSize(int playerId) {
        return deckManager.getDeckSize(playerId);
    }
    
    /**
     * Populates decks with test cards for demonstration purposes
     */
    public void populateDecksWithTestCards(List<Card> testCards) {
        deckManager.populateWithTestCards(testCards);
    }
}