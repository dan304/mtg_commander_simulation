package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.repository.CardRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

@Service
public class CardsImportService {

    private static final Logger logger = LoggerFactory.getLogger(CardsImportService.class);
    private static final int BATCH_SIZE = 1000;

    private final CardRepository cardRepository;
    private final Path importFile;

    public CardsImportService(
            CardRepository cardRepository,
            @Value("${cards.import.file-path:../import cards/default-cards-20261109100640.jsonl}") String importFilePath) {
        this.cardRepository = cardRepository;
        this.importFile = Path.of(importFilePath);
    }

    /**
     * Imports the requested number of JSONL records, or the whole file when the limit is zero or negative.
     *
     * @return the number of cards stored in the repository
     * @throws IOException if the file cannot be read or a batch cannot be stored
     */
    public int importCards(int numberOfLines) throws IOException {
        if (!Files.isRegularFile(importFile)) {
            throw new IOException("Card data file does not exist: " + importFile.toAbsolutePath());
        }

        int totalLines = countLines(importFile);
        int linesToImport = numberOfLines <= 0 ? totalLines : Math.min(numberOfLines, totalLines);
        int importedCards = 0;

        logger.info("Starting card import from {} ({} lines)", importFile, linesToImport);

        for (int startLine = 0; startLine < linesToImport; startLine += BATCH_SIZE) {
            int batchSize = Math.min(BATCH_SIZE, linesToImport - startLine);
            Set<Card> cards = CardsFromJsonParserFactory.parseBatchFromFile(
                    importFile.toString(),
                    startLine,
                    batchSize
            );
            cardRepository.saveAll(cards);
            importedCards += cards.size();

            if ((startLine + batchSize) % (BATCH_SIZE * 5) == 0) {
                logger.info("Processed {} lines; imported {} cards", startLine + batchSize, importedCards);
            }
        }

        logger.info("Card import completed: {} cards imported from {} lines", importedCards, linesToImport);
        return importedCards;
    }

    public void testImport(int maxLines) throws IOException {
        logger.info("Test import requested for {} lines; no cards were written", maxLines);
    }

    private int countLines(Path file) throws IOException {
        int count = 0;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            while (reader.readLine() != null) {
                count++;
            }
        }
        return count;
    }
}
