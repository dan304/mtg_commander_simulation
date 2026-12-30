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
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CardsImportService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CardsImportService.class);
    private static final int BATCH_SIZE = 1000;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final CardImportBatchService batchService;
    private final CardRepository cardRepository;
    private final CardArtDownloadService cardArtDownloadService;
    private final CardFaceSyncService cardFaceSync;
    private final Path importFile;
    private final Path cardArtImportFile;

    public CardsImportService(
            CardImportBatchService batchService,
            CardRepository cardRepository,
            CardArtDownloadService cardArtDownloadService,
            CardFaceSyncService cardFaceSync,
            @Value("${cards.import.file-path:import cards/default-cards-20261109100640.jsonl}") String importFilePath,
            @Value("${card-arts.import.file-path:}") String cardArtImportFilePath) {
        this.batchService = batchService;
        this.cardRepository = cardRepository;
        this.cardArtDownloadService = cardArtDownloadService;
        this.cardFaceSync = cardFaceSync;
        this.importFile = Path.of(importFilePath);
        this.cardArtImportFile = cardArtImportFilePath == null || cardArtImportFilePath.isBlank()
                ? null
                : Path.of(cardArtImportFilePath);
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

        LOGGER.info("Starting card import from {} (line limit: {})", importFile, numberOfLines);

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
                        LOGGER.info("Processed {} lines; imported {} cards", linesProcessed, importedCards);
                    }
                }
            }
        }
        if (!cards.isEmpty()) {
            importedCards += batchService.persistBatch(cards);
        }

        LOGGER.info("Card import completed: {} cards imported from {} lines", importedCards, linesProcessed);
        return importedCards;
    }

    public int importNormalImageUrisFromConfiguredFile() throws IOException {
        return importNormalImageUrisFromConfiguredFileWithStats().updatedCards();
    }

    public NormalImageImportResult importNormalImageUrisFromConfiguredFileWithStats() throws IOException {
        if (cardArtImportFile == null) {
            throw new IOException("Card art JSONL path is not configured.");
        }
        if (!Files.isRegularFile(cardArtImportFile)) {
            throw new IOException("Card art data file does not exist: " + cardArtImportFile.toAbsolutePath());
        }
        return importNormalImageUrisWithStats(cardArtImportFile);
    }

    public int importNormalImageUris(Path path) throws IOException {
        return importNormalImageUrisWithStats(path).updatedCards();
    }

    public NormalImageImportResult importNormalImageUrisWithStats(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Card art JSONL path is required.");
        }
        if (!Files.isRegularFile(path)) {
            throw new IOException("Card art data file does not exist: " + path.toAbsolutePath());
        }
        try (InputStream input = Files.newInputStream(path)) {
            return importNormalImageUrisWithStats(input);
        }
    }

    public int importNormalImageUris(InputStream input) throws IOException {
        return importNormalImageUrisWithStats(input).updatedCards();
    }

    public NormalImageImportResult importNormalImageUrisWithStats(InputStream input) throws IOException {
        if (input == null) {
            throw new IllegalArgumentException("Card art JSONL input is required.");
        }

        int lineNumber = 0;
        int updatedCards = 0;
        int unmatchedIds = 0;
        int parsedRecords = 0;
        int skippedRecords = 0;
        Map<String, ImageRecord> imageUris = new HashMap<>(BATCH_SIZE);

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

                String scryfallId = node == null ? "" : node.path("id").asText("");
                String normalImageUri = node == null ? "" : node.path("image_uris").path("normal").asText("");
                if (normalImageUri.isBlank() && node != null) {
                    // Double-faced cards only carry images per face.
                    normalImageUri = node.path("card_faces").path(0).path("image_uris").path("normal").asText("");
                }
                if (!scryfallId.isBlank() && isValidImageUri(normalImageUri)) {
                    Card faces = new Card();
                    CardsFromJsonParserFactory.applyDoubleFace(faces, node);
                    imageUris.put(scryfallId, new ImageRecord(normalImageUri, faces));
                    parsedRecords++;
                } else {
                    skippedRecords++;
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
        cardFaceSync.syncDoubleFacedCards();

        LOGGER.info(
                "Normal card art URI import completed: {} records parsed, {} cards updated, {} unmatched IDs",
                parsedRecords,
                updatedCards,
                unmatchedIds);
        return new NormalImageImportResult(lineNumber, parsedRecords, skippedRecords, updatedCards, unmatchedIds);
    }

    private static boolean isValidImageUri(String value) {
        try {
            URI uri = URI.create(value);
            return "https".equalsIgnoreCase(uri.getScheme()) && "cards.scryfall.io".equalsIgnoreCase(uri.getHost())
                    && uri.getUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == 443);
        } catch (IllegalArgumentException error) {
            return false;
        }
    }

    private NormalImageBatchResult persistNormalImageUriBatch(Map<String, ImageRecord> imageUris) {
        List<Card> cards = cardRepository.findAllBySfyllIdIn(imageUris.keySet());
        Map<String, Card> cardsByScryfallId = new HashMap<>(cards.size());
        for (Card card : cards) {
            cardsByScryfallId.put(card.getSfyllId(), card);
        }

        int unmatchedIds = 0;
        List<Card> cardsToUpdate = new ArrayList<>(cards.size());
        for (Map.Entry<String, ImageRecord> entry : imageUris.entrySet()) {
            Card card = cardsByScryfallId.get(entry.getKey());
            if (card == null) {
                unmatchedIds++;
                continue;
            }
            card.setNormalImageUri(entry.getValue().normalImageUri());
            // Backfills cards that were imported before back faces were stored.
            Card faces = entry.getValue().faces();
            if (faces.isDoubleFaced()) {
                card.setPower(faces.getPower());
                card.setToughness(faces.getToughness());
                card.setBackName(faces.getBackName());
                card.setBackManaCost(faces.getBackManaCost());
                card.setBackText(faces.getBackText());
                card.setBackTypeLine(faces.getBackTypeLine());
                card.setBackPower(faces.getBackPower());
                card.setBackToughness(faces.getBackToughness());
                card.setBackImageUri(faces.getBackImageUri());
            }
            cardsToUpdate.add(card);
        }

        if (!cardsToUpdate.isEmpty()) {
            cardRepository.saveAll(cardsToUpdate);
        }
        return new NormalImageBatchResult(cardsToUpdate.size(), unmatchedIds);
    }

    private record ImageRecord(String normalImageUri, Card faces) {
    }

    private record NormalImageBatchResult(int updatedCards, int unmatchedIds) {
    }

    public record NormalImageImportResult(int lines, int parsedRecords, int skippedRecords,
            int updatedCards, int unmatchedIds) {
    }

    public CardArtDownloadService.SyncResult loadCardArtsForDecks() throws IOException, InterruptedException {
        return cardArtDownloadService.loadCardArtsForDecks();
    }

    public CardArtDownloadService.SyncResult loadCardArtsForDeck(long deckId) throws IOException, InterruptedException {
        return cardArtDownloadService.loadCardArtsForDeck(deckId);
    }

}
