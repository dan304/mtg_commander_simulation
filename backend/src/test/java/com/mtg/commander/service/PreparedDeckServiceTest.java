package com.mtg.commander.service;

import com.mtg.commander.dto.PreparedDeckUpdateDto;
import com.mtg.commander.dto.PreparedDeckDetailsDto;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.CardType;
import com.mtg.commander.model.DeckCard;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.repository.PreparedDeckRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PreparedDeckServiceTest {
    @TempDir
    Path artDirectory;

    @Test
    void importSkipsSideboardAndMarksCommanderAfterIt() throws Exception {
        PreparedDeckRepository repository = mock(PreparedDeckRepository.class);
        when(repository.save(org.mockito.ArgumentMatchers.any(PreparedDeck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CardService cards = mock(CardService.class);
        for (String name : List.of("Forest", "Bolt", "Boss")) {
            Card card = new Card();
            card.setName(name);
            when(cards.findCardByName(name)).thenReturn(Optional.of(card));
        }
        PreparedDeckService service = new PreparedDeckService(cards, repository, artDirectory.toString());
        String text = "32 Forest\n1 Bolt\n\nSIDEBOARD:\n1 Unknown Sideboard Card\n\n1 Boss\n";

        PreparedDeck deck = service.importPreparedDeck(
                new java.io.ByteArrayInputStream(text.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

        assertThat(deck.getCardInDeck()).extracting(entry -> entry.getCard().getName())
                .containsExactly("Forest", "Bolt", "Boss");
        assertThat(deck.getCardInDeck()).filteredOn(DeckCard::isCommander)
                .extracting(entry -> entry.getCard().getName()).containsExactly("Boss");
    }

    @Test
    void updatesAndReturnsDeckNameAndDescription() {
        PreparedDeckRepository repository = mock(PreparedDeckRepository.class);
        PreparedDeck deck = new PreparedDeck();
        ReflectionTestUtils.setField(deck, "id", 12L);
        when(repository.findById(12L)).thenReturn(Optional.of(deck));
        PreparedDeckService service = new PreparedDeckService(mock(CardService.class), repository, artDirectory.toString());

        PreparedDeckDetailsDto updated = service.updateDetails(12L, new PreparedDeckUpdateDto("  New name  ", "Deck notes", null));

        assertThat(updated.id()).isEqualTo(12L);
        assertThat(updated.name()).isEqualTo("New name");
        assertThat(updated.description()).isEqualTo("Deck notes");
        assertThat(deck.getName()).isEqualTo("New name");
    }

    @Test
    void rejectsBlankDeckNames() {
        PreparedDeckService service = new PreparedDeckService(
                mock(CardService.class), mock(PreparedDeckRepository.class), artDirectory.toString());

        assertThatThrownBy(() -> service.updateDetails(12L, new PreparedDeckUpdateDto("  ", "", null)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Deck name must not be blank");
    }

    @Test
    void exposesOnlySafeExistingCardArtPaths() throws Exception {
        PreparedDeckRepository repository = mock(PreparedDeckRepository.class);
        PreparedDeck deck = new PreparedDeck();
        DeckCard local = deckCard(1L, "Local", 1, false, false);
        local.getCard().setImagePath("Local-card.jpg");
        Files.writeString(artDirectory.resolve("Local-card.jpg"), "image");
        DeckCard unsafe = deckCard(2L, "Unsafe", 1, false, false);
        unsafe.getCard().setImagePath("../secret.jpg");
        DeckCard missing = deckCard(3L, "Missing", 1, false, false);
        missing.getCard().setImagePath("missing.jpg");
        deck.addCard(local);
        deck.addCard(unsafe);
        deck.addCard(missing);
        when(repository.findById(12L)).thenReturn(Optional.of(deck));
        PreparedDeckDetailsDto result = new PreparedDeckService(mock(CardService.class), repository,
                artDirectory.toString()).findDetails(12L);
        assertThat(result.cards()).extracting("imagePath").containsExactly("Local-card.jpg", null, null);
    }

    @Test
    void removesCardsAndChangesOnlyBasicLandAmounts() {
        PreparedDeckRepository repository = mock(PreparedDeckRepository.class);
        PreparedDeck deck = new PreparedDeck();
        ReflectionTestUtils.setField(deck, "id", 12L);
        DeckCard forest = deckCard(1L, "Forest", 10, false, true);
        DeckCard bolt = deckCard(2L, "Bolt", 1, false, false);
        DeckCard commander = deckCard(3L, "Boss", 1, true, false);
        deck.addCard(forest);
        deck.addCard(bolt);
        deck.addCard(commander);
        when(repository.findById(12L)).thenReturn(Optional.of(deck));
        PreparedDeckService service = new PreparedDeckService(mock(CardService.class), repository, artDirectory.toString());

        PreparedDeckDetailsDto updated = service.updateDetails(12L, new PreparedDeckUpdateDto("Deck", null, List.of(
                new PreparedDeckUpdateDto.CardAmount(1L, 7), new PreparedDeckUpdateDto.CardAmount(3L, 1))));

        assertThat(updated.cards()).extracting("cardName").containsExactly("Forest", "Boss");
        assertThat(forest.getAmount()).isEqualTo(7);

        assertThatThrownBy(() -> service.updateDetails(12L, new PreparedDeckUpdateDto("Deck", null, List.of(
                new PreparedDeckUpdateDto.CardAmount(1L, 7), new PreparedDeckUpdateDto.CardAmount(3L, 2)))))
                .hasMessageContaining("Only the amount of basic lands");
        assertThatThrownBy(() -> service.updateDetails(12L, new PreparedDeckUpdateDto("Deck", null, List.of(
                new PreparedDeckUpdateDto.CardAmount(1L, 7)))))
                .hasMessageContaining("commander cannot be removed");
    }

    private static DeckCard deckCard(Long id, String name, int amount, boolean commander, boolean basicLand) {
        Card card = new Card();
        card.setName(name);
        card.setType(basicLand
                ? Set.of(new CardType("Basic", "SUPERTYPE"), new CardType("Land", "CARD_TYPE"))
                : Set.of(new CardType("Instant", "CARD_TYPE")));
        DeckCard deckCard = new DeckCard();
        ReflectionTestUtils.setField(deckCard, "id", id);
        deckCard.setCard(card);
        deckCard.setAmount(amount);
        deckCard.setCommander(commander);
        return deckCard;
    }
}
