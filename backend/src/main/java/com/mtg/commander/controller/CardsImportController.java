package com.mtg.commander.controller;

import com.mtg.commander.service.CardsImportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/import")
public class CardsImportController {
    
    private static final Logger logger = LoggerFactory.getLogger(CardsImportController.class);
    
    @Autowired
    private CardsImportService cardsImportService;
    
    @PostMapping("/cards")
    public ResponseEntity<String> importCards(
            @RequestParam(defaultValue = "10000") int lines,
            @RequestParam(defaultValue = "true") boolean testOnly) {
        
        try {
            logger.info("Starting card import for {} lines", lines);
            
            if (testOnly) {
                // Test mode - just show what would happen
                return ResponseEntity.ok(String.format("Test mode: Would process %d lines", lines));
            }
            
            // Call the actual import service
            cardsImportService.importCards(lines, testOnly);
            
            return ResponseEntity.ok(String.format("Successfully imported cards from first %d lines", lines));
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
