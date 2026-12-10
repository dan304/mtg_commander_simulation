package com.mtg.commander.service;

import com.mtg.commander.model.ImportStats;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.DeckCardRepository;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.repository.ImportStatsRepository;
import com.mtg.commander.repository.PlayerRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DatabaseStatisticsService {
    
    private final CardRepository cardRepository;
    private final ImportStatsRepository importStatsRepository;
    private final PlayerRepository playerRepository;
    private final GameSessionRepository gameSessionRepository;
    private final DeckCardRepository deckCardRepository;

    public DatabaseStatisticsService(
            CardRepository cardRepository,
            ImportStatsRepository importStatsRepository,
            PlayerRepository playerRepository,
            GameSessionRepository gameSessionRepository,
            DeckCardRepository deckCardRepository) {
        this.cardRepository = cardRepository;
        this.importStatsRepository = importStatsRepository;
        this.playerRepository = playerRepository;
        this.gameSessionRepository = gameSessionRepository;
        this.deckCardRepository = deckCardRepository;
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
        return cardRepository.countCreaturesOrLegendary();
    }
    
    /**
     * Get statistics about the last import attempt
     * @return ImportStats object with import information
     */
    public ImportStats getLastImportStats(boolean deckImport) {
        // Try to get the most recent import stats record
        return importStatsRepository.findFirstByTypeDeckOrderByImportedAtDesc(deckImport).orElseGet(() -> {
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
     * @param typeDeck Whether the import was for a deck (true) or for cards (false)
     */
    public void saveImportStats(LocalDateTime importDate, int cardsImported, int uniqueTypesImported, boolean typeDeck) {
        ImportStats stats = new ImportStats(importDate, cardsImported, uniqueTypesImported, typeDeck);
        importStatsRepository.save(stats);
    }
    
    /**
     * Get count of unique saved games (game sessions that can be loaded)
     * @return number of unique saved games
     */
    public long getUniqueSavedGamesCount() {
        return gameSessionRepository.countDistinctSlotKeys();
    }
    
    /**
     * Get count of complete decks (exactly 100 cards)
     * @return number of complete decks
     */
    public long getCompleteDecksCount() {
        return deckCardRepository.countDecksWithExactCardCount(100);
    }
    
    /**
     * Get count of incomplete decks (less than 100 cards)
     * @return number of incomplete decks
     */
    public long getIncompleteDecksCount() {
        return deckCardRepository.countDecksWithLessThanCardCount(100);
    }
}