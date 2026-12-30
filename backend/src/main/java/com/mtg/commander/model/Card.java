package com.mtg.commander.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import java.util.*;

@Entity
@Table(name = "cards")
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    @Column(name = "alternative_title")
    private String alternativeTitle;
    private boolean permanent;
    @Column(name = "mana_as_string", length = 100)
    private String manaAsString;
    @Column(columnDefinition = "text")
    private String text;
    @Column(name = "scryfall_id")
    private String sfyllId;
    @Column(name = "oracle_id")
    private String oracleId;
    @Column(name = "normal_image_uri", columnDefinition = "text")
    private String normalImageUri;
    @Column(name = "image_path", length = 500)
    private String imagePath;
    @Column(name = "type_line", length = 255)
    private String typeLine;
    @Column(length = 40)
    private String power;
    @Column(length = 40)
    private String toughness;
    // Back face of transform / modal double-faced cards; all null for single-faced cards.
    @Column(name = "back_name")
    private String backName;
    @Column(name = "back_mana_cost", length = 100)
    private String backManaCost;
    @Column(name = "back_text", columnDefinition = "text")
    private String backText;
    @Column(name = "back_type_line", length = 255)
    private String backTypeLine;
    @Column(name = "back_power", length = 40)
    private String backPower;
    @Column(name = "back_toughness", length = 40)
    private String backToughness;
    @Column(name = "back_image_uri", columnDefinition = "text")
    private String backImageUri;
    @Column(name = "back_image_path", length = 500)
    private String backImagePath;
    
    @Transient
    private ManaCost mana;
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "card_type_links",
            joinColumns = @JoinColumn(name = "card_id"),
            inverseJoinColumns = @JoinColumn(name = "card_type_id")
    )
    private Set<CardType> type;
    
    // Loaded with a separate select: joining it together with the eager type set repeats each colour per type.
    @Fetch(FetchMode.SELECT)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "card_colours", joinColumns = @JoinColumn(name = "card_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "colour")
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

    public String getScryfallId() {
        return sfyllId;
    }

    public void setScryfallId(String scryfallId) {
        this.sfyllId = scryfallId;
    }

    public String getOracleId() {
        return oracleId;
    }

    public void setOracleId(String oracleId) {
        this.oracleId = oracleId;
    }

    public String getNormalImageUri() {
        return normalImageUri;
    }

    public void setNormalImageUri(String normalImageUri) {
        this.normalImageUri = normalImageUri;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getTypeLine() {
        return typeLine;
    }

    public void setTypeLine(String typeLine) {
        this.typeLine = typeLine;
    }

    public String getPower() {
        return power;
    }

    public void setPower(String power) {
        this.power = power;
    }

    public String getToughness() {
        return toughness;
    }

    public void setToughness(String toughness) {
        this.toughness = toughness;
    }
    
    public String getBackName() {
        return backName;
    }

    public void setBackName(String backName) {
        this.backName = backName;
    }

    public String getBackManaCost() {
        return backManaCost;
    }

    public void setBackManaCost(String backManaCost) {
        this.backManaCost = backManaCost;
    }

    public String getBackText() {
        return backText;
    }

    public void setBackText(String backText) {
        this.backText = backText;
    }

    public String getBackTypeLine() {
        return backTypeLine;
    }

    public void setBackTypeLine(String backTypeLine) {
        this.backTypeLine = backTypeLine;
    }

    public String getBackPower() {
        return backPower;
    }

    public void setBackPower(String backPower) {
        this.backPower = backPower;
    }

    public String getBackToughness() {
        return backToughness;
    }

    public void setBackToughness(String backToughness) {
        this.backToughness = backToughness;
    }

    public String getBackImageUri() {
        return backImageUri;
    }

    public void setBackImageUri(String backImageUri) {
        this.backImageUri = backImageUri;
    }

    public String getBackImagePath() {
        return backImagePath;
    }

    public void setBackImagePath(String backImagePath) {
        this.backImagePath = backImagePath;
    }

    public boolean isDoubleFaced() {
        return backName != null;
    }

    /** The values of one side of a double-faced card. The catalog stores both sides joined with " // ". */
    public Face face(boolean front) {
        if (!front) {
            return new Face(backName, backText, backManaCost, backTypeLine, backPower, backToughness, backImagePath);
        }
        return new Face(firstPart(name), frontPart(text, backText), frontPart(manaAsString, backManaCost),
                firstPart(typeLine), power, toughness, imagePath);
    }

    private static String firstPart(String value) {
        return value == null ? null : value.split(" // ", 2)[0];
    }

    // Blank faces are left out of the joined value, so only strip the back value when it is actually there.
    private static String frontPart(String joined, String back) {
        if (joined == null || back == null || back.isBlank()) {
            return joined;
        }
        if (joined.equals(back)) {
            return "";
        }
        return joined.endsWith(" // " + back) ? joined.substring(0, joined.length() - back.length() - 4) : joined;
    }

    public record Face(String name, String text, String manaCost, String typeLine, String power, String toughness,
            String imagePath) {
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
                if ("CREATURE".equalsIgnoreCase(cardType.getName())) {
                    return true;
                }
            }
        }
        return false;
    }
}