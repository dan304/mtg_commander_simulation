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
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

@Entity
@Table(name = "player_game_states", uniqueConstraints = {
        @UniqueConstraint(name = "uq_player_state_seat", columnNames = {"game_session_id", "seat"}),
        @UniqueConstraint(name = "uq_player_state_player", columnNames = {"game_session_id", "player_id"})
})
public class PlayerGameState {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_session_id", nullable = false)
    private GameSession gameSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Column(nullable = false)
    private int seat;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "human_player", nullable = false)
    private boolean humanPlayer = true;

    @Column(name = "life_points", nullable = false)
    private int lifePoints = 40;

    @Column(name = "poison_counters", nullable = false)
    private int poisonCounters;

    @Column(name = "maximum_hand_size")
    private Integer maximumHandSize = 7;

    public Integer getMaximumHandSize() {
        return maximumHandSize;
    }

    public void setMaximumHandSize(Integer maximumHandSize) {
        this.maximumHandSize = maximumHandSize;
    }

    @Column(name = "mulligan_count", nullable = false)
    private int mulliganCount;

    @Column(name = "mulligan_status", nullable = false, length = 20)
    private String mulliganStatus = "NONE";

    @Column(name = "mulligan_kept", nullable = false)
    private boolean mulliganKept;

    @Column(name = "mulligan_choice", columnDefinition = "text")
    private String mulliganChoice;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commander_instance_id")
    private GameCardInstance commander;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prepared_deck_id")
    private PreparedDeck preparedDeck;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "player_deck", joinColumns = @JoinColumn(name = "player_state_id"),
            inverseJoinColumns = @JoinColumn(name = "card_instance_id", unique = true))
    @OrderColumn(name = "position")
    private List<GameCardInstance> deck = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "player_hand", joinColumns = @JoinColumn(name = "player_state_id"),
            inverseJoinColumns = @JoinColumn(name = "card_instance_id", unique = true))
    @OrderColumn(name = "position")
    private List<GameCardInstance> hand = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "player_graveyard", joinColumns = @JoinColumn(name = "player_state_id"),
            inverseJoinColumns = @JoinColumn(name = "card_instance_id", unique = true))
    @OrderColumn(name = "position")
    private List<GameCardInstance> graveyard = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "player_battlefield", joinColumns = @JoinColumn(name = "player_state_id"),
            inverseJoinColumns = @JoinColumn(name = "card_instance_id", unique = true))
    @OrderColumn(name = "position")
    private List<GameCardInstance> battlefield = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "player_exile", joinColumns = @JoinColumn(name = "player_state_id"),
            inverseJoinColumns = @JoinColumn(name = "card_instance_id", unique = true))
    @OrderColumn(name = "position")
    private List<GameCardInstance> exiled = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "player_lands", joinColumns = @JoinColumn(name = "player_state_id"),
            inverseJoinColumns = @JoinColumn(name = "card_instance_id", unique = true))
    @OrderColumn(name = "position")
    private List<GameCardInstance> lands = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "player_command_zone", joinColumns = @JoinColumn(name = "player_state_id"),
            inverseJoinColumns = @JoinColumn(name = "card_instance_id", unique = true))
    @OrderColumn(name = "position")
    private List<GameCardInstance> commandZone = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "player_commander_damage", joinColumns = @JoinColumn(name = "player_state_id"))
    @MapKeyColumn(name = "opponent_player_id")
    @Column(name = "damage", nullable = false)
    private Map<Integer, Integer> commanderDamageByPlayerId = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "player_floating_mana", joinColumns = @JoinColumn(name = "player_state_id"))
    @MapKeyColumn(name = "colour", length = 1)
    @Column(name = "amount", nullable = false)
    private Map<String, Integer> floatingMana = new HashMap<>();

    @Column(name = "floating_mana_expires", nullable = false)
    private boolean floatingManaExpires = true;

    public boolean isFloatingManaExpires() {
        return floatingManaExpires;
    }

    public void setFloatingManaExpires(boolean floatingManaExpires) {
        this.floatingManaExpires = floatingManaExpires;
    }

    public void expireFloatingMana() {
        if (floatingManaExpires) {
            setFloatingMana(new HashMap<>());
        }
    }

    public Map<String, Integer> getFloatingMana() {
        return floatingMana;
    }

    public void addFloatingMana(String colour, int amount) {
        String key = floatingManaColour(colour);
        if (amount < 0) {
            throw new IllegalArgumentException("Floating mana must not be negative.");
        }
        floatingMana.merge(key, amount, Math::addExact);
    }

    public void addFloatingMana(Map.Entry<String, Integer> manaToAdd) {
        if (manaToAdd == null || manaToAdd.getValue() == null) {
            throw new IllegalArgumentException("A mana colour and amount are required.");
        }
        addFloatingMana(manaToAdd.getKey(), manaToAdd.getValue());
    }

    public void setFloatingMana(Map<String, Integer> mana) {
        Map<String, Integer> normalized = normalizeFloatingMana(mana);
        floatingMana.clear();
        floatingMana.putAll(normalized);
    }

    public static Map<String, Integer> normalizeFloatingMana(Map<String, Integer> mana) {
        if (mana == null) {
            throw new IllegalArgumentException("A mana map is required.");
        }
        Map<String, Integer> normalized = new HashMap<>();
        for (Map.Entry<String, Integer> entry : mana.entrySet()) {
            if (entry.getValue() == null || entry.getValue() < 0) {
                throw new IllegalArgumentException("Floating mana amounts must be nonnegative integers.");
            }
            normalized.merge(floatingManaColour(entry.getKey()), entry.getValue(), Math::addExact);
        }
        return normalized;
    }

    private static String floatingManaColour(String colour) {
        String key = colour == null ? "" : colour.trim().toUpperCase(Locale.ROOT);
        if (!key.matches("[WUBRGC]")) {
            throw new IllegalArgumentException("Mana colours must be W, U, B, R, G or C (colourless).");
        }
        return key;
    }

    public Long getId() {
        return id;
    }
    public GameSession getGameSession() {
        return gameSession;
    }
    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
    }
    public Player getPlayer() {
        return player;
    }
    public void setPlayer(Player player) {
        this.player = player;
    }
    public int getPlayerId() {
        return seat;
    }
    public void setPlayerId(int seat) {
        this.seat = seat;
    }
    public String getDisplayName() {
        return displayName;
    }
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    public boolean isHumanPlayer() {
        return humanPlayer;
    }
    public void setHumanPlayer(boolean humanPlayer) {
        this.humanPlayer = humanPlayer;
    }
    public int getLifePoints() {
        return lifePoints;
    }
    public void setLifePoints(int lifePoints) {
        this.lifePoints = lifePoints;
    }
    public int getPoisonCounters() {
        return poisonCounters;
    }
    public void setPoisonCounters(int poisonCounters) {
        this.poisonCounters = poisonCounters;
    }
    public int getMulliganCount() {
        return mulliganCount;
    }
    public void setMulliganCount(int mulliganCount) {
        this.mulliganCount = mulliganCount;
    }
    public String getMulliganStatus() {
        return mulliganStatus;
    }
    public void setMulliganStatus(String mulliganStatus) {
        this.mulliganStatus = mulliganStatus;
    }
    public boolean isMulliganKept() {
        return mulliganKept;
    }
    public void setMulliganKept(boolean mulliganKept) {
        this.mulliganKept = mulliganKept;
    }
    public String getMulliganChoice() {
        return mulliganChoice;
    }
    public void setMulliganChoice(String mulliganChoice) {
        this.mulliganChoice = mulliganChoice;
    }
    public GameCardInstance getCommander() {
        return commander;
    }
    public void setCommander(GameCardInstance commander) {
        this.commander = commander;
    }
    public PreparedDeck getPreparedDeck() {
        return preparedDeck;
    }
    public void setPreparedDeck(PreparedDeck preparedDeck) {
        this.preparedDeck = preparedDeck;
    }
    public List<GameCardInstance> getDeck() {
        return deck;
    }
    public List<GameCardInstance> getHand() {
        return hand;
    }
    public List<GameCardInstance> getGraveyard() {
        return graveyard;
    }
    public List<GameCardInstance> getBattlefield() {
        return battlefield;
    }
    public List<GameCardInstance> getExiled() {
        return exiled;
    }
    public List<GameCardInstance> getLands() {
        return lands;
    }
    public List<GameCardInstance> getCommandZone() {
        return commandZone;
    }
    public Map<Integer, Integer> getCommanderDamageByPlayerId() {
        return commanderDamageByPlayerId;
    }
}
