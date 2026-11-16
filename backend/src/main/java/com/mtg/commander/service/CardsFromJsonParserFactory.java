package com.mtg.commander.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.CreatureCard;
import com.mtg.commander.model.ManaCost;
import com.mtg.commander.model.Colour;
import com.mtg.commander.model.CardType;

import java.io.*;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CardsFromJsonParserFactory {
    
    private static final int BATCH_SIZE = 1000;
    
    // Static set to track all discovered creature types
    private static final Set<String> discoveredCreatureTypes = new HashSet<>();
    
    /**
     * Parses a JSONL file containing card data and converts it to our Card objects
     * @param inputFile Path to the input JSONL file
     * @param outputFile Path to the output JSON file
     * @throws IOException if there's an error reading or writing files
     */
    public static Set<Card> parseAndConvertJsonFile(String inputFile, String outputFile) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        List<Card> convertedCards = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                if (line.trim().isEmpty()) continue;
                
                try {
                    JsonNode rootNode = objectMapper.readTree(line);
                    
                    // Extract card data from JSON
                    Card card = convertJsonToCard(rootNode);
                    if (card != null) {
                        convertedCards.add(card);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        
        // Print discovered creature types
        System.out.println("Discovered Creature Types:");
        for (String type : discoveredCreatureTypes) {
            System.out.println("- " + type);
        }

        // Write the converted cards to output file, only for testing / confirmation purposes
        writeConvertedCardsToFile(convertedCards, outputFile);

        return new HashSet<>(convertedCards);
    }
    
    /**
     * Parses a specific batch of lines from JSONL file and converts them to Card objects
     * @param inputFile Path to the input JSONL file
     * @param startLine Starting line number (0-based)
     * @param batchSize Number of lines to process
     * @throws IOException if there's an error reading the file
     */
    public static Set<Card> parseBatchFromFile(String inputFile, int startLine, int batchSize) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        List<Card> convertedCards = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            int lineNumber = 0;
            
            // Skip to startLine
            while (lineNumber < startLine && (line = reader.readLine()) != null) {
                lineNumber++;
            }
            
            // Process batchSize lines or until end of file
            int linesProcessed = 0;
            while (linesProcessed < batchSize && (line = reader.readLine()) != null) {
                lineNumber++;
                linesProcessed++;
                
                if (line.trim().isEmpty()) continue;
                
                try {
                    JsonNode rootNode = objectMapper.readTree(line);
                    
                    // Extract card data from JSON
                    Card card = convertJsonToCard(rootNode);
                    if (card != null) {
                        convertedCards.add(card);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        
        return new HashSet<>(convertedCards);
    }
    
    /**
     * Converts a JSON node from the input file into our Card object
     * @param node The JSON node representing a card
     * @return A Card object or null if conversion fails
     */
    private static Card convertJsonToCard(JsonNode node) {
        try {
            // Extract basic fields
            String name = node.has("name") ? node.get("name").asText() : "Unknown";
            String oracleText = node.has("oracle_text") ? node.get("oracle_text").asText() : "";
            String manaCost = node.has("mana_cost") ? node.get("mana_cost").asText() : "";
            String typeLine = node.has("type_line") ? node.get("type_line").asText() : "";
            String scryfallId = node.has("id") ? node.get("id").asText() : "";
            
            // Create base card
            Card card = new Card(name);
            card.setManaAsString(manaCost);
            card.setText(oracleText);
            card.setSfyllId(scryfallId);
            
            // Parse and set type information from type_line
            parseTypeLine(card, typeLine);
            
            // Parse mana cost
            parseManaCost(card, manaCost);
            
            return card;
        } catch (Exception e) {
            System.err.println("Error converting card: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Parses the type_line field to extract card types and creature types
     * @param card The card to update
     * @param typeLine The type line from JSON
     */
    private static void parseTypeLine(Card card, String typeLine) {
        Set<CardType> types = new HashSet<>();
        
        // Parse card types (CREATURE, INSTANT, SORCERY, etc.)
        if (typeLine.contains("Creature")) {
            types.add(CardType.CREATURE);
            
            // Extract creature subtypes from the type line
            String[] parts = typeLine.split("\\s+");
            
            for (String part : parts) {
                if (!part.equals("Creature") &&
                    !part.equals("Legendary") && !part.equals("Artifact") &&
                    !part.equals("Enchantment") && !part.equals("Instant") &&
                    !part.equals("Sorcery") && !part.equals("Land") &&
                    !part.equals("Planeswalker")) {
                    // Add to discovered creature types
                    discoveredCreatureTypes.add(part);
                }
            }
        }
        if (typeLine.contains("Instant")) {
            types.add(CardType.INSTANT);
        }
        if (typeLine.contains("Sorcery")) {
            types.add(CardType.SORCERY);
        }
        if (typeLine.contains("Enchantment")) {
            types.add(CardType.ENCHANTMENT);
        }
        if (typeLine.contains("Artifact")) {
            types.add(CardType.ARTIFACT);
        }
        if (typeLine.contains("Land")) {
            types.add(CardType.LAND);
        }
        if (typeLine.contains("Planeswalker")) {
            types.add(CardType.PLANESWALKER);
        }
        if (typeLine.contains("Legendary")) {
            types.add(CardType.LEGENDARY);
        }
        
        card.setType(types);
    }
    
    /**
     * Parses the mana cost string into our ManaCost object
     * @param card The card to update
     * @param manaCost The mana cost string from JSON
     */
    private static void parseManaCost(Card card, String manaCost) {
        // Create a new ManaCost object
        ManaCost mana = new ManaCost();
        
        if (manaCost == null || manaCost.isEmpty()) {
            card.setMana(mana);
            return;
        }
        
        // Extract colorless cost (numbers at the beginning)
        int colorless = 0;
        StringBuilder remaining = new StringBuilder();
        boolean inNumber = false;
        int numberStart = -1;
        
        for (int i = 0; i < manaCost.length(); i++) {
            char c = manaCost.charAt(i);
            if (Character.isDigit(c)) {
                if (!inNumber) {
                    numberStart = i;
                    inNumber = true;
                }
            } else {
                if (inNumber) {
                    colorless = Integer.parseInt(manaCost.substring(numberStart, i));
                    inNumber = false;
                }
                remaining.append(c);
            }
        }
        
        // Handle trailing numbers
        if (inNumber && numberStart != -1) {
            colorless = Integer.parseInt(manaCost.substring(numberStart));
        }
        
        mana.setColorless(colorless);
        
        // Parse colored mana costs
        Map<String, Integer> coloredMana = new HashMap<>();
        StringBuilder currentSymbol = new StringBuilder();
        
        for (int i = 0; i < remaining.length(); i++) {
            char c = remaining.charAt(i);
            
            if (c == '{') {
                currentSymbol.setLength(0); // Clear the buffer
            } else if (c == '}') {
                String symbol = currentSymbol.toString();
                coloredMana.put(symbol, coloredMana.getOrDefault(symbol, 0) + 1);
                currentSymbol.setLength(0);
            } else {
                currentSymbol.append(c);
            }
        }
        
        // Convert to our color representation
        List<Colour> colors = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : coloredMana.entrySet()) {
            String symbol = entry.getKey();
            
            switch (symbol.toUpperCase()) {
                case "W":
                    colors.add(Colour.WHITE);
                    break;
                case "U":
                    colors.add(Colour.BLUE);
                    break;
                case "B":
                    colors.add(Colour.BLACK);
                    break;
                case "R":
                    colors.add(Colour.RED);
                    break;
                case "G":
                    colors.add(Colour.GREEN);
                    break;
                // Handle phyrexian mana (e.g., W/P)
                case "W/P":
                case "U/P":
                case "B/P":
                case "R/P":
                case "G/P":
                    // For now, we'll treat them as their base color
                    String baseColor = symbol.substring(0, 1);
                    switch (baseColor) {
                        case "W":
                            colors.add(Colour.WHITE);
                            break;
                        case "U":
                            colors.add(Colour.BLUE);
                            break;
                        case "B":
                            colors.add(Colour.BLACK);
                            break;
                        case "R":
                            colors.add(Colour.RED);
                            break;
                        case "G":
                            colors.add(Colour.GREEN);
                            break;
                    }
                    break;
            }
        }
        
        mana.setColoredMana(coloredMana);
        card.setMana(mana);
    }
    
    /**
     * Writes the converted cards to a JSON file
     * @param cards The list of cards to write
     * @param outputFile Path to output file
     * @throws IOException if there's an error writing to file
     */
    private static void writeConvertedCardsToFile(List<Card> cards, String outputFile) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        
        // Create a wrapper object for the list of cards
        Map<String, Object> wrapper = new HashMap<>();
        wrapper.put("cards", cards);
        
        try (FileWriter writer = new FileWriter(outputFile)) {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(writer, wrapper);
        }
    }
    
    /**
     * Gets the number of unique creature types discovered during parsing
     * @return Number of unique creature types
     */
    public static int getUniqueTypesImported() {
        return discoveredCreatureTypes.size();
    }
    
    /**
     * Converts a Card to CreatureCard if it's a creature
     * @param card The base card to convert
     * @return A CreatureCard if the original card is a creature, otherwise the original card
     */
    public static Card convertToCreatureCard(Card card) {
        if (card.isCreature()) {
            // Convert to CreatureCard - this would require more detailed information
            // that we don't have at this stage of parsing
            return card; // For now, keep as base Card type
        }
        return card;
    }
}