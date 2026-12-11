package com.mtg.commander.webapp;

import com.mtg.commander.service.CardsImportService;
import com.mtg.commander.service.CardsImportService.NormalImageImportResult;
import com.mtg.commander.service.DatabaseStatisticsService;
import com.mtg.commander.service.CardsFromJsonParserFactory;
import com.mtg.commander.repository.CardRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.service.PreparedDeckService;


@RestController
@RequestMapping("/api/import")
@CrossOrigin(origins = "http://localhost:4201")
public class CardsImportController {
    
    private static final Logger logger = LoggerFactory.getLogger(CardsImportController.class);
    
    @Autowired
    private CardsImportService cardsImportService;
    @Autowired
    private DatabaseStatisticsService databaseStatisticsService;
    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private PreparedDeckService preparedDeckService;
    
    @PostMapping("/cards")
    public ResponseEntity<String> importCards(
            @RequestParam(defaultValue = "0") int lines,
            @RequestParam(defaultValue = "false") boolean testOnly) {
        
        try {
            logger.info("Starting card import for {} lines", lines);
            
            if (testOnly) {
                return ResponseEntity.badRequest().body("Test import is no longer available.");
            }
            
            int importedCards = cardsImportService.importCards(lines);
            databaseStatisticsService.saveImportStats(
                    java.time.LocalDateTime.now(),
                    importedCards,
                    CardsFromJsonParserFactory.getUniqueTypesImported(), false);
            return ResponseEntity.ok(String.format("Successfully imported %d new cards", importedCards));
        } catch (Exception e) {
            logger.error("Error during card import: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Import failed: " + e.getMessage());
        }
    }
    
    @GetMapping("/cards/count")
    public ResponseEntity<Integer> getCardCount() {
        return ResponseEntity.ok(Math.toIntExact(cardRepository.count()));
    }

    @PostMapping("/card-art-uris")
    public ResponseEntity<String> importCardArtUris(
            @RequestParam(required = false) MultipartFile file,
            @RequestParam(required = false) String path) throws IOException {
        NormalImageImportResult result;
        if (file != null && !file.isEmpty()) {
            try (InputStream input = file.getInputStream()) {
                result = cardsImportService.importNormalImageUrisWithStats(input);
            }
        } else if (path != null && !path.isBlank()) {
            result = cardsImportService.importNormalImageUrisWithStats(java.nio.file.Path.of(path));
        } else {
            result = cardsImportService.importNormalImageUrisFromConfiguredFileWithStats();
        }
        return ResponseEntity.ok(String.format("Processed %d lines: %d valid records, %d skipped, "
                + "%d cards updated, %d unmatched IDs.", result.lines(), result.parsedRecords(),
                result.skippedRecords(), result.updatedCards(), result.unmatchedIds()));
    }

    @PostMapping("/card-art-sync")
    public ResponseEntity<?> syncCardArt() throws IOException {
        try {
            return ResponseEntity.ok(cardsImportService.loadCardArtsForDecks());
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            logger.warn("Card art synchronization interrupted", error);
            return ResponseEntity.status(503).body("Card art synchronization interrupted.");
        }
    }

    @PostMapping("/deck")
    @Transactional(rollbackFor = IOException.class)
    public ResponseEntity<String> importDeck(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("The deck file is empty.");
        }
        try (InputStream input = file.getInputStream()) {
            PreparedDeck preparedDeck = preparedDeckService.importPreparedDeck(input);
            databaseStatisticsService.saveImportStats(
                    java.time.LocalDateTime.now(),
                    preparedDeck.getCardCount(),
                    0, true);
            return ResponseEntity.ok(String.format("Successfully imported new Deck called %s", preparedDeck.getName()));
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidImport(IllegalArgumentException error) {
        logger.warn("Invalid import: {}", error.getMessage());
        return ResponseEntity.badRequest().body(error.getMessage());
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<String> failedImport(IOException error) {
        logger.error("Import failed", error);
        return ResponseEntity.internalServerError().body("Import failed: " + error.getMessage());
    }
}