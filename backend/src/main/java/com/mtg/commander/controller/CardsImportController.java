package com.mtg.commander.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/import")
public class CardsImportController {
    
    private static final Logger logger = LoggerFactory.getLogger(CardsImportController.class);
    
    @PostMapping("/cards")
    public ResponseEntity<String> importCards(
            @RequestParam(defaultValue = "10000") int lines,
            @RequestParam(defaultValue = "false") boolean testOnly) {
        
        try {
            logger.info("Starting card import for {} lines", lines);
            
            if (testOnly) {
                // Test mode - just show what would happen
                return ResponseEntity.ok(String.format("Test mode: Would process %d lines", lines));
            }
            
            // In a full implementation, this would call the actual import service
            // For now, we'll just simulate it
            logger.info("Simulating card import for {} lines", lines);
            
            return ResponseEntity.ok(String.format("Successfully simulated import of cards from first %d lines", lines));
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