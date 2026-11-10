package com.mtg.commander;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.DeckManager;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.*;

@SpringBootApplication
public class CommanderSimulatorApplication implements CommandLineRunner {
    
    @Autowired
    private GameService gameService;
    
    @Autowired
    private CardRepository cardRepository;
    
    public static void main(String[] args) {
        SpringApplication.run(CommanderSimulatorApplication.class, args);
    }
    
    @Override
    public void run(String... args) throws Exception {
        // Initialize decks with test cards if they're empty
        List<Card> allCards = cardRepository.findAll();
        if (allCards.size() > 0) {
            gameService.populateDecksWithTestCards(allCards);
        }
    }
}