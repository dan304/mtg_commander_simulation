package com.mtg.commander.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CommanderCostTest {
    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void twoGenericAndOneBlueCostsFourOrSixGenericWithTaxWithoutChangingBaseCosts(int tax) {
        GameCardInstance commander = new GameCardInstance();
        commander.setManaCostString("{2}{U}");
        commander.setCommander(true);
        commander.setCommanderManaTax(tax);
        assertThat(commander.getManaCost(false).getCommanderTax()).isZero();
        ManaCost effective = commander.getManaCost(true);
        ManaCost expected = ManaCost.parse("{" + (2 + tax) + "}{U}");
        assertThat(effective.coversManaCost(expected)).isTrue();
        assertThat(expected.coversManaCost(effective)).isTrue();
        assertThat(ManaCost.parse("{" + (1 + tax) + "}{U}").coversManaCost(effective)).isFalse();
        assertThat(effective.getColouredMana()).containsExactlyInAnyOrderEntriesOf(Map.of("cl", 2, "U", 1));
        ManaPayment.Payment payment = ManaPayment.findPayment(effective, List.of(), List.of(),
                40, true, Set.of(), true, Map.of("C", 2 + tax, "U", 1));
        assertThat(payment.manaSpent()).containsExactlyInAnyOrderEntriesOf(Map.of("C", 2L + tax, "U", 1L));
        assertThat(payment.floatingManaRemaining()).isEmpty();
        assertThat(ManaPayment.findPayment(effective, List.of(), List.of(), 40, true, Set.of(), true,
                Map.of("C", 1 + tax, "U", 1))).isNull();
        assertThat(commander.getManaCost(true).getCommanderTax()).isEqualTo(tax);
        assertThat(commander.getManaCostString()).isEqualTo("{2}{U}");
        commander.setCommander(false);
        ManaPayment.Payment ordinary = ManaPayment.findPayment(commander.getManaCost(true), List.of(), List.of(),
                40, true, Set.of(), true, Map.of("C", 2, "U", 1));
        assertThat(ordinary.manaSpent()).containsExactlyInAnyOrderEntriesOf(Map.of("C", 2L, "U", 1L));
        assertThat(commander.getManaCostString()).isEqualTo("{2}{U}");
    }

    @Test
    void taxIsInstanceSpecificAndNeverAccumulatesInPrintedCost() {
        GameCardInstance commander = new GameCardInstance();
        commander.setManaCostString("{1}{W/P}{X}");
        commander.setCommander(true);
        commander.setCommanderManaTax(2);
        assertThat(commander.getManaCost(true).getCommanderTax()).isEqualTo(2);
        assertThat(commander.getManaCost(true).getColouredMana()).containsEntry("cl", 1).containsEntry("W/P", 1);
        assertThat(commander.getManaCost(true).getCommanderTax()).isEqualTo(2);
        commander.setCommanderManaTax(4);
        assertThat(commander.getManaCost(true).calculateLifeAndRemainingManaCost().getCommanderTax()).isEqualTo(4);
        assertThat(commander.getManaCostString()).isEqualTo("{1}{W/P}{X}");
        commander.setCommander(false);
        assertThat(commander.getManaCost(true).getCommanderTax()).isZero();
        assertThatIllegalArgumentException().isThrownBy(() -> commander.setCommanderManaTax(-1));
        assertThatIllegalArgumentException().isThrownBy(() -> commander.getManaCost(true).setCommanderTax(-1));
    }

    @Test
    void taxIsGenericForPaymentAndCostComparison() {
        ManaCost cost = ManaCost.parse("{W/U}{G/P}");
        cost.setCommanderTax(2);
        GameCardInstance island = land("Island");
        GameCardInstance forest = land("Forest");
        assertThat(ManaPayment.canPay(cost, List.of(island, forest), List.of(), 3, true, Set.of(), true)).isFalse();
        assertThat(ManaPayment.canPay(cost, List.of(island, forest, land("Forest")), List.of(),
                3, true, Set.of(), true)).isTrue();
        assertThat(ManaPayment.canPay(cost, List.of(island, forest, land("Forest")), List.of(),
                2, true, Set.of(), true)).isFalse();
        ManaCost available = ManaCost.parse("{2}{W/U}{G/P}");
        assertThat(available.coversManaCost(cost)).isTrue();
        available.setCommanderTax(1);
        cost.setCommanderTax(4);
        assertThat(available.coversManaCost(cost)).isFalse();
    }

    private GameCardInstance land(String type) {
        GameCardInstance card = new GameCardInstance();
        card.setTypeLine("Basic Land — " + type);
        return card;
    }

    @Test
    void concretePaymentsPreferManaToPhyrexianLifeAndDoNotMutateSources() {
        ManaCost cost = ManaCost.parse("{W/U}{G/P}");
        cost.setCommanderTax(2);
        List<GameCardInstance> lands = List.of(land("Island"), land("Forest"), land("Forest"), land("Forest"));
        ManaPayment.Payment mana = ManaPayment.findPayment(cost, lands, List.of(), 3, true, Set.of(), true);
        assertThat(mana.sources()).containsExactlyElementsOf(lands);
        assertThat(mana.lifeCost()).isZero();
        ManaPayment.Payment phyrexian = ManaPayment.findPayment(cost, lands.subList(0, 3),
                List.of(), 3, true, Set.of(), true);
        assertThat(phyrexian.sources()).hasSize(3);
        assertThat(phyrexian.lifeCost()).isEqualTo(2);
        assertThat(ManaPayment.findPayment(cost, lands.subList(0, 3),
                List.of(), 2, true, Set.of(), true)).isNull();
        assertThat(lands).noneMatch(GameCardInstance::isTapped);
    }

    @Test
    void concretePaymentUsesMultiManaSourcesAndAccountsForPain() {
        GameCardInstance rock = new GameCardInstance();
        rock.setTypeLine("Artifact");
        rock.setText("{T}: Add {C}{C}.");
        GameCardInstance pain = new GameCardInstance();
        pain.setTypeLine("Land");
        pain.setText("{T}: Add {U}. This land deals 1 damage to you.");
        ManaPayment.Payment payment = ManaPayment.findPayment(ManaCost.parse("{2}{U}"),
                List.of(pain), List.of(rock), 3, true, Set.of(), true);
        assertThat(payment.sources()).containsExactly(pain, rock);
        assertThat(payment.lifeCost()).isEqualTo(1);
        GameCardInstance island = land("Island");
        ManaPayment.Payment painless = ManaPayment.findPayment(ManaCost.parse("{U}"),
                List.of(pain, island), List.of(), 3, true, Set.of(), true);
        assertThat(painless.sources()).containsExactly(island);
        assertThat(painless.lifeCost()).isZero();
        assertThat(ManaPayment.findPayment(ManaCost.parse("{2}{U}"),
                List.of(pain), List.of(rock), 1, true, Set.of(), true)).isNull();
        assertThat(rock.isTapped()).isFalse();
        assertThat(pain.isTapped()).isFalse();
    }
}
