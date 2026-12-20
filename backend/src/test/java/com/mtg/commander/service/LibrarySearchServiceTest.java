package com.mtg.commander.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.repository.CardTypeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class LibrarySearchServiceTest {
    private final LibrarySearchService searches = new LibrarySearchService(
            new ObjectMapper(), mock(CardTypeRepository.class));

    @Test
    void groupedEligibilityAlsoRestrictsFallbackAndUsesOriginalSections() {
        List<GameCardInstance> library = new ArrayList<>();
        for (long i = 1; i <= 83; i++) {
            library.add(card(i, "Creature", ""));
        }
        library.get(1).setTypeLine("Legendary Creature — Elf");
        library.get(1).setText("Draw a card");
        library.get(45).setTypeLine("Legendary Artifact");
        library.get(46).setTypeLine("Creature — Legendary");
        LibrarySearchService.Eligibility eligibility = new LibrarySearchService.Eligibility(List.of(
                new LibrarySearchService.TypeOption(1L, "Legendary", "SUPERTYPE"),
                new LibrarySearchService.TypeOption(2L, "Creature", "CARD_TYPE"),
                new LibrarySearchService.TypeOption(3L, "Artifact", "CARD_TYPE")), List.of());
        LibrarySearchService.Spec spec = searches.validate(new LibrarySearchService.Spec(
                "FILTERED", "draw", List.of(), false, "HAND", true, true, false));
        LibrarySearchService.Candidates candidates = searches.candidates(library, spec, eligibility, 2);
        assertThat(candidates.primary()).extracting(GameCardInstance::getId).containsExactly(2L);
        assertThat(candidates.fallback()).extracting(GameCardInstance::getId).containsExactly(46L);
        assertThat(candidates.fallbackLimit()).isEqualTo(1);
        LibrarySearchService.Spec section = searches.validate(new LibrarySearchService.Spec(
                "SECTION", "", List.of(), true, "HAND", false, false, false));
        assertThat(searches.candidates(library, section,
                new LibrarySearchService.Eligibility(List.of(), List.of()), 1).primary()).hasSize(42);
    }

    @Test
    void exactWhitelistIntersectsTypeFilterAndWordBoundaries() {
        GameCardInstance elf = card(1, "Legendary Creature — Elf", "");
        GameCardInstance elfWarrior = card(2, "Legendary Creature — Elf Warrior", "");
        GameCardInstance cat = card(3, "Legendary Creature — Cat", "");
        LibrarySearchService.Eligibility eligibility = new LibrarySearchService.Eligibility(
                List.of(new LibrarySearchService.TypeOption(1L, "Elf", "SUBTYPE")), List.of(2L, 3L));
        LibrarySearchService.Spec spec = searches.validate(new LibrarySearchService.Spec(
                "SECTION", "", List.of(), true, "HAND", false, false, false));
        assertThat(searches.candidates(List.of(elf, elfWarrior, cat), spec, eligibility, 2).primary())
                .extracting(GameCardInstance::getId).containsExactly(2L);
    }

    private static GameCardInstance card(long id, String type, String text) {
        GameCardInstance card = new GameCardInstance();
        ReflectionTestUtils.setField(card, "id", id);
        card.setTypeLine(type);
        card.setText(text);
        return card;
    }
}
