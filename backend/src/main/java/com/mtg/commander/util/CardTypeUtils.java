package com.mtg.commander.util;

import com.mtg.commander.dto.GameStateDto.CardInstanceDto;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.GameCardInstance;

import java.util.Arrays;
import java.util.List;

public class CardTypeUtils {
    
    /**
     * List of known card types for easy maintenance and expansion
     */
    public static final List<String> KNOWN_CARD_TYPES = Arrays.asList(
        "Creature", "Instant", "Sorcery", "Enchantment", 
        "Artifact", "Land", "Planeswalker", "Legendary"
    );

    public static final List<String> BASIC_TYPES = List.of("Plains", "Island", "Swamp", "Mountain", "Forest");

    /**
     * Checks if given card is of Type Land (contains, not exclusively)
     */
    public static boolean isLand(CardInstanceDto instanceDto) {
        return instanceDto.typeLine().contains("Land");
    }

    /**
     * Checks if given card is of Type Land (contains, not exclusively)
     */
    public static boolean isLand(Card card) {
        return card.getTypeLine().contains("Land");
    }

    /**
     * Checks if given card is of Type Land (contains, not exclusively)
     */
    public static boolean isLand(GameCardInstance gameCardInstance) {
        return gameCardInstance.getTypeLine().contains("Land");
    }

    /**
     * Checks if given card is one of the 5 Basic Lands (exclusively)
     */
    public static boolean isBasicLand(GameCardInstance gameCardInstance) {
        return BASIC_TYPES.contains(gameCardInstance.getName());
    }
}