package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Session-independent settings of one of the four seats: human flag and the AI api key. */
@Entity
@Table(name = "player_seats")
public class PlayerSeat {
    @Id
    @Column(name = "seat_number")
    private int seatNumber;

    @Column(nullable = false)
    private boolean human = true;

    @Column(name = "api_key", nullable = false, unique = true)
    private String apiKey;

    @Column(name = "ollama_model")
    private String ollamaModel;

    @Column(name = "pin_enabled", nullable = false)
    private boolean pinEnabled;

    @Column(name = "pin_hash", length = 255)
    private String pinHash;

    @Column(name = "admin_controlled", nullable = false)
    private boolean adminControlled;

    protected PlayerSeat() {
    }

    public PlayerSeat(int seatNumber, String apiKey) {
        this.seatNumber = seatNumber;
        this.apiKey = apiKey;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public boolean isHuman() {
        return human;
    }

    public void setHuman(boolean human) {
        this.human = human;
        if (!human) {
            this.adminControlled = false;
        }
    }

    public boolean isAdminControlled() {
        return adminControlled;
    }

    public void setAdminControlled(boolean adminControlled) {
        this.adminControlled = adminControlled;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getOllamaModel() {
        return ollamaModel;
    }

    public void setOllamaModel(String ollamaModel) {
        this.ollamaModel = ollamaModel;
    }

    public boolean isPinEnabled() {
        return pinEnabled;
    }

    public void setPinEnabled(boolean pinEnabled) {
        this.pinEnabled = pinEnabled;
    }

    public String getPinHash() {
        return pinHash;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }
}
