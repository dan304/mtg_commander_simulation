package com.mtg.commander.model;

import jakarta.persistence.Transient;

public class CreatureCard extends Card {
    private CreatureType creatureType;
    private boolean hasAdventureOrPrepared;
    
    @Transient
    private boolean adventureUsed;
    
    @Transient
    private boolean preparedActive;
    
    @Transient
    private boolean summoningSick;
    
    @Transient
    private boolean isCommander;
    
    // Constructors
    public CreatureCard() {
        super();
    }
    
    public CreatureCard(String name) {
        super(name);
    }
    
    // Getters and setters
    public CreatureType getCreatureType() {
        return creatureType;
    }
    
    public void setCreatureType(CreatureType creatureType) {
        this.creatureType = creatureType;
    }
    
    public boolean hasAdventureOrPrepared() {
        return hasAdventureOrPrepared;
    }
    
    public void setHasAdventureOrPrepared(boolean hasAdventureOrPrepared) {
        this.hasAdventureOrPrepared = hasAdventureOrPrepared;
    }
    
    public boolean isAdventureUsed() {
        return adventureUsed;
    }
    
    public void setAdventureUsed(boolean adventureUsed) {
        this.adventureUsed = adventureUsed;
    }
    
    public boolean isPreparedActive() {
        return preparedActive;
    }
    
    public void setPreparedActive(boolean preparedActive) {
        this.preparedActive = preparedActive;
    }
    
    public boolean isSummoningSick() {
        return summoningSick;
    }
    
    public void setSummoningSick(boolean summoningSick) {
        this.summoningSick = summoningSick;
    }
    
    public boolean isCommander() {
        return isCommander;
    }
    
    public void setCommander(boolean commander) {
        isCommander = commander;
    }
}