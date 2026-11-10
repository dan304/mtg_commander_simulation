package com.mtg.commander.model;

import java.util.*;

public class DeckManager {
    private static final int DECK_SIZE = 99;
    
    // 4 decks, one for each player (1-4)
    private List<Card>[] decks;
    
    @SuppressWarnings("unchecked")
    public DeckManager() {
        this.decks = new List[5]; // Index 0 unused, players 1-4
        for (int i = 1; i <= 4; i++) {
            this.decks[i] = new ArrayList<>(DECK_SIZE);
        }
    }
    
    /**
     * Populates decks with test cards for demonstration purposes
     */
    public void populateWithTestCards(List<Card> testCards) {
        // Create 99 copies of each test card and distribute among 4 players
        int totalCards = testCards.size();
        
        for (int playerId = 1; playerId <= 4; playerId++) {
            for (int i = 0; i < DECK_SIZE; i++) {
                // Distribute cards from test set to player decks
                int cardIndex = i % totalCards;
                Card originalCard = testCards.get(cardIndex);
                
                // Create a copy of the card for this deck
                Card cardCopy = new Card(originalCard.getName());
                cardCopy.setId(null); // Reset ID so it's unique
                cardCopy.setManaAsString(originalCard.getManaAsString());
                cardCopy.setText(originalCard.getText());
                cardCopy.setType(originalCard.getType());
                cardCopy.setColour(new ArrayList<>(originalCard.getColour()));
                
                this.decks[playerId].add(cardCopy);
            }
        }
    }
    
    /**
     * Shuffles a player's deck using current time as seed
     * @param playerId The player ID (1-4)
     */
    public void shuffleDeck(int playerId) {
        if (playerId < 1 || playerId > 4) {
            throw new IllegalArgumentException("Player ID must be between 1 and 4");
        }
        
        Collections.shuffle(decks[playerId], new Random(System.currentTimeMillis()));
    }
    
    /**
     * Draws a card from the top of a player's deck
     * @param playerId The player ID (1-4)
     * @return The drawn card or null if deck is empty
     */
    public Card drawFromDeck(int playerId) {
        if (playerId < 1 || playerId > 4) {
            throw new IllegalArgumentException("Player ID must be between 1 and 4");
        }
        
        List<Card> playerDeck = decks[playerId];
        if (playerDeck.isEmpty()) {
            return null;
        }
        
        return playerDeck.remove(playerDeck.size() - 1);
    }
    
    /**
     * Adds a card to the top of a player's deck
     * @param playerId The player ID (1-4)
     * @param card The card to add
     */
    public void addToTopOfDeck(int playerId, Card card) {
        if (playerId < 1 || playerId > 4) {
            throw new IllegalArgumentException("Player ID must be between 1 and 4");
        }
        
        decks[playerId].add(card);
    }
    
    /**
     * Adds a card to the bottom of a player's deck
     * @param playerId The player ID (1-4)
     * @param card The card to add
     */
    public void addToBottomOfDeck(int playerId, Card card) {
        if (playerId < 1 || playerId > 4) {
            throw new IllegalArgumentException("Player ID must be between 1 and 4");
        }
        
        decks[playerId].add(0, card);
    }
    
    /**
     * Gets the size of a player's deck
     * @param playerId The player ID (1-4)
     * @return The number of cards in the deck
     */
    public int getDeckSize(int playerId) {
        if (playerId < 1 || playerId > 4) {
            throw new IllegalArgumentException("Player ID must be between 1 and 4");
        }
        
        return decks[playerId].size();
    }
    
    /**
     * Gets a card from a specific position in a player's deck
     * @param playerId The player ID (1-4)
     * @param index The position in the deck (0 = top card)
     * @return The card at that position or null if invalid index
     */
    public Card getCardFromDeck(int playerId, int index) {
        if (playerId < 1 || playerId > 4) {
            throw new IllegalArgumentException("Player ID must be between 1 and 4");
        }
        
        List<Card> playerDeck = decks[playerId];
        if (index < 0 || index >= playerDeck.size()) {
            return null;
        }
        
        return playerDeck.get(index);
    }
    
    /**
     * Clears a player's deck
     * @param playerId The player ID (1-4)
     */
    public void clearDeck(int playerId) {
        if (playerId < 1 || playerId > 4) {
            throw new IllegalArgumentException("Player ID must be between 1 and 4");
        }
        
        decks[playerId].clear();
    }
    
    /**
     * Adds multiple cards to a player's deck
     * @param playerId The player ID (1-4)
     * @param cards The list of cards to add
     */
    public void addCardsToDeck(int playerId, List<Card> cards) {
        if (playerId < 1 || playerId > 4) {
            throw new IllegalArgumentException("Player ID must be between 1 and 4");
        }
        
        decks[playerId].addAll(cards);
    }
    
    /**
     * Gets all cards in a player's deck
     * @param playerId The player ID (1-4)
     * @return A copy of the player's deck
     */
    public List<Card> getPlayerDeck(int playerId) {
        if (playerId < 1 || playerId > 4) {
            throw new IllegalArgumentException("Player ID must be between 1 and 4");
        }
        
        return new ArrayList<>(decks[playerId]);
    }
}