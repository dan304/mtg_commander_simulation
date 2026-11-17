package com.mtg.commander.repository;

import com.mtg.commander.model.Card;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class CardRepository {
    
    private final Map<Long, Card> cards = new ConcurrentHashMap<>();
    private final Map<String, Card> sfyllIdIndex = new ConcurrentHashMap<>();
    private long nextId = 1;
    
    public CardRepository() {
        // Create dummy cards for testing
        createDummyCards();
    }
    
    private void createDummyCards() {
        // Card 1 - Creature with 1/1 power/toughness
        Card card1 = new Card("Card 1");
        card1.setManaAsString("{R}");
        card1.setText("Tap: Add 1 mana of any colour");
        card1.setType(Set.of(com.mtg.commander.model.CardType.CREATURE));
        card1.setColour(Arrays.asList(com.mtg.commander.model.Colour.RED));
        card1.setPermanent(true);
        
        // Creature specific fields
        if (card1.getType().contains(com.mtg.commander.model.CardType.CREATURE)) {
            // We'll set up creature-specific data in the CreatureCard subclass, but we can store this info here too
        }
        
        card1.setId(nextId++);
        cards.put(card1.getId(), card1);
        if (card1.getSfyllId() != null && !card1.getSfyllId().isEmpty()) {
            sfyllIdIndex.put(card1.getSfyllId(), card1);
        }
        
        // Card 2 - Instant
        Card card2 = new Card("Card 2");
        card2.setManaAsString("{U}");
        card2.setText("Tap target creature");
        card2.setType(Set.of(com.mtg.commander.model.CardType.INSTANT));
        card2.setColour(Arrays.asList(com.mtg.commander.model.Colour.BLUE));
        card2.setPermanent(false);
        
        card2.setId(nextId++);
        cards.put(card2.getId(), card2);
        if (card2.getSfyllId() != null && !card2.getSfyllId().isEmpty()) {
            sfyllIdIndex.put(card2.getSfyllId(), card2);
        }
        
        // Card 3 - Aura Enchantment
        Card card3 = new Card("Card 3");
        card3.setManaAsString("{G}");
        card3.setText("Add +2/+2 to target creature");
        card3.setType(Set.of(com.mtg.commander.model.CardType.ENCHANTMENT));
        card3.setColour(Arrays.asList(com.mtg.commander.model.Colour.GREEN));
        card3.setPermanent(true);
        
        card3.setId(nextId++);
        cards.put(card3.getId(), card3);
        if (card3.getSfyllId() != null && !card3.getSfyllId().isEmpty()) {
            sfyllIdIndex.put(card3.getSfyllId(), card3);
        }
    }
    
    public Card findById(Long id) {
        return cards.get(id);
    }
    
    public Card findBySfyllId(String sfyllId) {
        return sfyllIdIndex.get(sfyllId);
    }
    
    public List<Card> findAll() {
        return new ArrayList<>(cards.values());
    }
    
    public Card save(Card card) {
        if (card.getId() == null) {
            card.setId(nextId++);
        }
        
        // Handle Sryfall ID indexing
        if (card.getSfyllId() != null && !card.getSfyllId().isEmpty()) {
            sfyllIdIndex.put(card.getSfyllId(), card);
        }
        
        cards.put(card.getId(), card);
        return card;
    }

    public List<Card> saveAll(Iterable<Card> cardsToSave) {
        List<Card> savedCards = new ArrayList<>();
        for (Card card : cardsToSave) {
            savedCards.add(save(card));
        }
        return savedCards;
    }
    
    public void deleteById(Long id) {
        Card card = cards.get(id);
        if (card != null && card.getSfyllId() != null && !card.getSfyllId().isEmpty()) {
            sfyllIdIndex.remove(card.getSfyllId());
        }
        cards.remove(id);
    }
    
    public void deleteAll() {
        cards.clear();
        sfyllIdIndex.clear();
    }
}