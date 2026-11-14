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

    private importFileName = "G:/project-mtg-commander-simulator/import cards/default-cards-20261109100640.jsonl";
    
    /**
     * Import cards from JSONL file with statistics tracking
     */
    public void importCards(int numberOfLines, boolean testOnly) throws IOException {
        logger.info("Importing cards for {} numberOfLines", numberOfLines);
        
        int cardsImported = 0;
        int uniqueTypesImported = 0;
        
        // This would call the actual parser with real file paths
        // For now just simulate
        if (testOnly) {
            logger.info("Test mode: Would process {} numberOfLines", numberOfLines);
        } else {
            logger.info("Processing {} numberOfLines from file", numberOfLines);
            
            // TODO - implement File Reader with loop , each loop reads  and parses numberOfLines (default 1000) lines from the json file
            File importfile = new File(importFileName);
            File outputfile = new File("G:/project-mtg-commander-simulator/import cards/parsed-cards.json");
            int noOfAllLines = 0;
            try (Stream<String> fileStream = Files.lines(importfile.toPath())) {
                noOfAllLines = (int) fileStream.count();
            }
            if (numberOfLines == null) {
                numberOfLines = noOfAllLines
            }else
                if(noOfAllLines < numberOfLines){
                    numberOfLines = noOfAllLines;
                }
            for(int = 0; i<numberOfLines; i += 1000) {
                if(i> noOfAllLines){
                    break;
                }
                Set<Card> cardsParsed = CardsFromJsonParserFactory.parseAndConvertJsonFile(i, importfile, outputfile);
                cardsImported += cardsParsed.size();

                // after parsing, the CardRepository saveAll() Method gets called to save the parsed
                try {
                    cardRepository.saveAll(cardsParsed);
                } catch (Exception exc) {
                    log.error("error during saving of " + cardsImported + "cards.", exc)
                    // Save error import statistics to database
                    saveImportStatistics(0, 0, "Error - Import failed");
                }
            }

            // call static method for number of unique types once, after all the parsing is done, to get the statistic
            uniqueTypesImported = CardsFromJsonParserFactory.getUniqueTypesImported();
            // Save import statistics to database
            saveImportStatistics(cardsImported, uniqueTypesImported);
        }



    }
    
    /**
     * Test method to import a small batch of cards (for demonstration)
     */
    public void testImport(int maxLines) throws IOException {
        logger.info("Test import with {} lines", maxLines);
        
        int cardsImported = 0;
        int uniqueTypesImported = 0;
        
        // For now, just create some dummy cards for testing
        // In a real implementation, this would parse the JSONL file
        logger.info("Creating test cards...");
        
        // Simulate import statistics
        cardsImported = maxLines;
        uniqueTypesImported = 14; // Arbitrary number for demo
        
        // This is where we would actually implement the JSON parsing logic
        logger.info("Test import completed successfully!");

        
        // Save import statistics to database
        saveImportStatistics(cardsImported, uniqueTypesImported);
    }


    private void saveImportStatistics((int cardsImported, int uniqueTypesImported, String message) {
        this.saveImportStatistics(cardsImported, uniqueTypesImported, message)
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
}