package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.ImportStats;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.ImportStatsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DatabaseStatisticsService {
    
    private final CardRepository cardRepository;
    private final ImportStatsRepository importStatsRepository;
    private final com.mtg.commander.repository.PlayerRepository playerRepository;

    public DatabaseStatisticsService(
            CardRepository cardRepository,
            ImportStatsRepository importStatsRepository,
            com.mtg.commander.repository.PlayerRepository playerRepository) {
        this.cardRepository = cardRepository;
        this.importStatsRepository = importStatsRepository;
        this.playerRepository = playerRepository;
    }
    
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
        return playerRepository.count();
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
                    if ("LEGENDARY".equalsIgnoreCase(type.getName())) {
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
        return importStatsRepository.findFirstByOrderByImportedAtDesc().orElseGet(() -> {
            // Return default stats indicating no imports yet
            ImportStats defaultStats = new ImportStats();
            defaultStats.setStatusMessage("never");
            defaultStats.setCardsImported(0);
            defaultStats.setUniqueTypesImported(0);
            return defaultStats;
        });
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