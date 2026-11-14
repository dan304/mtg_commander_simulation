package com.mtg.commander.webapp;

import com.mtg.commander.model.ImportStats;
import com.mtg.commander.service.DatabaseStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/import")
public class ImportStatisticsController {
    
    @Autowired
    private DatabaseStatisticsService databaseStatisticsService;
    
    @GetMapping("/statistics")
    public ResponseEntity<ImportStats> getImportStatistics() {
        ImportStats stats = databaseStatisticsService.getLastImportStats();
        return ResponseEntity.ok(stats);
    }
}