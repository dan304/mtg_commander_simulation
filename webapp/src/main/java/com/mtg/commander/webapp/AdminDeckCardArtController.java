package com.mtg.commander.webapp;

import com.mtg.commander.service.CardsImportService;
import com.mtg.commander.service.CardArtDownloadService.SyncResult;
import com.mtg.commander.service.PreparedDeckService;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/card-art-sync")
public class AdminDeckCardArtController {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminDeckCardArtController.class);
    private final CardsImportService cardsImportService;
    private final PreparedDeckService preparedDeckService;

    public AdminDeckCardArtController(CardsImportService cardsImportService, PreparedDeckService preparedDeckService) {
        this.cardsImportService = cardsImportService;
        this.preparedDeckService = preparedDeckService;
    }

    @PostMapping("/{deckId}")
    public SyncResult syncDeckCardArt(@PathVariable long deckId) throws IOException {
        preparedDeckService.findDetails(deckId);
        try {
            return cardsImportService.loadCardArtsForDeck(deckId);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            LOGGER.warn("Deck card art synchronization interrupted", error);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Card art synchronization interrupted.",
                    error);
        }
    }
}
