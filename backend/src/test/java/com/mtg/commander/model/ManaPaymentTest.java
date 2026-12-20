package com.mtg.commander.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ManaPaymentTest {
    @Test
    void parsesMultiDigitCostsAndDoesNotConfuseColourlessWithGenericMana() {
        List<GameCardInstance> forests = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            forests.add(card("Basic Land — Forest", ""));
        }
        ManaCost ghalta = ManaCost.parse("{10}{G}{G}");
        assertThat(pay(ghalta, forests, false, 40, false)).isFalse();
        forests.add(card("Basic Land — Forest", ""));
        assertThat(pay(ghalta, forests, false, 40, false)).isTrue();
        assertThat(pay(ManaCost.parse("{C}"), forests, false, 40, false)).isFalse();
        assertThat(pay(ManaCost.parse("{C}"), List.of(card("Artifact", "{T}: Add {C}{C}.")),
                false, 40, false)).isTrue();
    }

    @Test
    void hybridAndPhyrexianSymbolsAllowMixedPayments() {
        GameCardInstance forest = card("Basic Land — Forest", "");
        GameCardInstance swamp = card("Basic Land — Swamp", "");
        GameCardInstance ring = card("Artifact", "{T}: Add {C}{C}.");
        assertThat(pay(ManaCost.parse("{W/U}{2/G}"),
                List.of(card("Basic Land — Island", ""), ring), false, 40, false)).isTrue();
        assertThat(pay(ManaCost.parse("{1}{B/P}{B/P}"), List.of(forest, swamp), true, 3, false)).isTrue();
        assertThat(pay(ManaCost.parse("{1}{B/P}{B/P}"), List.of(forest, swamp), true, 2, false)).isFalse();
        assertThat(pay(ManaCost.parse("{1}{B/P}{B/P}"), List.of(forest, swamp), false, 40, false)).isFalse();
    }

    @Test
    void respectsSourceRestrictionsAndIgnoresQuotedOrConditionalAbilities() {
        GameCardInstance village = card("Land",
                "{T}: Add {C}.\n{T}: Add {G}. Spend this mana only to cast a creature spell.");
        GameCardInstance grant = card("Creature — Human",
                "Human creatures you control have \"{T}: Add one mana of any color.\"");
        GameCardInstance fanatic = card("Creature — Snake",
                "{T}: Add {G}.\nFerocious — {T}: Add {G}{G}{G}{G}. "
                        + "Activate only if you control a creature with power 4 or greater.");
        assertThat(pay(ManaCost.parse("{G}"), List.of(village), false, 40, false)).isFalse();
        assertThat(pay(ManaCost.parse("{G}"), List.of(village), false, 40, true)).isTrue();
        assertThat(pay(ManaCost.parse("{W}"), List.of(grant), false, 40, true)).isFalse();
        assertThat(pay(ManaCost.parse("{G}{G}"), List.of(fanatic), false, 40, true)).isFalse();
    }

    @Test
    void respectsLifeCostOfPainLandsAndHasteOnManaCreatures() {
        GameCardInstance brushland = card("Land",
                "{T}: Add {C}.\n{T}: Add {G} or {W}. This land deals 1 damage to you.");
        assertThat(pay(ManaCost.parse("{W}"), List.of(brushland), false, 1, false)).isFalse();
        assertThat(pay(ManaCost.parse("{W}"), List.of(brushland), false, 2, false)).isTrue();
        assertThat(pay(ManaCost.parse("{1}"), List.of(brushland), false, 1, false)).isTrue();
        GameCardInstance dork = card("Creature — Bird", "Flying, haste\n{T}: Add {G}.");
        dork.setSummoningSick(true);
        assertThat(pay(ManaCost.parse("{G}"), List.of(dork), false, 40, false)).isTrue();
        dork.setText("Flying\n{T}: Add {G}.");
        assertThat(pay(ManaCost.parse("{G}"), List.of(dork), false, 40, false)).isFalse();
        GameCardInstance hidden = card("Land", "{T}: Add {G}.");
        hidden.setFaceDown(true);
        assertThat(pay(ManaCost.parse("{G}"), List.of(hidden), false, 40, false)).isFalse();
    }

    @Test
    void describesAlternativeAndRestrictedOptionsFromAvailableSources() {
        GameCardInstance dual = card("Land — Forest Plains", "");
        dual.setName("Dual land");
        GameCardInstance village = card("Land",
                "{T}: Add {C}.\n{T}: Add {G}. Spend this mana only to cast a creature spell.");
        village.setName("Village");
        GameCardInstance pain = card("Land",
                "{T}: Add {C}.\n{T}: Add {G} or {W}. This land deals 1 damage to you.");
        pain.setName("Pain land");
        GameCardInstance ring = card("Artifact", "{T}: Add {C}{C}.");
        ring.setName("Ring");
        GameCardInstance tapped = card("Basic Land — Island", "");
        tapped.setTapped(true);
        GameCardInstance sick = card("Creature", "{T}: Add {G}.");
        sick.setSummoningSick(true);
        GameCardInstance unknown = card("Land", "This has no recognized mana ability.");
        List<ManaPayment.ManaSource> sources = ManaPayment.availableSources(
                List.of(dual, village, pain, tapped, unknown), List.of(ring, sick, dual), 2, Set.of());

        assertThat(sources).extracting(ManaPayment.ManaSource::name)
                .containsExactly("Dual land", "Village", "Pain land", "Ring");
        assertThat(sources.get(0).options()).containsExactly(
                new ManaPayment.ManaOption(Map.of("W", 1), 0, false),
                new ManaPayment.ManaOption(Map.of("G", 1), 0, false));
        assertThat(sources.get(1).options()).containsExactly(
                new ManaPayment.ManaOption(Map.of("C", 1), 0, false),
                new ManaPayment.ManaOption(Map.of("G", 1), 0, true));
        assertThat(sources.get(2).options()).contains(
                new ManaPayment.ManaOption(Map.of("W", 1), 1, false));
        assertThat(sources.get(3).options()).containsExactly(
                new ManaPayment.ManaOption(Map.of("C", 2), 0, false));
        assertThat(ManaPayment.availableSources(List.of(pain), List.of(), 1, Set.of()).get(0).options())
                .containsExactly(new ManaPayment.ManaOption(Map.of("C", 1), 0, false));
    }

    @Test
    void changingTheCostInvalidatesTheParsedCache() {
        GameCardInstance card = card("Instant", "");
        card.setManaCostString("{W}");
        assertThat(card.getManaCost().getColouredMana()).containsEntry("W", 1);
        card.setManaCostString("{10}{G}");
        assertThat(card.getManaCost().getColouredMana()).containsEntry("cl", 10).containsEntry("G", 1)
                .doesNotContainKey("W");
        assertThat(pay(ManaCost.parse("{Q}"), List.of(), false, 40, false)).isFalse();
    }

    private boolean pay(ManaCost cost, List<GameCardInstance> sources, boolean life, int lifePoints,
                        boolean creatureSpell) {
        return ManaPayment.canPay(cost, sources, List.of(), lifePoints, life, Set.of(), creatureSpell);
    }

    private GameCardInstance card(String type, String text) {
        GameCardInstance card = new GameCardInstance();
        card.setTypeLine(type);
        card.setText(text);
        return card;
    }
}
