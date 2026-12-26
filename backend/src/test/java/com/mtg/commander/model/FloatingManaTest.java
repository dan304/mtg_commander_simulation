package com.mtg.commander.model;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FloatingManaTest {
    @Test
    void expirationClearsThePoolUnlessDisabled() {
        PlayerGameState player = new PlayerGameState();
        player.addFloatingMana("U", 2);
        player.expireFloatingMana();
        assertThat(player.getFloatingMana()).isEmpty();
        player.setFloatingManaExpires(false);
        player.addFloatingMana("C", 3);
        player.expireFloatingMana();
        assertThat(player.getFloatingMana()).containsExactlyEntriesOf(Map.of("C", 3));
        player.setFloatingManaExpires(true);
        player.expireFloatingMana();
        assertThat(player.getFloatingMana()).isEmpty();
    }

    @Test
    void addsColoursAndEntriesAndDefensivelyCopiesValidatedMaps() {
        PlayerGameState player = new PlayerGameState();
        player.addFloatingMana(" u ", 2);
        player.addFloatingMana(Map.entry("U", 3));
        player.addFloatingMana("C", 1);
        assertThat(player.getFloatingMana()).containsExactlyInAnyOrderEntriesOf(Map.of("U", 5, "C", 1));
        Map<String, Integer> replacement = new HashMap<>(Map.of("g", 4));
        player.setFloatingMana(replacement);
        replacement.put("g", 8);
        assertThat(player.getFloatingMana()).containsExactlyEntriesOf(Map.of("G", 4));
        assertThatThrownBy(() -> player.setFloatingMana(Map.of("G", 1, "X", 1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(player.getFloatingMana()).containsExactlyEntriesOf(Map.of("G", 4));
    }

    @Test
    void rejectsNegativeUnknownAndOverflowingManaWithoutChangingThePool() {
        PlayerGameState player = new PlayerGameState();
        player.addFloatingMana("W", Integer.MAX_VALUE);
        assertThatThrownBy(() -> player.addFloatingMana("W", 1)).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> player.addFloatingMana("U", -1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> player.addFloatingMana("W/U", 1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(player.getFloatingMana()).containsExactlyEntriesOf(Map.of("W", Integer.MAX_VALUE));
    }
}
