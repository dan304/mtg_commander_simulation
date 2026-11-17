package com.mtg.commander.model;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "cards")
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String alternativeTitle;
    private boolean permanent;
    private String manaAsString;
    private String text; // Added card effect text
    private String sfyllId; // Added Sryfall ID field
    
    @Embedded
    private ManaCost mana;
    
    @ElementCollection
    @CollectionTable(name = "card_types")
    @Enumerated(EnumType.STRING)
    private Set<CardType> type;
    
    @ElementCollection
    @CollectionTable(name = "card_colours")
    @Enumerated(EnumType.STRING)
    private List<Colour> colour;
    
    // These are per-game values; keep catalog cards immutable and persist them on game-card instances.
    @Transient
    private boolean inExile;
    
    @Transient
    private boolean inGraveyard;
    
    @Transient
    private boolean canBePlayedFromExile;
    
    @Transient
    private boolean canBePlayedFromGraveyard;
    
    @Transient
    private Set<Counter> counters;
    
    @Transient
    private boolean tapped;
    
    @Transient
    private boolean isToken;
    
    @Transient
    private Set<Card> attachedEquipmentOrAuras;
    
    // Constructors
    public Card() {
        this.type = new HashSet<>();
        this.colour = new ArrayList<>();
        this.counters = new HashSet<>();
        this.attachedEquipmentOrAuras = new HashSet<>();
    }
    
    public Card(String name) {
        this();
        this.name = name;
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getAlternativeTitle() {
        return alternativeTitle;
    }
    
    public void setAlternativeTitle(String alternativeTitle) {
        this.alternativeTitle = alternativeTitle;
    }
    
    public boolean isPermanent() {
        return permanent;
    }
    
    public void setPermanent(boolean permanent) {
        this.permanent = permanent;
    }
    
    public String getManaAsString() {
        return manaAsString;
    }
    
    public void setManaAsString(String manaAsString) {
        this.manaAsString = manaAsString;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public String getSfyllId() {
        return sfyllId;
    }
    
    public void setSfyllId(String sfyllId) {
        this.sfyllId = sfyllId;
    }
    
    public ManaCost getMana() {
        return mana;
    }
    
    public void setMana(ManaCost mana) {
        this.mana = mana;
    }
    
    public Set<CardType> getType() {
        return type;
    }
    
    public void setType(Set<CardType> type) {
        this.type = type;
    }
    
    public List<Colour> getColour() {
        return colour;
    }
    
    public void setColour(List<Colour> colour) {
        this.colour = colour;
    }
    
    public boolean isInExile() {
        return inExile;
    }
    
    public void setInExile(boolean inExile) {
        this.inExile = inExile;
    }
    
    public boolean isInGraveyard() {
        return inGraveyard;
    }
    
    public void setInGraveyard(boolean inGraveyard) {
        this.inGraveyard = inGraveyard;
    }
    
    public boolean isCanBePlayedFromExile() {
        return canBePlayedFromExile;
    }
    
    public void setCanBePlayedFromExile(boolean canBePlayedFromExile) {
        this.canBePlayedFromExile = canBePlayedFromExile;
    }
    
    public boolean isCanBePlayedFromGraveyard() {
        return canBePlayedFromGraveyard;
    }
    
    public void setCanBePlayedFromGraveyard(boolean canBePlayedFromGraveyard) {
        this.canBePlayedFromGraveyard = canBePlayedFromGraveyard;
    }
    
    public Set<Counter> getCounters() {
        return counters;
    }
    
    public void setCounters(Set<Counter> counters) {
        this.counters = counters;
    }
    
    public boolean isTapped() {
        return tapped;
    }
    
    public void setTapped(boolean tapped) {
        this.tapped = tapped;
    }
    
    public boolean isToken() {
        return isToken;
    }
    
    public void setToken(boolean token) {
        isToken = token;
    }
    
    public Set<Card> getAttachedEquipmentOrAuras() {
        return attachedEquipmentOrAuras;
    }
    
    public void setAttachedEquipmentOrAuras(Set<Card> attachedEquipmentOrAuras) {
        this.attachedEquipmentOrAuras = attachedEquipmentOrAuras;
    }
    
    /**
     * Checks if this card is a creature based on its type line
     * @return true if the card contains "Creature" in its types
     */
    public boolean isCreature() {
        if (type != null) {
            for (CardType cardType : type) {
                if (cardType.name().equalsIgnoreCase("CREATURE")) {
                    return true;
                }
            }
        }
        return false;
    }
}