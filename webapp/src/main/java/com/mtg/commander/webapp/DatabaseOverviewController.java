package com.mtg.commander.webapp;

import com.mtg.commander.model.ImportStats;
import com.mtg.commander.service.DatabaseStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/database")
@CrossOrigin(origins = "http://localhost:4201")
public class DatabaseOverviewController {
    
    @Autowired
    private DatabaseStatisticsService databaseStatisticsService;
    
    @GetMapping("/overview")
    public ResponseEntity<DatabaseOverviewData> getDatabaseOverview() {
        DatabaseOverviewData data = new DatabaseOverviewData();
        data.setCardCount(databaseStatisticsService.getCardCount());
        data.setPlayerCount(databaseStatisticsService.getPlayerCount());
        data.setPotentialCommandersCount(databaseStatisticsService.getPotentialCommandersCount());
        data.setLastImportStats(databaseStatisticsService.getLastImportStats(false));
        
        return ResponseEntity.ok(data);
    }
    
    @GetMapping("/import-statistics")
    public ResponseEntity<ImportStats> getImportStatistics() {
        ImportStats stats = databaseStatisticsService.getLastImportStats(false);
        return ResponseEntity.ok(stats);
    }
    
    // Data transfer object for the response
    public static class DatabaseOverviewData {
        private long cardCount;
        private long playerCount;
        private long potentialCommandersCount;
        private ImportStats lastImportStats;
        
        // Getters and setters
        public long getCardCount() {
            return cardCount;
        }
        
        public void setCardCount(long cardCount) {
            this.cardCount = cardCount;
        }
        
        public long getPlayerCount() {
            return playerCount;
        }
        
        public void setPlayerCount(long playerCount) {
            this.playerCount = playerCount;
        }
        
        public long getPotentialCommandersCount() {
            return potentialCommandersCount;
        }
        
        public void setPotentialCommandersCount(long potentialCommandersCount) {
            this.potentialCommandersCount = potentialCommandersCount;
        }
        
        public ImportStats getLastImportStats() {
            return lastImportStats;
        }
        
        public void setLastImportStats(ImportStats lastImportStats) {
            this.lastImportStats = lastImportStats;
        }
    }
}