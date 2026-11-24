package com.mtg.commander.service;

import com.mtg.commander.dto.PreparedDeckUpdateDto;
import com.mtg.commander.model.Card;
import com.mtg.commander.model.CardType;
import com.mtg.commander.model.DeckCard;
import com.mtg.commander.model.PreparedDeck;
import com.mtg.commander.repository.PreparedDeckRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PreparedDeckServiceTest {
    @Test
    void updatesAndReturnsDeckNameAndDescription() {
        PreparedDeckRepository repository = mock(PreparedDeckRepository.class);
        PreparedDeck deck = new PreparedDeck();
        ReflectionTestUtils.setField(deck, "id", 12L);
        when(repository.findById(12L)).thenReturn(Optional.of(deck));
        PreparedDeckService service = new PreparedDeckService(mock(CardService.class), repository);

        var updated = service.updateDetails(12L, new PreparedDeckUpdateDto("  New name  ", "Deck notes", null));

        assertThat(updated.id()).isEqualTo(12L);
        assertThat(updated.name()).isEqualTo("New name");
        assertThat(updated.description()).isEqualTo("Deck notes");
        assertThat(deck.getName()).isEqualTo("New name");
    }

    @Test
    void rejectsBlankDeckNames() {
        PreparedDeckService service = new PreparedDeckService(
                mock(CardService.class), mock(PreparedDeckRepository.class));

        assertThatThrownBy(() -> service.updateDetails(12L, new PreparedDeckUpdateDto("  ", "", null)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Deck name must not be blank");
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
        PreparedDeckService service = new PreparedDeckService(mock(CardService.class), repository);

        var updated = service.updateDetails(12L, new PreparedDeckUpdateDto("Deck", null, List.of(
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
