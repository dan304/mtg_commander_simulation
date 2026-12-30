package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.DeckCard;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.dto.PreparedDeckUsageDto;
import com.mtg.commander.dto.PreparedDeckDetailsDto;
import com.mtg.commander.dto.PreparedDeckSummaryDto;
import com.mtg.commander.dto.PreparedDeckUpdateDto;
import com.mtg.commander.repository.PreparedDeckRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class PreparedDeckService {
    private static final Pattern CARD_LINE = Pattern.compile("^(\\d+)\\s+(.+)$");

    private final CardService cardService;
    private final PreparedDeckRepository preparedDeckRepository;
    private final Path artDirectory;

    public PreparedDeckService(CardService cardService, PreparedDeckRepository preparedDeckRepository,
                               @Value("${card-arts.directory:art-images}") String artDirectory) {
        this.cardService = cardService;
        this.preparedDeckRepository = preparedDeckRepository;
        this.artDirectory = Path.of(artDirectory).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<PreparedDeckSummaryDto> findAll() {
        return preparedDeckRepository.findAllByOrderByNameAscIdAsc().stream()
                .map(deck -> new PreparedDeckSummaryDto(deck.getId(), deck.getName(), deck.getDescription(),
                        commanderNames(deck)))
                .toList();
    }

    private static String commanderNames(PreparedDeck deck) {
        String names = deck.getCardInDeck().stream()
                .filter(DeckCard::isCommander)
                .map(deckCard -> deckCard.getCard().getName())
                .collect(Collectors.joining(" / "));
        return names.isEmpty() ? null : names;
    }

    @Transactional(readOnly = true)
    public PreparedDeckDetailsDto findDetails(Long id) {
        PreparedDeck deck = findDeck(id);
        List<PreparedDeckDetailsDto.DeckCardDto> cards = deck.getCardInDeck().stream()
                .map(deckCard -> new PreparedDeckDetailsDto.DeckCardDto(
                        deckCard.getId(), deckCard.getCard().getName(), deckCard.getAmount(),
                        deckCard.isCommander(), isBasicLand(deckCard.getCard()),
                        CardArtPaths.existingFilename(artDirectory, deckCard.getCard().getImagePath()),
                        CardArtPaths.existingFilename(artDirectory, deckCard.getCard().getBackImagePath())))
                .toList();
        return new PreparedDeckDetailsDto(deck.getId(), deck.getName(), deck.getDescription(), cards);
    }

    private static boolean isBasicLand(Card card) {
        Set<String> names = card.getType() == null ? Set.of() : card.getType().stream()
                .map(type -> type.getName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        return names.contains("basic") && names.contains("land");
    }

    @Transactional
    public PreparedDeckDetailsDto updateDetails(Long id, PreparedDeckUpdateDto request) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deck name must not be blank.");
        }
        PreparedDeck deck = findDeck(id);
        if (request.cards() != null) {
            applyCardChanges(deck, request.cards());
        }
        deck.setName(request.name().trim());
        deck.setDescription(request.description());
        return findDetails(deck.getId());
    }

    private void applyCardChanges(PreparedDeck deck, List<PreparedDeckUpdateDto.CardAmount> remaining) {
        Map<Long, Integer> amounts = new HashMap<>();
        for (PreparedDeckUpdateDto.CardAmount entry : remaining) {
            amounts.put(entry.id(), entry.amount());
        }
        for (DeckCard deckCard : deck.getCardInDeck()) {
            Integer amount = amounts.get(deckCard.getId());
            if (amount == null) {
                if (deckCard.isCommander()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The commander cannot be removed from the deck.");
                }
            } else if (amount != deckCard.getAmount()) {
                if (amount < 1 || !isBasicLand(deckCard.getCard())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Only the amount of basic lands can be changed (minimum 1): " + deckCard.getCard().getName());
                }
                deckCard.setAmount(amount);
            }
        }
        deck.getCardInDeck().removeIf(deckCard -> !amounts.containsKey(deckCard.getId()));
    }

    @Transactional(readOnly = true)
    public PreparedDeckUsageDto findUsage(Long id) {
        findDeck(id);
        List<String> players = new ArrayList<>();
        Set<String> sessions = new LinkedHashSet<>();
        for (PlayerGameState state : preparedDeckRepository.findUsages(id)) {
            if (state.getGameSession().isDefaultTemplate()) {
                players.add(state.getDisplayName());
            } else {
                sessions.add(state.getGameSession().getSessionTitle());
            }
        }
        return new PreparedDeckUsageDto(players, List.copyOf(sessions));
    }

    @Transactional
    public void deleteDeck(Long id) {
        PreparedDeck deck = findDeck(id);
        preparedDeckRepository.detachFromPlayerStates(id);
        preparedDeckRepository.delete(deck);
    }

    private PreparedDeck findDeck(Long id) {
        return preparedDeckRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Prepared deck not found: " + id));
    }

    private String nextGenericName() {
        Pattern generic = Pattern.compile("^Deck-(\\d+)$");
        int max = preparedDeckRepository.findAll().stream()
                .map(existing -> generic.matcher(existing.getName() == null ? "" : existing.getName()))
                .filter(Matcher::matches)
                .mapToInt(matcher -> Integer.parseInt(matcher.group(1)))
                .max().orElse(0);
        return "Deck-" + (max + 1);
    }

    @Transactional(rollbackFor = IOException.class)
    public PreparedDeck importPreparedDeck(InputStream input) throws IOException {
        PreparedDeck deck = new PreparedDeck();
        boolean commanderSection = false;
        boolean commanderDeclared = false;
        boolean commanderFound = false;
        boolean cardSection = false;
        boolean afterBlank = false;
        boolean sideboardSection = false;
        boolean sideboardHasCards = false;
        int lineNumber = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                switch (line) {
                    case "" -> {
                        if (sideboardSection && sideboardHasCards) {
                            sideboardSection = false;
                            commanderSection = true;
                            commanderDeclared = true;
                        } else {
                            afterBlank = true;
                        }
                    }
                    case "About" -> { }
                    case "SIDEBOARD:", "Sideboard:", "Sideboard", "SIDEBOARD" -> {
                        sideboardSection = true;
                        cardSection = true;
                        afterBlank = false;
                    }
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
                        Matcher match = CARD_LINE.matcher(line);
                        if (!match.matches()) {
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
                        if (afterBlank && !cardSection) {
                            cardSection = true;
                        }
                        if (afterBlank && cardSection && !sideboardSection && !commanderSection && !deck.getCardInDeck().isEmpty()) {
                            commanderSection = true;
                            commanderDeclared = true;
                        }
                        afterBlank = false;
                        if (sideboardSection) {
                            // Sideboard cards are not part of the 100-card deck
                            sideboardHasCards = true;
                            continue;
                        }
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
            deck.setName(nextGenericName());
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
