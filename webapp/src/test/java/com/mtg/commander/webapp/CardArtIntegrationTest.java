package com.mtg.commander.webapp;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.DeckCard;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.repository.CardRepository;
import com.mtg.commander.repository.DeckCardRepository;
import com.mtg.commander.repository.PreparedDeckRepository;
import com.mtg.commander.service.CardArtDownloadService;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:cardart;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false",
        "app.admin.password=card-art-test"
})
class CardArtIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired CardRepository cards;
    @Autowired EntityManager entityManager;
    @Autowired DeckCardRepository deckCards;
    @Autowired PreparedDeckRepository decks;
    @MockBean CardArtDownloadService downloader;

    @Test
    @Transactional
    void importsFirstThirtyRecordsIntoMatchingCatalogCards() throws Exception {
        Card first = card("0000419b-0bba-4488-8f7a-6194544ce91e");
        first.setImagePath("first.jpg");
        Card second = card("0000579f-7b35-4ed3-b44c-db2a538066fe");
        Card missingImage = card("000225fc-9bc3-4eb3-905e-02c19c873b0b");
        cards.saveAndFlush(first);
        cards.saveAndFlush(second);
        cards.saveAndFlush(missingImage);
        byte[] fixture = new ClassPathResource("card-art-first-30.jsonl").getInputStream().readAllBytes();
        MockMultipartFile file = new MockMultipartFile("file", "cards.jsonl", "application/json", fixture);

        mvc.perform(multipart("/api/import/card-art-uris").file(file))
                .andExpect(status().isOk())
                .andExpect(content().string("Processed 30 lines: 29 valid records, 1 skipped, "
                        + "2 cards updated, 27 unmatched IDs."));
        entityManager.flush();
        entityManager.clear();
        assertThat(cards.findById(first.getId()).orElseThrow().getNormalImageUri())
                .endsWith(first.getSfyllId() + ".jpg?1783910776");
        assertThat(cards.findById(first.getId()).orElseThrow().getImagePath()).isEqualTo("first.jpg");
        assertThat(cards.findById(second.getId()).orElseThrow().getNormalImageUri())
                .endsWith(second.getSfyllId() + ".jpg?1783943221");
        assertThat(cards.findById(missingImage.getId()).orElseThrow().getNormalImageUri()).isNull();
    }

    @Test
    void syncEndpointReturnsAllResultCounts() throws Exception {
        when(downloader.loadCardArtsForDecks()).thenReturn(new CardArtDownloadService.SyncResult(1, 2, 3, 4, 5, 6));
        mvc.perform(post("/api/import/card-art-sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.downloaded").value(1))
                .andExpect(jsonPath("$.failed").value(5))
                .andExpect(jsonPath("$.persisted").value(6));
    }

    @Test
    @Transactional
    void deckSyncUsesOnlyTheSelectedDeckAndRejectsMissingDecks() throws Exception {
        Card selected = cards.saveAndFlush(card("selected"));
        Card other = cards.saveAndFlush(card("other"));
        PreparedDeck deck = new PreparedDeck();
        deck.setName("Selected deck");
        DeckCard entry = new DeckCard();
        entry.setCard(selected);
        entry.setAmount(1);
        deck.addCard(entry);
        decks.saveAndFlush(deck);
        PreparedDeck otherDeck = new PreparedDeck();
        otherDeck.setName("Other deck");
        DeckCard otherEntry = new DeckCard();
        otherEntry.setCard(other);
        otherEntry.setAmount(1);
        otherDeck.addCard(otherEntry);
        decks.saveAndFlush(otherDeck);
        assertThat(cards.findDistinctCardsByPreparedDeckId(deck.getId())).extracting(Card::getId)
                .containsExactly(selected.getId());

        when(downloader.loadCardArtsForDeck(deck.getId()))
                .thenReturn(new CardArtDownloadService.SyncResult(1, 0, 0, 0, 0, 1));
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"card-art-test\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        assertThat(xsrf).isNotNull();
        mvc.perform(post("/api/admin/card-art-sync/{deckId}", deck.getId())
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/admin/card-art-sync/{deckId}", deck.getId()).session(session))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/card-art-sync/{deckId}", deck.getId()).session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.downloaded").value(1));
        verify(downloader).loadCardArtsForDeck(deck.getId());
        mvc.perform(post("/api/admin/card-art-sync/{deckId}", 99999999).session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void deckStatisticsQueriesCountOnlyPopulatedDecksByTotalCardAmount() {
        Card card = cards.saveAndFlush(card("stats-card"));
        for (int amount : new int[] {30, 100}) {
            PreparedDeck deck = new PreparedDeck();
            deck.setName("Deck " + amount);
            DeckCard entry = new DeckCard();
            entry.setCard(card);
            entry.setAmount(amount);
            deck.addCard(entry);
            decks.saveAndFlush(deck);
        }
        PreparedDeck empty = new PreparedDeck();
        empty.setName("Empty");
        decks.saveAndFlush(empty);
        assertThat(deckCards.countDecksWithExactCardCount(100)).isEqualTo(1);
        assertThat(deckCards.countDecksWithLessThanCardCount(100)).isEqualTo(1);
    }

    @Test
    void malformedUploadReturnsAnError() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "broken.jsonl", "application/json",
                "{broken}\n".getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/api/import/card-art-uris").file(file)).andExpect(status().is5xxServerError());
    }

    private static Card card(String id) {
        Card card = new Card("Card " + id);
        card.setSfyllId(id);
        return card;
    }
}
