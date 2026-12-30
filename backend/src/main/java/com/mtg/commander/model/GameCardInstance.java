package com.mtg.commander.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "game_card_instances")
public class GameCardInstance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catalog_card_id")
    private Card catalogCard;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_state_id", nullable = false)
    private PlayerGameState owner;

    @Column(nullable = false)
    private String name;

    @Column(name = "oracle_text", columnDefinition = "text")
    private String text;

    @Column(name = "mana_cost", length = 100)
    private String manaCostString;

    @Column(name = "type_line", length = 255)
    private String typeLine;

    @Column(length = 40)
    private String power;

    @Column(length = 40)
    private String toughness;

    @ElementCollection
    @CollectionTable(name = "game_card_instance_colours",
            joinColumns = @JoinColumn(name = "card_instance_id"))
    @Column(name = "colour", nullable = false, length = 20)
    private List<String> colours = new ArrayList<>();

    @Column(nullable = false)
    private boolean tapped;

    @Column(name = "summoning_sick", nullable = false)
    private boolean summoningSick;

    @Column(name = "is_token", nullable = false)
    private boolean token;

    @Column(name = "is_legendary", nullable = false)
    private boolean legendary;

    @Column(name = "temporary_token", nullable = false)
    private boolean temporaryToken;

    @Column(name = "is_commander", nullable = false)
    private boolean commander;

    @Column(name = "in_exile", nullable = false)
    private boolean inExile;

    @Column(name = "in_graveyard", nullable = false)
    private boolean inGraveyard;

    @Column(name = "can_be_played_from_exile", nullable = false)
    private boolean canBePlayedFromExile;

    @Column(name = "can_be_played_from_graveyard", nullable = false)
    private boolean canBePlayedFromGraveyard;

    @Column(name = "in_exile_playable", nullable = false)
    private boolean inExilePlayable;

    @Column(name = "face_down", nullable = false)
    private boolean faceDown;

    @Column(nullable = false)
    private boolean foretold;

    // Null for single-faced cards; otherwise whether the front (true) or back (false) face is shown.
    @Column(name = "front_face")
    private Boolean frontFace;

    @Column(name = "commander_mana_tax", nullable = false)
    private int commanderManaTax;

    @Column(name = "planeswalker_loyalty", nullable = false)
    private int planeswalkerLoyalty;

    @Column(name = "power_increase_from_text", nullable = false)
    private int powerIncreaseFromText;

    @Column(name = "toughness_increase_from_text", nullable = false)
    private int toughnessIncreaseFromText;

    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GameCardCounter> counters = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "game_card_attachments",
            joinColumns = @JoinColumn(name = "attached_to_id"),
            inverseJoinColumns = @JoinColumn(name = "attached_card_id", unique = true))
    private Set<GameCardInstance> attachedCards = new HashSet<>();

    @Transient
    private ManaCost manaCostDetail;

    public Long getId() {
        return id;
    }

    public Card getCatalogCard() {
        return catalogCard;
    }

    public void setCatalogCard(Card catalogCard) {
        this.catalogCard = catalogCard;
    }

    public PlayerGameState getOwner() {
        return owner;
    }

    public void setOwner(PlayerGameState owner) {
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getManaCostString() {
        return manaCostString;
    }

    public void setManaCostString(String manaCostString) {
        this.manaCostString = manaCostString;
        this.manaCostDetail = null;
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

    public List<String> getColours() {
        return colours;
    }

    // The table's primary key allows each colour only once per card instance.
    public void setColours(Collection<String> newColours) {
        colours.clear();
        if (newColours != null) {
            newColours.stream().filter(java.util.Objects::nonNull).distinct().forEach(colours::add);
        }
    }

    public boolean isTapped() {
        return tapped;
    }

    public void setTapped(boolean tapped) {
        this.tapped = tapped;
    }

    public boolean isSummoningSick() {
        return summoningSick;
    }

    public void setSummoningSick(boolean summoningSick) {
        this.summoningSick = summoningSick;
    }

    public boolean isToken() {
        return token;
    }

    public void setToken(boolean token) {
        this.token = token;
    }

    public boolean isLegendary() {
        return legendary;
    }

    public void setLegendary(boolean legendary) {
        this.legendary = legendary;
    }

    public boolean isTemporaryToken() {
        return temporaryToken;
    }

    public void setTemporaryToken(boolean temporaryToken) {
        this.temporaryToken = temporaryToken;
    }

    public boolean isCommander() {
        return commander;
    }

    public void setCommander(boolean commander) {
        this.commander = commander;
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

    public boolean isInExilePlayable() {
        return inExilePlayable;
    }

    public void setInExilePlayable(boolean inExilePlayable) {
        this.inExilePlayable = inExilePlayable;
    }

    public boolean isFaceDown() {
        return faceDown;
    }

    public Boolean getFrontFace() {
        return frontFace;
    }

    public void setFrontFace(Boolean frontFace) {
        this.frontFace = frontFace;
    }

    /** Shows the requested side, else the stored one; single-faced cards have no side. */
    public void syncFace(Boolean requested) {
        if (catalogCard == null || !catalogCard.isDoubleFaced()) {
            frontFace = null;
            return;
        }
        applyFace(!Boolean.FALSE.equals(requested == null ? frontFace : requested));
    }

    public void resetToFrontFace() {
        if (catalogCard != null && catalogCard.isDoubleFaced()) {
            applyFace(true);
        }
    }

    /** Makes the given side of a double-faced card the one that counts for gameplay. */
    public void applyFace(boolean front) {
        Card.Face face = catalogCard.face(front);
        frontFace = front;
        name = face.name();
        text = face.text();
        manaCostString = face.manaCost();
        manaCostDetail = null;
        typeLine = face.typeLine();
        power = face.power();
        toughness = face.toughness();
    }

    public String shownImagePath() {
        if (catalogCard == null) {
            return null;
        }
        return Boolean.FALSE.equals(frontFace) ? catalogCard.getBackImagePath() : catalogCard.getImagePath();
    }

    public void setFaceDown(boolean faceDown) {
        this.faceDown = faceDown;
        if (!faceDown) {
            foretold = false;
        }
    }

    public boolean isForetold() {
        return foretold;
    }

    public void setForetold(boolean foretold) {
        this.foretold = foretold;
        if (foretold) {
            faceDown = true;
        }
    }

    public int getCommanderManaTax() {
        return commanderManaTax;
    }

    public void setCommanderManaTax(int commanderManaTax) {
        if (commanderManaTax < 0) {
            throw new IllegalArgumentException("Negative commander tax");
        }
        this.commanderManaTax = commanderManaTax;
    }

    public int getPlaneswalkerLoyalty() {
        return planeswalkerLoyalty;
    }

    public void setPlaneswalkerLoyalty(int planeswalkerLoyalty) {
        this.planeswalkerLoyalty = planeswalkerLoyalty;
    }

    public int getPowerIncreaseFromText() {
        return powerIncreaseFromText;
    }

    public void setPowerIncreaseFromText(int powerIncreaseFromText) {
        this.powerIncreaseFromText = powerIncreaseFromText;
    }

    public int getToughnessIncreaseFromText() {
        return toughnessIncreaseFromText;
    }

    public void setToughnessIncreaseFromText(int toughnessIncreaseFromText) {
        this.toughnessIncreaseFromText = toughnessIncreaseFromText;
    }

    public List<GameCardCounter> getCounters() {
        return counters;
    }

    public Set<GameCardInstance> getAttachedCards() {
        return attachedCards;
    }

    /** Commander tax is only due when the card is cast from the command zone. */
    public ManaCost getManaCost(boolean castFromCmdZone) {
        if (manaCostDetail == null) {
            // A back face without a printed cost is free; only commander tax applies.
            boolean freeBackFace = Boolean.FALSE.equals(frontFace)
                    && (manaCostString == null || manaCostString.isBlank());
            manaCostDetail = ManaCost.parse(freeBackFace ? "{0}" : manaCostString);
        }
        manaCostDetail.setCommanderTax(commander && castFromCmdZone ? commanderManaTax : 0);
        return manaCostDetail;
    }
}
