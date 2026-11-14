package com.mtg.commander.webapp;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.DeckManager;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.ImportStatsRepository;
import com.mtg.commander.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.*;

@SpringBootApplication
@ComponentScan(basePackages = {"com.mtg.commander"})
@EnableJpaRepositories(basePackages = {"com.mtg.commander"})
@PropertySource("classpath:application.properties")
public class CommanderSimulatorApplication extends SpringBootServletInitializer implements CommandLineRunner {
    
    @Autowired
    private GameService gameService;
    
    @Autowired
    private CardRepository cardRepository;
    
    @Autowired
    private ImportStatsRepository importStatsRepository;
    
    public static void main(String[] args) {
        SpringApplication.run(CommanderSimulatorApplication.class, args);
    }
    
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(CommanderSimulatorApplication.class);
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