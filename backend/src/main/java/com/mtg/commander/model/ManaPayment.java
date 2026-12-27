package com.mtg.commander.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Floating-mana payment and conservative evaluation of immediately available tap abilities.
 */
public final class ManaPayment {
    private static final String COLOURS = "WUBRGC";
    private static final Pattern TAP_ABILITY = Pattern.compile(
            "(?im)^\\s*\\{T}:\\s*Add ([^\\r\\n.]+)(?:\\.([^\\r\\n]*))?");
    private static final Pattern SYMBOL = Pattern.compile("\\{([WUBRGC])}");
    private static final String[] BASIC_TYPES = {"Plains", "Island", "Swamp", "Mountain", "Forest"};

    private ManaPayment() {
    }

    public static boolean canPay(ManaCost cost, List<GameCardInstance> lands, List<GameCardInstance> battlefield,
                                 int life, boolean payLife, Set<String> commanderColours, boolean creatureSpell) {
        return findPayment(cost, lands, battlefield, life, payLife, commanderColours, creatureSpell) != null;
    }

    public static boolean canPay(ManaCost cost, List<GameCardInstance> lands, List<GameCardInstance> battlefield,
                                 int life, boolean payLife, Set<String> commanderColours, boolean creatureSpell,
                                 Map<String, Integer> floatingMana) {
        return findPayment(cost, lands, battlefield, life, payLife, commanderColours, creatureSpell, floatingMana) != null;
    }

    public record Payment(List<GameCardInstance> sources, int lifeCost, Map<String, Long> manaSpent,
                          Map<String, Integer> floatingManaRemaining) {
        public Payment {
            sources = List.copyOf(sources);
            manaSpent = Map.copyOf(manaSpent);
            floatingManaRemaining = Map.copyOf(floatingManaRemaining);
        }
    }

    private static final class Solution {
        private Option[] selected;
        private int life;
        private long[] remaining;
    }

    public static Payment findPayment(ManaCost cost, List<GameCardInstance> lands, List<GameCardInstance> battlefield,
                                       int life, boolean payLife, Set<String> commanderColours, boolean creatureSpell) {
        return findPayment(cost, lands, battlefield, life, payLife, commanderColours, creatureSpell, Map.of());
    }

    public static Payment findPayment(ManaCost cost, List<GameCardInstance> lands, List<GameCardInstance> battlefield,
                                       int life, boolean payLife, Set<String> commanderColours, boolean creatureSpell,
                                       Map<String, Integer> floatingMana) {
        if (!cost.isValid() || life <= 0) {
            return null;
        }
        int originalLife = life;
        Map<String, Integer> validatedMana = PlayerGameState.normalizeFloatingMana(floatingMana);
        long[] initialPool = new long[6];
        for (int colour = 0; colour < COLOURS.length(); colour++) {
            initialPool[colour] = validatedMana.getOrDefault(String.valueOf(COLOURS.charAt(colour)), 0);
        }
        List<String> requirements = new ArrayList<>();
        long generic = (long) cost.getColouredMana().getOrDefault("cl", 0) + cost.getCommanderTax();
        life -= cost.getColouredMana().getOrDefault("lp", 0);
        for (Map.Entry<String, Integer> entry : cost.getColouredMana().entrySet()) {
            if (entry.getValue() < 0) {
                throw new IllegalArgumentException("Negative mana cost: " + entry.getKey());
            }
            if (!entry.getKey().equals("cl") && !entry.getKey().equals("lp")) {
                for (int i = 0; i < entry.getValue(); i++) {
                    requirements.add(entry.getKey());
                }
            }
        }
        requirements.sort((String a, String b) -> Integer.compare(a.length(), b.length()));
        List<List<Option>> sources = new ArrayList<>();
        List<GameCardInstance> sourceCards = new ArrayList<>();
        Set<GameCardInstance> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        List<GameCardInstance> cards = new ArrayList<>(lands);
        cards.addAll(battlefield);
        for (GameCardInstance card : cards) {
            if (seen.add(card) && isAvailable(card)) {
                List<Option> options = options(card, commanderColours, creatureSpell);
                if (!options.isEmpty()) {
                    sources.add(options);
                    sourceCards.add(card);
                }
            }
        }
        Solution solution = new Solution();
        Option[] selected = new Option[sources.size()];
        boolean paid = pay(requirements, 0, generic, life, false, initialPool.clone(), new BitSet(), List.of(),
                new HashSet<>(), selected, solution, initialPool)
                || pay(requirements, 0, generic, life, false, initialPool.clone(), new BitSet(), sources,
                new HashSet<>(), selected, solution, initialPool);
        if (!paid && payLife) {
            paid = pay(requirements, 0, generic, life, true, initialPool.clone(), new BitSet(), List.of(),
                    new HashSet<>(), selected, solution, initialPool)
                    || pay(requirements, 0, generic, life, true, initialPool.clone(), new BitSet(), sources,
                    new HashSet<>(), selected, solution, initialPool);
        }
        if (!paid) {
            return null;
        }
        List<GameCardInstance> tapped = new ArrayList<>();
        long[] available = initialPool.clone();
        for (int index = 0; index < sourceCards.size(); index++) {
            if (solution.selected[index] != null) {
                tapped.add(sourceCards.get(index));
                add(available, solution.selected[index].mana(), 1);
            }
        }
        Map<String, Long> spent = new LinkedHashMap<>();
        Map<String, Integer> remaining = new LinkedHashMap<>();
        for (int colour = 0; colour < COLOURS.length(); colour++) {
            String symbol = String.valueOf(COLOURS.charAt(colour));
            long usedMana = available[colour] - solution.remaining[colour];
            if (usedMana > 0) {
                spent.put(symbol, usedMana);
            }
            int retained = (int) Math.max(0, initialPool[colour] - usedMana);
            if (retained > 0) {
                remaining.put(symbol, retained);
            }
        }
        return new Payment(tapped, originalLife - solution.life, spent, remaining);
    }

    /**
     * Describe the same immediate tap abilities used by the payment estimate.
     * Each source can be used only once; its options are alternatives.
     */
    public static List<ManaSource> availableSources(List<GameCardInstance> lands, List<GameCardInstance> battlefield,
                                                     int life, Set<String> commanderColours) {
        List<ManaSource> result = new ArrayList<>();
        Set<GameCardInstance> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        List<GameCardInstance> cards = new ArrayList<>(lands);
        cards.addAll(battlefield);
        for (GameCardInstance card : cards) {
            if (!seen.add(card) || !isAvailable(card)) {
                continue;
            }
            List<ManaOption> unrestricted = describeOptions(options(card, commanderColours, false), life, false);
            List<ManaOption> creatureOptions = describeOptions(options(card, commanderColours, true), life, false);
            List<ManaOption> all = new ArrayList<>(unrestricted);
            for (ManaOption option : creatureOptions) {
                if (!unrestricted.contains(option)) {
                    all.add(new ManaOption(option.mana(), option.lifeCost(), true));
                }
            }
            if (!all.isEmpty()) {
                result.add(new ManaSource(card.getId(), card.getName(), List.copyOf(all)));
            }
        }
        return List.copyOf(result);
    }

    private static List<ManaOption> describeOptions(List<Option> options, int life, boolean creatureOnly) {
        List<ManaOption> result = new ArrayList<>();
        for (Option option : options) {
            if (life <= option.life()) {
                continue;
            }
            Map<String, Integer> mana = new LinkedHashMap<>();
            for (int i = 0; i < COLOURS.length(); i++) {
                if (option.mana()[i] > 0) {
                    mana.put(String.valueOf(COLOURS.charAt(i)), option.mana()[i]);
                }
            }
            ManaOption described = new ManaOption(mana, option.life(), creatureOnly);
            if (!result.contains(described)) {
                result.add(described);
            }
        }
        return result;
    }

    private static boolean isAvailable(GameCardInstance card) {
        return !card.isFaceDown() && !card.isTapped()
                && !(isCreature(card) && card.isSummoningSick() && !hasHaste(card));
    }

    public record ManaSource(Long instanceId, String name, List<ManaOption> options) {
    }

    public record ManaOption(Map<String, Integer> mana, int lifeCost, boolean creatureSpellOnly) {
    }

    public static boolean isLand(GameCardInstance card) {
        return hasType(card, "Land");
    }

    public static boolean isCreature(GameCardInstance card) {
        return hasType(card, "Creature");
    }

    private static boolean hasType(GameCardInstance card, String type) {
        String typeLine = card.getTypeLine();
        return typeLine != null && Pattern.compile("(?i)\\b" + type + "\\b").matcher(typeLine.split("//")[0]).find();
    }

    private static boolean hasHaste(GameCardInstance card) {
        return card.getText() != null && Pattern.compile(
                "(?im)^\\s*(?:[a-z ]+,\\s*)*haste(?:\\s*,[^.\\n]*)?(?:\\s*\\([^\\n]*\\))?\\s*$")
                .matcher(card.getText()).find();
    }

    public static Set<String> commanderColours(GameCardInstance commander) {
        Set<String> colours = new HashSet<>();
        if (commander == null) {
            return colours;
        }
        for (String colour : commander.getColours()) {
            if (colour != null) {
                for (Colour value : Colour.values()) {
                    if (value.name().equalsIgnoreCase(colour) || value.getSymbol().equalsIgnoreCase(colour)) {
                        colours.add(value.getSymbol().substring(0, 1));
                    }
                }
            }
        }
        String allText = String.valueOf(commander.getManaCostString()) + " " + String.valueOf(commander.getText());
        Matcher symbol = Pattern.compile("\\{([^{}]+)}").matcher(allText);
        while (symbol.find()) {
            for (String part : symbol.group(1).split("/")) {
                if (part.length() == 1 && "WUBRG".contains(part)) {
                    colours.add(part);
                }
            }
        }
        return colours;
    }

    private static List<Option> options(GameCardInstance card, Set<String> identity, boolean creatureSpell) {
        List<Option> options = new ArrayList<>();
        if (isLand(card) && card.getTypeLine() != null) {
            String landTypes = card.getTypeLine().split("//")[0];
            for (int i = 0; i < BASIC_TYPES.length; i++) {
                if (Pattern.compile("(?i)\\b" + BASIC_TYPES[i] + "\\b").matcher(landTypes).find()) {
                    options.add(single(COLOURS.charAt(i), 0));
                }
            }
        }
        String text = card.getText();
        if (text == null) {
            return options;
        }
        Matcher ability = TAP_ABILITY.matcher(text);
        while (ability.find()) {
            String effect = ability.group(1).trim();
            String nextSentence = ability.group(2) == null ? "" : ability.group(2).trim();
            if (nextSentence.toLowerCase(Locale.ROOT).startsWith("spend this mana only")
                    && !(creatureSpell && nextSentence.toLowerCase(Locale.ROOT).contains("creature spell"))) {
                continue;
            }
            if (effect.toLowerCase(Locale.ROOT).contains("for each")
                    || effect.toLowerCase(Locale.ROOT).contains("equal to")) {
                continue;
            }
            int lifeCost = nextSentence.matches("(?i).*deals 1 damage to you.*") ? 1 : 0;
            if (effect.equalsIgnoreCase("one mana of any color")) {
                for (char colour : "WUBRG".toCharArray()) {
                    options.add(single(colour, lifeCost));
                }
            } else if (effect.equalsIgnoreCase("one mana of any color in your commander's color identity")
                    || effect.equalsIgnoreCase("one mana of any color in your commander’s color identity")) {
                for (String colour : identity) {
                    if (colour.length() == 1 && "WUBRG".contains(colour)) {
                        options.add(single(colour.charAt(0), lifeCost));
                    }
                }
            } else {
                for (String choice : effect.split("(?i)\\s*,\\s*(?:or\\s+)?|\\s+or\\s+")) {
                    Matcher symbols = SYMBOL.matcher(choice.trim());
                    int[] mana = new int[6];
                    int end = 0;
                    while (symbols.find() && symbols.start() == end) {
                        mana[COLOURS.indexOf(symbols.group(1))]++;
                        end = symbols.end();
                    }
                    if (end > 0 && end == choice.trim().length()) {
                        options.add(new Option(mana, lifeCost));
                    }
                }
            }
        }
        return options;
    }

    private static Option single(char colour, int life) {
        int[] mana = new int[6];
        mana[COLOURS.indexOf(colour)] = 1;
        return new Option(mana, life);
    }

    private static boolean pay(List<String> requirements, int index, long generic, int life, boolean payLife,
                               long[] pool, BitSet used, List<List<Option>> sources, Set<String> failed,
                               Option[] selected, Solution solution, long[] floatingMana) {
        if (life <= 0) {
            return false;
        }
        String key = index + ":" + generic + ":" + life + ":" + Arrays.toString(pool) + ":" + used;
        if (!failed.add(key)) {
            return false;
        }
        if (!couldPayFixedColours(requirements, index, payLife, pool, used, sources)) {
            return false;
        }
        if (index == requirements.size()) {
            return payGeneric(generic, life, pool, used, sources, selected, solution, floatingMana);
        }
        String requirement = requirements.get(index);
        if (requirement.endsWith("/P") && payLife
                && pay(requirements, index + 1, generic, life - 2, true, pool, used, sources, failed, selected,
                solution, floatingMana)) {
            return true;
        }
        for (int priority = 0; priority < 2; priority++) {
            for (String part : requirement.split("/")) {
                int colour = part.length() == 1 ? COLOURS.indexOf(part) : -1;
                if (colour < 0) {
                    continue;
                }
                if (pool[colour] > 0 && (priority == 1 || floatingAvailable(colour, pool, floatingMana, selected) > 0)) {
                    pool[colour]--;
                    boolean paid = pay(requirements, index + 1, generic, life, payLife, pool, used, sources, failed,
                            selected, solution, floatingMana);
                    pool[colour]++;
                    if (paid) {
                        return true;
                    }
                }
            }
        }
        if (requirement.startsWith("2/")
                && pay(requirements, index + 1, generic + 2, life, payLife, pool, used, sources, failed,
                selected, solution, floatingMana)) {
            return true;
        }
        for (String part : requirement.split("/")) {
            int colour = part.length() == 1 ? COLOURS.indexOf(part) : -1;
            if (colour < 0) {
                continue;
            }
            for (int fee = 0; fee <= 1; fee++) {
                for (int i = 0; i < sources.size(); i++) {
                    if (used.get(i)) {
                        continue;
                    }
                    for (Option option : sources.get(i)) {
                        if (option.life() != fee || option.mana()[colour] == 0 || life <= option.life()) {
                            continue;
                        }
                        used.set(i);
                        selected[i] = option;
                        add(pool, option.mana(), 1);
                        pool[colour]--;
                        boolean paid = pay(requirements, index + 1, generic, life - option.life(), payLife,
                                pool, used, sources, failed, selected, solution, floatingMana);
                        pool[colour]++;
                        add(pool, option.mana(), -1);
                        used.clear(i);
                        selected[i] = null;
                        if (paid) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static long floatingAvailable(int colour, long[] pool, long[] floatingMana, Option[] selected) {
        long produced = floatingMana[colour];
        for (Option option : selected) {
            if (option != null) {
                produced += option.mana()[colour];
            }
        }
        return Math.max(0, floatingMana[colour] - (produced - pool[colour]));
    }

    private static boolean couldPayFixedColours(List<String> requirements, int index, boolean payLife,
                                                 long[] pool, BitSet used, List<List<Option>> sources) {
        int[] needed = new int[6];
        for (int i = index; i < requirements.size(); i++) {
            String requirement = requirements.get(i);
            if (requirement.endsWith("/P") && !payLife) {
                requirement = requirement.substring(0, 1);
            }
            if (requirement.length() == 1 && COLOURS.indexOf(requirement) >= 0) {
                needed[COLOURS.indexOf(requirement)]++;
            }
        }
        for (int colour = 0; colour < needed.length; colour++) {
            long available = pool[colour];
            for (int i = 0; i < sources.size(); i++) {
                if (!used.get(i)) {
                    int best = 0;
                    for (Option option : sources.get(i)) {
                        best = Math.max(best, option.mana()[colour]);
                    }
                    available += best;
                }
            }
            if (available < needed[colour]) {
                return false;
            }
        }
        return true;
    }

    private static boolean payGeneric(long generic, int life, long[] pool, BitSet used, List<List<Option>> sources,
                                      Option[] selected, Solution solution, long[] floatingMana) {
        long available = Arrays.stream(pool).sum();
        long[] remaining = pool.clone();
        long[] fixedProduction = new long[6];
        for (Option option : selected) {
            if (option != null) {
                add(fixedProduction, option.mana(), 1);
            }
        }
        Option[] chosen = selected.clone();
        List<Integer> freeSources = new ArrayList<>();
        List<Integer> costly = new ArrayList<>();
        for (int i = 0; i < sources.size(); i++) {
            if (!used.get(i)) {
                freeSources.add(i);
                costly.add(i);
            }
        }
        freeSources.sort(Comparator.comparingInt((Integer index) -> amount(best(sources.get(index), 0))).reversed());
        for (Integer index : freeSources) {
            if (available >= generic) {
                break;
            }
            Option option = best(sources.get(index), 0);
            if (option != null) {
                chosen[index] = option;
                available += amount(option);
                add(remaining, option.mana(), 1);
            }
        }
        costly.sort(Comparator.comparingInt((Integer index) ->
                amount(best(sources.get(index), 1)) - amount(chosen[index])).reversed());
        for (Integer index : costly) {
            if (available >= generic) {
                break;
            }
            Option option = best(sources.get(index), 1);
            int extra = amount(option) - amount(chosen[index]);
            if (option != null && extra > 0 && life > option.life()) {
                if (chosen[index] != null) {
                    add(remaining, chosen[index].mana(), -1);
                }
                chosen[index] = option;
                add(remaining, option.mana(), 1);
                available += extra;
                life -= option.life();
            }
        }
        if (available < generic) {
            return false;
        }
        for (int colour = COLOURS.length() - 1; colour >= 0; colour--) {
            long fixedSpent = floatingMana[colour] + fixedProduction[colour] - pool[colour];
            long pooled = Math.max(0, floatingMana[colour] - fixedSpent);
            long consumed = Math.min(generic, pooled);
            remaining[colour] -= consumed;
            generic -= consumed;
        }
        for (int colour = COLOURS.length() - 1; colour >= 0; colour--) {
            long consumed = Math.min(generic, remaining[colour]);
            remaining[colour] -= consumed;
            generic -= consumed;
        }
        solution.selected = chosen;
        solution.life = life;
        solution.remaining = remaining;
        return true;
    }

    private static Option best(List<Option> options, int life) {
        return options.stream().filter((Option option) -> option.life() == life)
                .max(Comparator.comparingInt(ManaPayment::amount)).orElse(null);
    }

    private static int amount(Option option) {
        return option == null ? 0 : Arrays.stream(option.mana()).sum();
    }

    private static void add(long[] pool, int[] mana, int factor) {
        for (int i = 0; i < pool.length; i++) {
            pool[i] += factor * mana[i];
        }
    }

    private record Option(int[] mana, int life) {
    }
}
