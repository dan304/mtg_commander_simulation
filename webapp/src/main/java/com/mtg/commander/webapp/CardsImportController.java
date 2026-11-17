package com.mtg.commander.webapp;

import com.mtg.commander.service.CardsImportService;
import com.mtg.commander.service.DatabaseStatisticsService;
import com.mtg.commander.service.CardsFromJsonParserFactory;
import com.mtg.commander.repository.CardRepository;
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
    @Autowired
    private DatabaseStatisticsService databaseStatisticsService;
    @Autowired
    private CardRepository cardRepository;
    
    @PostMapping("/cards")
    public ResponseEntity<String> importCards(
            @RequestParam(defaultValue = "0") int lines,
            @RequestParam(defaultValue = "false") boolean testOnly) {
        
        try {
            logger.info("Starting card import for {} lines", lines);
            
            if (testOnly) {
                cardsImportService.testImport(lines);
                return ResponseEntity.ok(String.format("Test mode: Would process %d lines", lines));
            }
            
            int importedCards = cardsImportService.importCards(lines);
            databaseStatisticsService.saveImportStats(
                    java.time.LocalDateTime.now(),
                    importedCards,
                    CardsFromJsonParserFactory.getUniqueTypesImported());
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
}