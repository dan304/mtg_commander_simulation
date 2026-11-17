package com.mtg.commander.model;

import java.util.*;

public class ManaCost {
    private int colorless;
    private Map<String, Integer> coloredMana;
    private Set<String> alternativeCosts;
    private boolean phyrexian;
    private boolean canPayWithLife;
    
    public ManaCost() {
        this.coloredMana = new HashMap<>();
        this.alternativeCosts = new HashSet<>();
    }
    
    // Getters and setters
    public int getColorless() {
        return colorless;
    }
    
    public void setColorless(int colorless) {
        this.colorless = colorless;
    }
    
    public Map<String, Integer> getColoredMana() {
        return coloredMana;
    }
    
    public void setColoredMana(Map<String, Integer> coloredMana) {
        this.coloredMana = coloredMana;
    }
    
    public Set<String> getAlternativeCosts() {
        return alternativeCosts;
    }
    
    public void setAlternativeCosts(Set<String> alternativeCosts) {
        this.alternativeCosts = alternativeCosts;
    }
    
    public boolean isPhyrexian() {
        return phyrexian;
    }
    
    public void setPhyrexian(boolean phyrexian) {
        this.phyrexian = phyrexian;
    }
    
    public boolean canPayWithLife() {
        return canPayWithLife;
    }
    
    public void setCanPayWithLife(boolean canPayWithLife) {
        this.canPayWithLife = canPayWithLife;
    }
    
    /**
     * Calculates the cost in life and remaining mana if all phyrexian mana 
     * is paid with 2 life each
     * @return A String where the first vlaue is life cost , second value colored ManaCost, and third value is remaining colorless mana cost
     */
    public String calculateLifeAndRemainingManaCost() {
        int lifeCost = 0;
        Map<String, Integer> remainingMana = new HashMap<>();
        
        // Copy existing colored mana
        for (Map.Entry<String, Integer> entry : this.coloredMana.entrySet()) {
            String key = entry.getKey();
            int count = entry.getValue();
            
            if (key.endsWith("/P")) {
                // Phyrexian mana - 2 life per unit
                lifeCost += count * 2;

            } else {
                // Regular mana - no life cost, just add to remaining
                remainingMana.put(key, count);
            }
        }
        
        // Calculate colorless mana (no life cost)
        int remainingColorless = this.colorless;

        StringBuilder coloredString = new StringBuilder();
        remainingMana.forEach((key, value) -> {
            for (int i = 0; i < value; i++) {
                coloredString.append("{").append(key).append("}");
            }
        });

        return "LP -" + lifeCost + ", colored: " + coloredString + ", colorless: " + remainingColorless;
    }
}
