package com.mtg.commander.model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ManaCost {
    private static final Logger LOGGER = LoggerFactory.getLogger(ManaCost.class);
    private static final Pattern SYMBOL = Pattern.compile("\\{([^{}]+)}");
    private Map<String, Integer> colouredMana = new HashMap<>();
    private Set<String> alternativeCosts = new HashSet<>();
    private boolean phyrexian;
    private boolean canPayWithLife;
    private boolean valid = true;
    private int commanderTax;

    public static ManaCost parse(String text) {
        ManaCost cost = new ManaCost();
        if (text == null || text.isBlank()) {
            cost.valid = false;
            LOGGER.warn("Cannot evaluate a spell without a mana cost");
            return cost;
        }
        Matcher matcher = SYMBOL.matcher(text);
        int end = 0;
        while (matcher.find()) {
            if (matcher.start() != end) {
                cost.valid = false;
                break;
            }
            String symbol = matcher.group(1).toUpperCase(Locale.ROOT);
            if (symbol.matches("\\d+")) {
                try {
                    cost.addColourToMap("cl", Integer.parseInt(symbol));
                } catch (NumberFormatException ex) {
                    cost.valid = false;
                }
            } else if (symbol.matches("[WUBRGC]") || symbol.matches("[WUBRG]/[WUBRG]")
                    || symbol.matches("2/[WUBRG]") || symbol.matches("[WUBRG]/P")) {
                cost.addColourToMap(symbol, 1);
                cost.phyrexian |= symbol.endsWith("/P");
            } else if (!symbol.equals("X")) {
                cost.valid = false;
            }
            end = matcher.end();
        }
        cost.valid &= end == text.length();
        if (!cost.valid) {
            LOGGER.warn("Unsupported or malformed mana cost: {}", text);
        }
        return cost;
    }

    public void addColourToMap(String colour, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Negative mana cost");
        }
        colouredMana.merge(colour, amount, Integer::sum);
    }

    public void addColourToMap(Entry<String, Integer> manaToAdd) {
        addColourToMap(manaToAdd.getKey(), manaToAdd.getValue());
    }

    public Map<String, Integer> getColouredMana() {
        return colouredMana;
    }

    public void setColouredMana(Map<String, Integer> coloredMana) {
        if (coloredMana.values().stream().anyMatch(value -> value == null || value < 0)) {
            throw new IllegalArgumentException("Negative mana cost");
        }
        this.colouredMana = coloredMana;
    }

    public int getCommanderTax() {
        return commanderTax;
    }

    public void setCommanderTax(int commanderTax) {
        if (commanderTax < 0) {
            throw new IllegalArgumentException("Negative commander tax");
        }
        this.commanderTax = commanderTax;
    }

    public Set<String> getAlternativeCosts() {
        return alternativeCosts;
    }

    public void setAlternativeCosts(Set<String> alternativeCosts) {
        this.alternativeCosts = alternativeCosts;
    }

    public boolean isPhyrexian() {
        return phyrexian;
    }

    public void setPhyrexian(boolean phyrexian) {
        this.phyrexian = phyrexian;
    }

    public boolean canPayWithLife() {
        return canPayWithLife;
    }

    public void setCanPayWithLife(boolean canPayWithLife) {
        this.canPayWithLife = canPayWithLife;
    }

    public ManaCost calculateLifeAndRemainingManaCost() {
        ManaCost result = new ManaCost();
        result.valid = valid;
        result.commanderTax = commanderTax;
        colouredMana.forEach((key, value) -> result.addColourToMap(key.endsWith("/P") ? "lp" : key,
                key.endsWith("/P") ? value * 2 : value));
        return result;
    }

    public boolean coversManaCost(ManaCost otherManaCost) {
        return (long) colouredMana.getOrDefault("cl", 0) + commanderTax
                >= (long) otherManaCost.colouredMana.getOrDefault("cl", 0) + otherManaCost.commanderTax
                && otherManaCost.colouredMana.entrySet().stream()
                .filter(entry -> !entry.getKey().equals("cl"))
                .allMatch(entry -> colouredMana.getOrDefault(entry.getKey(), 0) >= entry.getValue());
    }

    public boolean canBePaidByManaPool(List<GameCardInstance> availableLands,
                                       List<GameCardInstance> manaDorks, int lifepoints) {
        return ManaPayment.canPay(this, availableLands, manaDorks, lifepoints, false, Set.of(), false);
    }

    boolean isValid() {
        return valid;
    }
}
