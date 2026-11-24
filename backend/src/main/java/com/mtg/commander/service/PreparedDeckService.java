package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.DeckCard;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.repository.PreparedDeckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PreparedDeckService {
    private static final Pattern CARD_LINE = Pattern.compile("^(\\d+)\\s+(.+)$");

    private final CardService cardService;
    private final PreparedDeckRepository preparedDeckRepository;

    public PreparedDeckService(CardService cardService, PreparedDeckRepository preparedDeckRepository) {
        this.cardService = cardService;
        this.preparedDeckRepository = preparedDeckRepository;
    }

    @Transactional(rollbackFor = IOException.class)
    public PreparedDeck importPreparedDeck(InputStream input) throws IOException {
        PreparedDeck deck = new PreparedDeck();
        boolean commanderSection = false;
        boolean commanderDeclared = false;
        boolean commanderFound = false;
        boolean cardSection = false;
        int lineNumber = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            deckLines:
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                switch (line) {
                    case "", "About" -> { }
                    case "Commander" -> {
                        commanderSection = true;
                        commanderDeclared = true;
                        cardSection = true;
                    }
                    case "Deck" -> {
                        commanderSection = false;
                        cardSection = true;
                    }
                    default -> {
                        if (line.startsWith("Name ") || line.startsWith("Name: ")) {
                            deck.setName(line.substring(line.indexOf(' ') + 1).trim());
                            continue;
                        }
                        if (line.startsWith("Sideboard")) {
                            break deckLines;
                        }
                        Matcher match = CARD_LINE.matcher(line);
                        if (!cardSection || !match.matches()) {
                            throw new IllegalArgumentException("Invalid deck line " + lineNumber + ": " + line);
                        }
                        int amount;
                        try {
                            amount = Integer.parseInt(match.group(1));
                        } catch (NumberFormatException error) {
                            throw new IllegalArgumentException("Invalid card quantity on line " + lineNumber, error);
                        }
                        if (amount < 1) {
                            throw new IllegalArgumentException("Card quantity must be positive on line " + lineNumber);
                        }
                        String name = match.group(2).trim();
                        Card card = cardService.findCardByName(name).orElseThrow(() ->
                                new IllegalArgumentException("Card not found in catalog: " + name));
                        DeckCard deckCard = new DeckCard();
                        deckCard.setCard(card);
                        deckCard.setAmount(amount);
                        deckCard.setCommander(commanderSection);
                        deck.addCard(deckCard);
                        commanderFound |= commanderSection;
                    }
                }
            }
        }
        if (deck.getName() == null || deck.getName().isBlank()) {
            throw new IllegalArgumentException("The deck file must contain a name.");
        }
        if (deck.getCardInDeck().isEmpty()) {
            throw new IllegalArgumentException("The deck file contains no cards.");
        }
        if (commanderDeclared && !commanderFound) {
            throw new IllegalArgumentException("The Commander section contains no cards.");
        }
        return preparedDeckRepository.save(deck);
    }
}
