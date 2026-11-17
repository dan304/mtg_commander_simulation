package com.mtg.commander.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.Card;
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
    
    private static final Set<String> discoveredTypes = new HashSet<>();
    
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
        System.out.println("Discovered Card Types:");
        for (String type : discoveredTypes) {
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
            String name = node.path("name").asText("Unknown");
            String oracleText = node.path("oracle_text").asText("");
            String manaCost = node.has("mana_cost") ? node.get("mana_cost").asText() : "";
            String typeLine = node.has("type_line") ? node.get("type_line").asText() : "";
            String scryfallId = node.path("id").asText("");
            
            // Create base card
            Card card = new Card(name);
            card.setManaAsString(manaCost);
            card.setText(oracleText);
            card.setSfyllId(scryfallId);
            card.setOracleId(node.path("oracle_id").asText(null));
            card.setTypeLine(typeLine);
            card.setPower(node.path("power").asText(null));
            card.setToughness(node.path("toughness").asText(null));
            
            // Parse and set type information from type_line
            parseTypeLine(card, node, typeLine);
            parseColours(card, node.path("colors"));
            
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
    private static void parseTypeLine(Card card, JsonNode node, String typeLine) {
        Set<CardType> types = new HashSet<>();
        addTypeValues(types, node.path("supertypes"), "SUPERTYPE");
        addTypeValues(types, node.path("types"), "CARD_TYPE");
        addTypeValues(types, node.path("subtypes"), "SUBTYPE");

        if (types.isEmpty() && typeLine != null && !typeLine.isBlank()) {
            String[] halves = typeLine.split("\\s+[—–-]\\s+", 2);
            for (String value : halves[0].trim().split("\\s+")) {
                if (!value.isBlank()) {
                    String category = isSupertype(value) ? "SUPERTYPE" : "CARD_TYPE";
                    types.add(recordType(value, category));
                }
            }
            if (halves.length > 1) {
                for (String value : halves[1].trim().split("\\s+")) {
                    if (!value.isBlank()) {
                        types.add(recordType(value, "SUBTYPE"));
                    }
                }
            }
        }
        card.setType(types);
    }

    private static void addTypeValues(Set<CardType> types, JsonNode values, String category) {
        if (!values.isArray()) {
            return;
        }
        for (JsonNode value : values) {
            if (value.isTextual() && !value.asText().isBlank()) {
                types.add(recordType(value.asText(), category));
            }
        }
    }

    private static CardType recordType(String name, String category) {
        discoveredTypes.add(name.trim().toLowerCase(Locale.ROOT));
        return new CardType(name, category);
    }

    private static boolean isSupertype(String value) {
        return Set.of("Basic", "Legendary", "Ongoing", "Snow", "World").contains(value);
    }

    private static void parseColours(Card card, JsonNode values) {
        if (!values.isArray()) {
            return;
        }
        List<Colour> colours = new ArrayList<>();
        for (JsonNode value : values) {
            if (!value.isTextual()) {
                continue;
            }
            switch (value.asText()) {
                case "W": colours.add(Colour.WHITE); break;
                case "U": colours.add(Colour.BLUE); break;
                case "B": colours.add(Colour.BLACK); break;
                case "R": colours.add(Colour.RED); break;
                case "G": colours.add(Colour.GREEN); break;
                default: break;
            }
        }
        card.setColour(colours);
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
        return discoveredTypes.size();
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