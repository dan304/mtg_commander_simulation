package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.ImportStats;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.ImportStatsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DatabaseStatisticsService {
    
    @Autowired
    private CardRepository cardRepository;
    
    @Autowired
    private ImportStatsRepository importStatsRepository;
    
    /**
     * Get count of all cards in the database
     * @return number of cards
     */
    public long getCardCount() {
        return cardRepository.count();
    }
    
    /**
     * Get count of players (assuming we have a player table or need to infer from other data)
     * For now, this will return 0 as we don't have explicit player entities defined in the current structure
     * @return number of players
     */
    public long getPlayerCount() {
        // In the current structure, there's no explicit Player entity, 
        // so we return 0 for now
        return 0;
    }
    
    /**
     * Get count of creatures and legendary cards (potential commanders)
     * @return number of creature and legendary cards
     */
    public long getPotentialCommandersCount() {
        List<Card> allCards = cardRepository.findAll();
        long count = 0;
        
        for (Card card : allCards) {
            if (card.isCreature()) {
                count++;
            } else if (card.getType() != null) {
                // Check if any of the types is LEGENDARY
                for (com.mtg.commander.model.CardType type : card.getType()) {
                    if (type.name().equalsIgnoreCase("LEGENDARY")) {
                        count++;
                        break;
                    }
                }
            }
        }
        
        return count;
    }
    
    /**
     * Get statistics about the last import attempt
     * @return ImportStats object with import information
     */
    public ImportStats getLastImportStats() {
        // Try to get the most recent import stats record
        List<ImportStats> allStats = importStatsRepository.findAll();
        
        if (allStats.isEmpty()) {
            // Return default stats indicating no imports yet
            ImportStats defaultStats = new ImportStats();
            defaultStats.setStatusMessage("never");
            defaultStats.setCardsImported(0);
            defaultStats.setUniqueTypesImported(0);
            return defaultStats;
        }
        
        // Return the most recent import attempt (assuming the repository returns in order)
        return allStats.get(allStats.size() - 1);
    }
    
    /**
     * Save import statistics to database
     * @param importDate Date of import
     * @param cardsImported Number of cards imported
     * @param uniqueTypesImported Number of unique card types imported
     */
    public void saveImportStats(LocalDateTime importDate, int cardsImported, int uniqueTypesImported) {
        ImportStats stats = new ImportStats(importDate, cardsImported, uniqueTypesImported);
        importStatsRepository.save(stats);
    }
}