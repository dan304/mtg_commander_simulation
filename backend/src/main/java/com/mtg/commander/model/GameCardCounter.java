package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "game_card_counters", uniqueConstraints = {
        @UniqueConstraint(name = "uq_game_card_counter", columnNames = {"card_instance_id", "counter_type", "counter_name"})
})
public class GameCardCounter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_instance_id", nullable = false)
    private GameCardInstance card;

    @Column(name = "counter_type", nullable = false, length = 40)
    private String type;

    @Column(name = "counter_name", nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private int amount;

    protected GameCardCounter() {
    }

    public GameCardCounter(GameCardInstance card, String type, String name, int amount) {
        this.card = card;
        this.type = type;
        this.name = name;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public GameCardInstance getCard() {
        return card;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
