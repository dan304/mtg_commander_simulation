package com.mtg.commander.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CardsImportDemo {
    
    private static final Logger logger = LoggerFactory.getLogger(CardsImportDemo.class);
    
    @Autowired
    private CardsImportService cardsImportService;
    
    /**
     * Demo method showing how the import process works with test data
     */
    public void demonstrateImportProcess() {
        logger.info("=== Cards Import Process Demo ===");
        logger.info("This demonstrates how the JSON parser works:");
        logger.info("");
        logger.info("1. Parse large JSONL files in parallel batches (4 threads of 250 lines each)");
        logger.info("2. Extract card data fields: name, oracle_text, mana_cost, type_line, id");
        logger.info("3. Convert to internal Card objects with proper type and mana cost parsing");
        logger.info("4. Check for duplicate Sryfall IDs to avoid database conflicts");
        logger.info("5. Save cards in batches of 1000 to database");
        logger.info("6. Log progress every 5,000 cards");
        logger.info("7. Handle malformed lines gracefully without stopping the entire process");
        logger.info("");
        logger.info("Note: Actual file paths would be specified when running the import.");
    }
    
    /**
     * Test method that runs a small import to verify functionality
     */
    public void runTestImport() {
        try {
            logger.info("Running test import with 10,000 lines...");
            cardsImportService.testImport(10000);
            logger.info("Test import completed successfully!");
        } catch (IOException e) {
            logger.error("Test import failed: {}", e.getMessage(), e);
        }
    }
}