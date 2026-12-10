package com.mtg.commander.controller;

import com.mtg.commander.service.CardsImportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/import")
@CrossOrigin(origins = "http://localhost:4201")
public class CardsImportController {
    
    private static final Logger logger = LoggerFactory.getLogger(CardsImportController.class);
    
    private final CardsImportService cardsImportService;

    public CardsImportController(CardsImportService cardsImportService) {
        this.cardsImportService = cardsImportService;
    }
    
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
            String range = lines <= 0 ? "all available lines" : String.format("up to %d lines", lines);
            return ResponseEntity.ok(String.format("Imported %d cards from %s.", importedCards, range));
        } catch (Exception e) {
            logger.error("Error during card import: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Import failed: " + e.getMessage());
        }
    }
    
    @GetMapping("/cards/count")
    public ResponseEntity<Integer> getCardCount() {
        // This would be implemented when we connect to the real database
        return ResponseEntity.ok(0); // Placeholder
    }

    @PostMapping("/card-art-uris")
    public ResponseEntity<String> importCardArtUris(
            @RequestParam(required = false) MultipartFile file,
            @RequestParam(required = false) String path) throws IOException {
        int updatedCards;
        if (file != null && !file.isEmpty()) {
            try (InputStream input = file.getInputStream()) {
                updatedCards = cardsImportService.importNormalImageUris(input);
            }
        } else if (path != null && !path.isBlank()) {
            updatedCards = cardsImportService.importNormalImageUris(java.nio.file.Path.of(path));
        } else {
            updatedCards = cardsImportService.importNormalImageUrisFromConfiguredFile();
        }
        return ResponseEntity.ok(String.format("Updated normal image URIs for %d cards.", updatedCards));
    }
}
