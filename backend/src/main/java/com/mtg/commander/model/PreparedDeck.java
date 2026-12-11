package com.mtg.commander.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Entity
@Table(name = "prepared_decks")
public class PreparedDeck {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @OneToMany(mappedBy = "preparedDeck", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeckCard> cardInDeck = new ArrayList<>();

    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public List<DeckCard> getCardInDeck() {
        return cardInDeck;
    }

    public void setCardInDeck(List<DeckCard> cards) {
        List<DeckCard> replacement = new ArrayList<>(cards);
        cardInDeck.forEach(card -> card.setPreparedDeck(null));
        cardInDeck.clear();
        for (DeckCard card : replacement) {
            card.setPreparedDeck(this);
            cardInDeck.add(card);
        }
    }

    public void addCard(DeckCard card) {
        card.setPreparedDeck(this);
        cardInDeck.add(card);
    }

    public void addCommander(DeckCard commander) {
        commander.setPreparedDeck(this);
        cardInDeck.add(commander);
    }

    public int getCardCount() {
        return cardInDeck.stream().mapToInt(DeckCard::getAmount).sum();
    }

    public List<Card> getCards() {
        return cardInDeck.stream()
                .flatMap(card -> IntStream.range(0, card.getAmount()).mapToObj(index -> card.getCard()))
                .toList();
    }
}
