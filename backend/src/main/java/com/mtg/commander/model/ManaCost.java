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
}