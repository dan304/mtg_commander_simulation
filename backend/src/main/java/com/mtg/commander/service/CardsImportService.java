package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class CardsImportService {

    private static final Logger logger = LoggerFactory.getLogger(CardsImportService.class);
    private static final int BATCH_SIZE = 1000;

    private final CardImportBatchService batchService;
    private final Path importFile;

    public CardsImportService(
            CardImportBatchService batchService,
            @Value("${cards.import.file-path:import cards/default-cards-20261109100640.jsonl}") String importFilePath) {
        this.batchService = batchService;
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

        int importedCards = 0;
        int linesProcessed = 0;
        List<Card> cards = new ArrayList<>(BATCH_SIZE);

        logger.info("Starting card import from {} (line limit: {})", importFile, numberOfLines);

        try (BufferedReader reader = Files.newBufferedReader(importFile)) {
            String line;
            while ((numberOfLines <= 0 || linesProcessed < numberOfLines)
                    && (line = reader.readLine()) != null) {
                linesProcessed++;
                if (!line.isBlank()) {
                    cards.add(CardsFromJsonParserFactory.parseCard(line, linesProcessed));
                }
                if (linesProcessed % BATCH_SIZE == 0) {
                    importedCards += batchService.persistBatch(cards);
                    cards.clear();
                    if (linesProcessed % (BATCH_SIZE * 5) == 0) {
                        logger.info("Processed {} lines; imported {} cards", linesProcessed, importedCards);
                    }
                }
            }
        }
        if (!cards.isEmpty()) {
            importedCards += batchService.persistBatch(cards);
        }

        logger.info("Card import completed: {} cards imported from {} lines", importedCards, linesProcessed);
        return importedCards;
    }

}
