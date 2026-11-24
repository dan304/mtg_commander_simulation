package com.mtg.commander.webapp;

import com.mtg.commander.model.ImportStats;
import com.mtg.commander.service.DatabaseStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/import")
@CrossOrigin(origins = "http://localhost:4201")
public class ImportStatisticsController {
    
    @Autowired
    private DatabaseStatisticsService databaseStatisticsService;
    
    @GetMapping("/statistics")
    public ResponseEntity<ImportStats> getImportStatistics(
            @RequestParam(defaultValue = "false") boolean deckImport) {
        ImportStats stats = databaseStatisticsService.getLastImportStats(deckImport);
        return ResponseEntity.ok(stats);
    }
}