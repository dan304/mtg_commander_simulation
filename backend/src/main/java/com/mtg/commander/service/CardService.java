package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CardService {
    
    @Autowired
    private CardRepository cardRepository;
    
    public List<Card> getAllCards() {
        return cardRepository.findAll();
    }
    
    public Optional<Card> getCardById(Long id) {
        return cardRepository.findById(id);
    }

    public Optional<Card> findCardByName(String name) {
        return cardRepository.findFirstByNameOrderByIdAsc(name)
                .or(() -> cardRepository.findFirstByNameStartingWithOrderByIdAsc(name + " // "));
    }
    
    public Card saveCard(Card card) {
        return cardRepository.save(card);
    }
}