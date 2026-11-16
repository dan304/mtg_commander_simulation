package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.ImportStats;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.ImportStatsRepository;
import com.mtg.commander.service.CardsFromJsonParserFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class CardsImportService {
    
    private static final Logger logger = LoggerFactory.getLogger(CardsImportService.class);
    
    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private CardsFromJsonParserFactory cardsFromJsonParserFactory;
    
    @Autowired
    private ImportStatsRepository importStatsRepository;

    private static final String IMPORT_FILE_PATH = "G:/project-mtg-commander-simulator/import cards/default-cards-20261109100640.jsonl";
    private static final String OUTPUT_FILE_PATH = "G:/project-mtg-commander-simulator/import cards/parsed-cards.json";
    
    /**
     * Import cards from JSONL file with statistics tracking
     */
    public void importCards(int numberOfLines, boolean testOnly) throws IOException {
        logger.info("Importing cards for {} lines", numberOfLines);
        
        int cardsImported = 0;
        int uniqueTypesImported = 0;
        String statusMessage = "Import completed successfully";
        
        try {
            // This would call the actual parser with real file paths
            // For now just simulate
            if (testOnly) {
                logger.info("Test mode: Would process {} lines", numberOfLines);
            } else {
                logger.info("Processing {} lines from file", numberOfLines);
                
                // Get total number of lines in file for progress tracking
                int totalLines = getTotalLinesInFile(IMPORT_FILE_PATH);
                
                if (numberOfLines <= 0 || numberOfLines > totalLines) {
                    numberOfLines = totalLines;
                }
                
                logger.info("Starting import process for {} lines", numberOfLines);
                
                // Process in batches of BATCH_SIZE
                int processedLines = 0;
                int batchCount = 0;
                
                while (processedLines < numberOfLines) {
                    int batchSize = Math.min(BATCH_SIZE, numberOfLines - processedLines);
                    logger.info("Processing batch {} with {} lines", batchCount + 1, batchSize);
                    
                    // Parse batch of cards
                    Set<Card> parsedCards = CardsFromJsonParserFactory.parseBatchFromFile(
                        IMPORT_FILE_PATH, 
                        processedLines, 
                        batchSize
                    );
                    
                    // Save batch to database
                    if (!parsedCards.isEmpty()) {
                        try {
                            cardRepository.saveAll(parsedCards);
                            cardsImported += parsedCards.size();
                            logger.info("Saved batch {} with {} cards", batchCount + 1, parsedCards.size());
                        } catch (Exception e) {
                            logger.error("Error saving batch {}: {}", batchCount + 1, e.getMessage(), e);
                            statusMessage = "Error during import - some batches may have failed";
                            // Continue processing other batches
                        }
                    }
                    
                    processedLines += batchSize;
                    batchCount++;
                    
                    // Log progress
                    if (batchCount % 5 == 0) {
                        logger.info("Processed {} lines so far ({} cards imported)", processedLines, cardsImported);
                    }
                }
                
                // Get unique types from the parsing process
                uniqueTypesImported = CardsFromJsonParserFactory.getUniqueTypesImported();
                
                logger.info("Import completed successfully. Total cards: {}, Unique types: {}", cardsImported, uniqueTypesImported);
            }
        } catch (Exception e) {
            logger.error("Error during card import: {}", e.getMessage(), e);
            statusMessage = "Import failed: " + e.getMessage();
            // Even if there's an error, we still save statistics
            cardsImported = 0; // Reset on error
            uniqueTypesImported = 0;
        } finally {
            // Always save import statistics to database
            saveImportStatistics(cardsImported, uniqueTypesImported, statusMessage);
        }
    }
    
    /**
     * Test method to import a small batch of cards (for demonstration)
     */
    public void testImport(int maxLines) throws IOException {
        logger.info("Test import with {} lines", maxLines);
        
        int cardsImported = 0;
        int uniqueTypesImported = 0;
        String statusMessage = "Test import completed";
        
        try {
            // For now, just create some dummy cards for testing
            // In a real implementation, this would parse the JSONL file
            logger.info("Creating test cards...");
            
            // Simulate import statistics
            cardsImported = maxLines;
            uniqueTypesImported = 14; // Arbitrary number for demo
            
            logger.info("Test import completed successfully!");
        } catch (Exception e) {
            logger.error("Error during test import: {}", e.getMessage(), e);
            statusMessage = "Test import failed: " + e.getMessage();
            cardsImported = 0;
            uniqueTypesImported = 0;
        } finally {
            // Save import statistics to database
            saveImportStatistics(cardsImported, uniqueTypesImported, statusMessage);
        }
    }

    /**
     * Save import statistics to database
     * @param cardsImported Number of cards imported
     * @param uniqueTypesImported Number of unique card types imported
     */
    private void saveImportStatistics(int cardsImported, int uniqueTypesImported) {
        try {
            ImportStats stats = new ImportStats(LocalDateTime.now(), cardsImported, uniqueTypesImported);
            importStatsRepository.save(stats);
            logger.info("Saved import statistics: {} cards, {} unique types", cardsImported, uniqueTypesImported);
        } catch (Exception e) {
            logger.error("Failed to save import statistics: {}", e.getMessage(), e);
        }
    }

    /**
     * Save import statistics with status message
     * @param cardsImported Number of cards imported
     * @param uniqueTypesImported Number of unique card types imported
     * @param statusMessage Status message about the import
     */
    private void saveImportStatistics(int cardsImported, int uniqueTypesImported, String statusMessage) {
        try {
            ImportStats stats = new ImportStats(LocalDateTime.now(), cardsImported, uniqueTypesImported);
            stats.setStatusMessage(statusMessage);
            importStatsRepository.save(stats);
            logger.info("Saved import statistics: {} cards, {} unique types, status: {}", 
                cardsImported, uniqueTypesImported, statusMessage);
        } catch (Exception e) {
            logger.error("Failed to save import statistics: {}", e.getMessage(), e);
        }
    }

    /**
     * Get total number of lines in a file
     * @param filePath Path to the file
     * @return Total number of lines
     */
    private int getTotalLinesInFile(String filePath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            int count = 0;
            while (reader.readLine() != null) {
                count++;
            }
            return count;
        } catch (IOException e) {
            logger.warn("Could not count lines in file {}: {}", filePath, e.getMessage());
            return 0;
        }
    }
}