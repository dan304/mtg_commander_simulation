package com.mtg.commander.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.Card;
import com.mtg.commander.repository.CardRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CardsImportService {

    private static final Logger logger = LoggerFactory.getLogger(CardsImportService.class);
    private static final int BATCH_SIZE = 1000;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final CardImportBatchService batchService;
    private final CardRepository cardRepository;
    private final Path importFile;
    private final Path cardArtImportFile;

    public CardsImportService(
            CardImportBatchService batchService,
            CardRepository cardRepository,
            @Value("${cards.import.file-path:import cards/default-cards-20261109100640.jsonl}") String importFilePath,
            @Value("${card-arts.import.file-path:}") String cardArtImportFilePath) {
        this.batchService = batchService;
        this.cardRepository = cardRepository;
        this.importFile = Path.of(importFilePath);
        this.cardArtImportFile = cardArtImportFilePath == null || cardArtImportFilePath.isBlank()
                ? null
                : Path.of(cardArtImportFilePath);
    }

    public CardsImportService(
            CardImportBatchService batchService,
            @Value("${cards.import.file-path:import cards/default-cards-20261109100640.jsonl}") String importFilePath) {
        this.batchService = batchService;
        this.cardRepository = null;
        this.importFile = Path.of(importFilePath);
        this.cardArtImportFile = null;
    }

    /**
     * Imports the requested number of JSONL records, or the whole file when the limit is zero or negative.
     *
     * @return the number of cards stored in the repository
     * @throws IOException if the file cannot be read or a batch cannot be stored
     */
    public int importCards(int numberOfLines) throws IOException {
        if (!Files.isRegularFile(importFile)) {
            throw new IOException("Card data file does not exist: " + importFile.toAbsolutePath());
        }

        int importedCards = 0;
        int linesProcessed = 0;
        List<Card> cards = new ArrayList<>(BATCH_SIZE);

        logger.info("Starting card import from {} (line limit: {})", importFile, numberOfLines);

        try (BufferedReader reader = Files.newBufferedReader(importFile)) {
            String line;
            while ((numberOfLines <= 0 || linesProcessed < numberOfLines)
                    && (line = reader.readLine()) != null) {
                linesProcessed++;
                if (!line.isBlank()) {
                    cards.add(CardsFromJsonParserFactory.parseCard(line, linesProcessed));
                }
                if (linesProcessed % BATCH_SIZE == 0) {
                    importedCards += batchService.persistBatch(cards);
                    cards.clear();
                    if (linesProcessed % (BATCH_SIZE * 5) == 0) {
                        logger.info("Processed {} lines; imported {} cards", linesProcessed, importedCards);
                    }
                }
            }
        }
        if (!cards.isEmpty()) {
            importedCards += batchService.persistBatch(cards);
        }

        logger.info("Card import completed: {} cards imported from {} lines", importedCards, linesProcessed);
        return importedCards;
    }

    public int importNormalImageUrisFromConfiguredFile() throws IOException {
        if (cardArtImportFile == null) {
            throw new IOException("Card art JSONL path is not configured.");
        }
        if (!Files.isRegularFile(cardArtImportFile)) {
            throw new IOException("Card art data file does not exist: " + cardArtImportFile.toAbsolutePath());
        }
        return importNormalImageUris(cardArtImportFile);
    }

    public int importNormalImageUris(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Card art JSONL path is required.");
        }
        if (!Files.isRegularFile(path)) {
            throw new IOException("Card art data file does not exist: " + path.toAbsolutePath());
        }
        try (InputStream input = Files.newInputStream(path)) {
            return importNormalImageUris(input);
        }
    }

    public int importNormalImageUris(InputStream input) throws IOException {
        if (cardRepository == null) {
            throw new IllegalStateException("CardRepository is required for normal image URI import.");
        }
        if (input == null) {
            throw new IllegalArgumentException("Card art JSONL input is required.");
        }

        int lineNumber = 0;
        int updatedCards = 0;
        int unmatchedIds = 0;
        int parsedRecords = 0;
        Map<String, String> imageUris = new HashMap<>(BATCH_SIZE);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                JsonNode node;
                try {
                    node = OBJECT_MAPPER.readTree(line);
                } catch (IOException error) {
                    throw new IOException("Malformed card art JSONL at line " + lineNumber + ".", error);
                }

                String scryfallId = node.path("id").asText("");
                String normalImageUri = node.path("image_uris").path("normal").asText("");
                if (!scryfallId.isBlank() && !normalImageUri.isBlank()) {
                    imageUris.put(scryfallId, normalImageUri);
                    parsedRecords++;
                }

                if (imageUris.size() >= BATCH_SIZE) {
                    NormalImageBatchResult result = persistNormalImageUriBatch(imageUris);
                    updatedCards += result.updatedCards();
                    unmatchedIds += result.unmatchedIds();
                    imageUris.clear();
                }
            }
        }

        if (!imageUris.isEmpty()) {
            NormalImageBatchResult result = persistNormalImageUriBatch(imageUris);
            updatedCards += result.updatedCards();
            unmatchedIds += result.unmatchedIds();
        }

        logger.info(
                "Normal card art URI import completed: {} records parsed, {} cards updated, {} unmatched IDs",
                parsedRecords,
                updatedCards,
                unmatchedIds);
        return updatedCards;
    }

    private NormalImageBatchResult persistNormalImageUriBatch(Map<String, String> imageUris) {
        List<Card> cards = cardRepository.findAllBySfyllIdIn(imageUris.keySet());
        Map<String, Card> cardsByScryfallId = new HashMap<>(cards.size());
        for (Card card : cards) {
            cardsByScryfallId.put(card.getSfyllId(), card);
        }

        int unmatchedIds = 0;
        List<Card> cardsToUpdate = new ArrayList<>(cards.size());
        for (Map.Entry<String, String> entry : imageUris.entrySet()) {
            Card card = cardsByScryfallId.get(entry.getKey());
            if (card == null) {
                unmatchedIds++;
                continue;
            }
            card.setNormalImageUri(entry.getValue());
            cardsToUpdate.add(card);
        }

        if (!cardsToUpdate.isEmpty()) {
            cardRepository.saveAll(cardsToUpdate);
        }
        return new NormalImageBatchResult(cardsToUpdate.size(), unmatchedIds);
    }

    private record NormalImageBatchResult(int updatedCards, int unmatchedIds) {
    }

}
