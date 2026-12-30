package com.mtg.commander.service;

import com.mtg.commander.model.GameCardCounter;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.ManaPayment;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Simplified combat facts read from a card; unsupported abilities are left to manual resolution. */
final class CombatRules {
    private static final List<String> KEYWORDS = List.of("flying", "reach", "lifelink", "vigilance", "haste",
            "menace", "trample", "first strike", "double strike", "deathtouch", "infect", "wither", "defender");
    private static final Pattern MANUAL_TEXT = Pattern.compile(
            "(?i)\\b(protection from|prevent|toxic|whenever [^.\\n]*\\b(blocks|attacks|becomes blocked)"
                    + "|can't block|can't be blocked)\\b");

    private CombatRules() {}

    static boolean hasKeyword(GameCardInstance card, String keyword) {
        return card.getText() != null && Pattern.compile(
                "(?im)^\\s*(?:[a-z ]+,\\s*)*" + keyword
                        + "(?:\\s*,[^.\\n]*)?(?:\\s*\\([^\\n]*\\))?\\s*$").matcher(card.getText()).find();
    }

    /** Also honours keywords granted by attached auras and equipment. */
    static boolean has(GameCardInstance card, String keyword) {
        if (hasKeyword(card, keyword)) {
            return true;
        }
        Pattern granted = Pattern.compile("(?i)(enchanted|equipped) creature[^.\\n]*\\b(has|gains)\\b[^.\\n]*\\b"
                + keyword + "\\b");
        return card.getAttachedCards().stream()
                .anyMatch(attached -> attached.getText() != null && granted.matcher(attached.getText()).find());
    }

    static List<String> keywords(GameCardInstance card) {
        return KEYWORDS.stream().filter(keyword -> has(card, keyword)).toList();
    }

    static boolean needsManualReview(GameCardInstance card) {
        return (card.getText() != null && MANUAL_TEXT.matcher(card.getText()).find())
                || number(card.getPower()) == null || number(card.getToughness()) == null;
    }

    static int power(GameCardInstance card) {
        int bonus = card.getAttachedCards().stream().mapToInt(GameCardInstance::getPowerIncreaseFromText).sum();
        return orZero(number(card.getPower())) + counterModifier(card) + bonus;
    }

    static int toughness(GameCardInstance card) {
        int bonus = card.getAttachedCards().stream().mapToInt(GameCardInstance::getToughnessIncreaseFromText).sum();
        return orZero(number(card.getToughness())) + counterModifier(card) + bonus;
    }

    /** Null when the creature may attack, otherwise why it may not. */
    static String attackRestriction(GameCardInstance card) {
        List<String> reasons = new ArrayList<>(restrictions(card));
        if (has(card, "defender")) {
            reasons.add("has defender");
        }
        if (card.isSummoningSick() && !has(card, "haste")) {
            reasons.add("summoning sick");
        }
        return reasons.isEmpty() ? null : String.join(", ", reasons);
    }

    /** Null when the creature may block, otherwise why it may not. */
    static String blockRestriction(GameCardInstance card) {
        List<String> reasons = restrictions(card);
        return reasons.isEmpty() ? null : String.join(", ", reasons);
    }

    private static List<String> restrictions(GameCardInstance card) {
        List<String> reasons = new ArrayList<>();
        if (card.isFaceDown()) {
            reasons.add("face down");
        }
        if (!ManaPayment.isCreature(card)) {
            reasons.add("not a creature");
        }
        if (card.isTapped()) {
            reasons.add("tapped");
        }
        return reasons;
    }

    private static int counterModifier(GameCardInstance card) {
        return card.getCounters().stream().mapToInt((GameCardCounter counter) -> switch (counter.getType()) {
            case "+1/+1" -> counter.getAmount();
            case "-1/-1" -> -counter.getAmount();
            default -> 0;
        }).sum();
    }

    private static Integer number(String value) {
        try {
            return value == null ? null : Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }
}
