package com.mtg.commander.controller;

import com.mtg.commander.service.CardsImportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
            @RequestParam(defaultValue = "true") boolean testOnly) {
        
        try {
            logger.info("Starting card import for {} lines", lines);
            
            if (testOnly) {
                return ResponseEntity.ok(String.format("Test mode: no cards imported (requested lines: %d)", lines));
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
}
