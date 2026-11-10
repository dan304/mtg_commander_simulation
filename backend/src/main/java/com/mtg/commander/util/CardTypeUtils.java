package com.mtg.commander.util;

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
}