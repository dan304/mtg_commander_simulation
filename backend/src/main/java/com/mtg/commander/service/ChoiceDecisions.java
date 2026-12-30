package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.dto.OrchestratorDtos.ChoiceOption;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Validation, storage, prompt text and response verification for admin-posed CHOICE decisions. */
public final class ChoiceDecisions {
    public static final String TREASURE_TEXT = "{T}, Sacrifice this artifact: Add one mana of any color.";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Set<String> KINDS = Set.of("DRAW", "SCRY", "SURVEIL", "TOKENS", "TREASURE",
            "COUNTERS", "SEARCH");
    private static final int MIN_OPTIONS = 2;
    private static final int MAX_OPTIONS = 10;

    private ChoiceDecisions() {
    }

    public static List<ChoiceOption> validate(List<ChoiceOption> options) {
        if (options == null || options.size() < MIN_OPTIONS || options.size() > MAX_OPTIONS) {
            throw bad("A choice needs from " + MIN_OPTIONS + " to " + MAX_OPTIONS + " options.");
        }
        List<ChoiceOption> result = new ArrayList<>();
        for (ChoiceOption option : options) {
            result.add(validateOption(option));
        }
        return result;
    }

    private static ChoiceOption validateOption(ChoiceOption option) {
        if (option == null || option.kind() == null
                || !KINDS.contains(option.kind().trim().toUpperCase(Locale.ROOT))) {
            throw bad("Each option needs one of the kinds " + KINDS + ".");
        }
        String kind = option.kind().trim().toUpperCase(Locale.ROOT);
        if (option.amount() < 1 || option.amount() > AccessRecordService.MAX_AMOUNT) {
            throw bad("Option amounts must be from 1 to " + AccessRecordService.MAX_AMOUNT + ".");
        }
        List<String> types = clean(option.types(), 50);
        List<String> keywords = clean(option.keywords(), 100);
        List<String> colours = clean(option.colours(), 20);
        switch (kind) {
            case "TREASURE":
                return new ChoiceOption(kind, option.amount(), "Treasure", "0", "0",
                        List.of("Artifact", "Treasure"), List.of(TREASURE_TEXT), List.of(), null);
            case "TOKENS":
                if (option.name() == null || option.name().isBlank() || option.name().length() > 255
                        || option.power() == null || !option.power().matches("[0-9]{1,40}")
                        || option.toughness() == null || !option.toughness().matches("[0-9]{1,40}")
                        || types.isEmpty()) {
                    throw bad("Token options need a name, numeric power and toughness, and at least one type.");
                }
                return new ChoiceOption(kind, option.amount(), option.name().trim(), option.power(),
                        option.toughness(), types, keywords, colours, null);
            case "COUNTERS":
                if (option.counterType() == null || option.counterType().isBlank()
                        || option.counterType().trim().length() > 40) {
                    throw bad("Counter options need a counter type of at most 40 characters.");
                }
                return new ChoiceOption(kind, option.amount(), null, null, null, List.of(), List.of(), List.of(),
                        option.counterType().trim());
            case "SEARCH":
                return new ChoiceOption(kind, option.amount(), null, null, null, types, List.of(), List.of(), null);
            default:
                return new ChoiceOption(kind, option.amount(), null, null, null, List.of(), List.of(), List.of(),
                        null);
        }
    }

    private static List<String> clean(List<String> values, int maximum) {
        if (values == null) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (value == null || value.isBlank() || value.trim().length() > maximum) {
                throw bad("List entries must be nonempty and at most " + maximum + " characters.");
            }
            result.add(value.trim());
        }
        return result;
    }

    public static String toJson(List<ChoiceOption> options) {
        try {
            return MAPPER.writeValueAsString(options);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not store the choice options.", exception);
        }
    }

    public static List<ChoiceOption> fromJson(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return MAPPER.readerForListOf(ChoiceOption.class).readValue(json);
        } catch (IOException exception) {
            throw new IllegalStateException("The stored choice options are invalid.", exception);
        }
    }

    public static String describe(List<ChoiceOption> options) {
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < options.size(); index++) {
            ChoiceOption option = options.get(index);
            text.append(index + 1).append(". ").append(describe(option)).append('\n');
        }
        return text.toString();
    }

    public static String describe(ChoiceOption option) {
        return switch (option.kind()) {
            case "DRAW" -> "Draw " + option.amount() + " card(s). Use DRAW_REQUEST with amount " + option.amount() + ".";
            case "SCRY" -> "Scry " + option.amount() + ". Use SCRY_REQUEST with amount " + option.amount() + ".";
            case "SURVEIL" -> "Surveil " + option.amount() + ". Use SURVEIL_REQUEST with amount "
                    + option.amount() + ".";
            case "TREASURE" -> "Create " + option.amount() + " Treasure token(s). Use CREATE_TOKENS with name "
                    + "Treasure, power \"0\", toughness \"0\", colours [], types [\"Artifact\",\"Treasure\"], "
                    + "keywords [\"" + TREASURE_TEXT + "\"], quantity " + option.amount() + ".";
            case "TOKENS" -> "Create " + option.amount() + " " + option.name() + " token(s), "
                    + option.power() + "/" + option.toughness() + ", types " + option.types()
                    + ", keywords " + option.keywords() + ", colours " + option.colours()
                    + ". Use CREATE_TOKENS with exactly these values and quantity " + option.amount() + ".";
            case "COUNTERS" -> "Add " + option.amount() + " " + option.counterType()
                    + " counter(s) to a permanent. Use ADD_COUNTERS with amount " + option.amount()
                    + " and counterType \"" + option.counterType() + "\".";
            case "SEARCH" -> "Search your library for " + option.amount() + " card(s)"
                    + (option.types().isEmpty() ? "" : " of type " + option.types())
                    + ". Use SEARCH_REQUEST with amount " + option.amount()
                    + (option.types().isEmpty() ? "" : " and search types " + option.types()) + ".";
            default -> option.kind();
        };
    }

    /**
     * Checks that a response selects one option and asks for the matching action with exactly that
     * option's values. Returns the chosen option.
     */
    public static ChoiceOption verify(int seat, JsonNode actions, List<ChoiceOption> options) {
        if (!actions.isArray() || actions.size() != 2) {
            throw bad("A choice response needs exactly two actions: CHOOSE_OPTION and the matching request.");
        }
        JsonNode choose = null;
        JsonNode request = null;
        for (JsonNode action : actions) {
            if ("CHOOSE_OPTION".equals(action.path("type").asText())) {
                choose = choose == null ? action : null;
            } else {
                request = request == null ? action : null;
            }
        }
        if (choose == null || request == null) {
            throw bad("A choice response needs exactly one CHOOSE_OPTION action and one request action.");
        }
        JsonNode number = choose.path("data").path("optionNumber");
        if (!number.isIntegralNumber() || number.intValue() < 1 || number.intValue() > options.size()) {
            throw bad("optionNumber must be between 1 and " + options.size() + ".");
        }
        ChoiceOption option = options.get(number.intValue() - 1);
        JsonNode data = request.path("data");
        String type = request.path("type").asText();
        if (!expectedAction(option.kind()).equals(type)) {
            throw bad("Option " + number.intValue() + " requires the action " + expectedAction(option.kind()) + ".");
        }
        switch (option.kind()) {
            case "TOKENS", "TREASURE" -> verifyToken(seat, option, data.path("token"));
            case "COUNTERS" -> {
                if (data.path("amount").asInt(-1) != option.amount()
                        || !option.counterType().equalsIgnoreCase(data.path("counterType").asText())
                        || (data.has("cardIds") && (!data.path("cardIds").isArray()
                        || data.path("cardIds").size() != 1))) {
                    throw bad("The counter request does not match the chosen option.");
                }
            }
            default -> {
                if (data.path("amount").asInt(-1) != option.amount() || data.path("targetSeat").asInt(-1) != seat) {
                    throw bad("The request must use the chosen amount and your own library.");
                }
                if ("SEARCH".equals(option.kind()) && !option.types().isEmpty()
                        && !sameSet(option.types(), searchTypes(data.path("search").path("types")))) {
                    throw bad("The search types must match the chosen option.");
                }
            }
        }
        return option;
    }

    public static String expectedAction(String kind) {
        return switch (kind) {
            case "DRAW" -> "DRAW_REQUEST";
            case "SCRY" -> "SCRY_REQUEST";
            case "SURVEIL" -> "SURVEIL_REQUEST";
            case "COUNTERS" -> "ADD_COUNTERS";
            case "SEARCH" -> "SEARCH_REQUEST";
            default -> "CREATE_TOKENS";
        };
    }

    private static void verifyToken(int seat, ChoiceOption option, JsonNode token) {
        boolean matches = token.path("playerSeatId").asInt(-1) == seat
                && token.path("quantity").asInt(-1) == option.amount()
                && option.name().equalsIgnoreCase(token.path("name").asText())
                && option.power().equals(token.path("power").asText())
                && option.toughness().equals(token.path("toughness").asText())
                && sameSet(option.types(), strings(token.path("types")))
                && sameSet(option.keywords(), strings(token.path("keywords")))
                && (option.colours().isEmpty() || sameSet(option.colours(), strings(token.path("colours"))));
        if (!matches) {
            throw bad("The token request does not match the chosen option.");
        }
    }

    private static List<String> searchTypes(JsonNode node) {
        if (node.isTextual()) {
            List<String> result = new ArrayList<>();
            for (String value : node.textValue().split(",")) {
                if (!value.isBlank()) {
                    result.add(value.trim());
                }
            }
            return result;
        }
        return strings(node);
    }

    private static List<String> strings(JsonNode node) {
        List<String> result = new ArrayList<>();
        if (node.isArray()) {
            node.forEach(value -> result.add(value.asText()));
        }
        return result;
    }

    private static boolean sameSet(List<String> expected, List<String> actual) {
        return lower(expected).equals(lower(actual));
    }

    private static Set<String> lower(List<String> values) {
        Set<String> result = new HashSet<>();
        values.forEach(value -> result.add(value.trim().toLowerCase(Locale.ROOT)));
        return result;
    }

    private static ResponseStatusException bad(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }
}
