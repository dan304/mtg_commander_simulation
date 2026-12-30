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
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CardsFromJsonParserFactory {
    
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Pattern TYPE_TOKEN = Pattern.compile("\\bTime Lord\\b|\\S+");
    private static final Set<String> DISCOVERED_TYPES = ConcurrentHashMap.newKeySet();
    
    /**
     * Parses a JSONL file containing card data and converts it to our Card objects
     * @param inputFile Path to the input JSONL file
     * @param outputFile Path to the output JSON file
     * @throws IOException if there's an error reading or writing files
     */
    public static Set<Card> parseAndConvertJsonFile(String inputFile, String outputFile) throws IOException {
        List<Card> convertedCards = new ArrayList<>();
        
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(inputFile))) {
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                convertedCards.add(parseCard(line, lineNumber));
            }
        }
        
        // Print discovered creature types
        System.out.println("Discovered Card Types:");
        for (String type : DISCOVERED_TYPES) {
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
        List<Card> convertedCards = new ArrayList<>();
        
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(inputFile))) {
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
                
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                convertedCards.add(parseCard(line, lineNumber));
            }
        }
        
        return new HashSet<>(convertedCards);
    }
    
    static Card parseCard(String line, int lineNumber) throws IOException {
        try {
            JsonNode node = OBJECT_MAPPER.readTree(line);
            if (node == null || !node.isObject() || !node.path("id").isTextual()
                    || node.path("id").asText().isBlank() || !node.path("name").isTextual()
                    || node.path("name").asText().isBlank()) {
                throw new IllegalArgumentException("Card must have a name and a Scryfall ID");
            }
            return convertJsonToCard(node);
        } catch (IOException | IllegalArgumentException e) {
            throw new IOException("Unable to parse card at line " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    private static Card convertJsonToCard(JsonNode node) {
        String name = node.path("name").asText();
        String oracleText = fieldWithFaces(node, "oracle_text");
        String manaCost = fieldWithFaces(node, "mana_cost");
        String typeLine = fieldWithFaces(node, "type_line");
        String scryfallId = node.path("id").asText();
            
        Card card = new Card(name);
        card.setManaAsString(manaCost);
        card.setText(oracleText);
        card.setSfyllId(scryfallId);
        card.setOracleId(node.path("oracle_id").asText(null));
        card.setTypeLine(typeLine);
        card.setPower(node.path("power").asText(null));
        card.setToughness(node.path("toughness").asText(null));
            
        parseTypeLine(card, node, typeLine);
        parseColours(card, node);
            
        parseManaCost(card, manaCost);
        applyDoubleFace(card, node);
            
        return card;
    }

    private static final Set<String> DOUBLE_FACED_LAYOUTS = Set.of("transform", "modal_dfc", "double_faced_token");

    /**
     * Fills the back-face fields, and the front power/toughness that Scryfall only lists per face.
     * Split, adventure and flip cards also have two faces but only one printed side, so they are ignored.
     */
    static void applyDoubleFace(Card card, JsonNode node) {
        JsonNode faces = node.path("card_faces");
        if (faces.size() < 2 || !DOUBLE_FACED_LAYOUTS.contains(node.path("layout").asText())) {
            return;
        }
        JsonNode front = faces.get(0);
        JsonNode back = faces.get(1);
        card.setPower(front.path("power").asText(null));
        card.setToughness(front.path("toughness").asText(null));
        card.setBackName(back.path("name").asText(null));
        card.setBackManaCost(back.path("mana_cost").asText(""));
        card.setBackText(back.path("oracle_text").asText(""));
        card.setBackTypeLine(back.path("type_line").asText(""));
        card.setBackPower(back.path("power").asText(null));
        card.setBackToughness(back.path("toughness").asText(null));
        card.setBackImageUri(back.path("image_uris").path("normal").asText(null));
    }

    private static String fieldWithFaces(JsonNode node, String field) {
        if (node.path(field).isTextual()) {
            return node.path(field).asText();
        }
        List<String> values = new ArrayList<>();
        for (JsonNode face : node.path("card_faces")) {
            if (face.path(field).isTextual() && !face.path(field).asText().isBlank()) {
                values.add(face.path(field).asText());
            }
        }
        return String.join(" // ", values);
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
            for (String face : typeLine.split("\\s+//\\s+")) {
                String[] halves = face.split("\\s+[—–-]\\s+", 2);
                for (String value : halves[0].trim().split("\\s+")) {
                    if (!value.isBlank()) {
                        String category = isSupertype(value) ? "SUPERTYPE" : "CARD_TYPE";
                        types.add(recordType(value, category));
                    }
                }
                if (halves.length > 1) {
                    Matcher matcher = TYPE_TOKEN.matcher(halves[1]);
                    while (matcher.find()) {
                        types.add(recordType(matcher.group(), "SUBTYPE"));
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
        DISCOVERED_TYPES.add(name.trim().toLowerCase(Locale.ROOT));
        return new CardType(name, category);
    }

    private static boolean isSupertype(String value) {
        return Set.of("Basic", "Legendary", "Ongoing", "Snow", "World").contains(value);
    }

    private static void parseColours(Card card, JsonNode node) {
        Set<Colour> colours = new LinkedHashSet<>();
        if (node.path("colors").isArray()) {
            addColours(colours, node.path("colors"));
        } else {
            for (JsonNode face : node.path("card_faces")) {
                addColours(colours, face.path("colors"));
            }
        }
        card.setColour(new ArrayList<>(colours));
    }

    private static void addColours(Set<Colour> colours, JsonNode values) {
        for (JsonNode value : values) {
            if (!value.isTextual()) {
                continue;
            }
            switch (value.asText()) {
                case "W" -> colours.add(Colour.WHITE);
                case "U" -> colours.add(Colour.BLUE);
                case "B" -> colours.add(Colour.BLACK);
                case "R" -> colours.add(Colour.RED);
                case "G" -> colours.add(Colour.GREEN);
                default -> { }
            }
        }
    }
    
    /**
     * Parses the mana cost string into our ManaCost object
     * @param card The card to update
     * @param manaCost The mana cost string from JSON
     */
    private static void parseManaCost(Card card, String manaCost) {
        if (manaCost == null || manaCost.isEmpty()) {
            card.setMana(new ManaCost());
            return;
        }
        card.setMana(ManaCost.parse(manaCost));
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
        return DISCOVERED_TYPES.size();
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