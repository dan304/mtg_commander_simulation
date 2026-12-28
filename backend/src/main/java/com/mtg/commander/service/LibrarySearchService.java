package com.mtg.commander.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtg.commander.model.CardType;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.repository.CardTypeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class LibrarySearchService {
    private static final Set<String> CATEGORIES = Set.of("SUPERTYPE", "CARD_TYPE", "SUBTYPE");
    private final ObjectMapper mapper;
    private final CardTypeRepository types;

    public LibrarySearchService(ObjectMapper mapper, CardTypeRepository types) {
        this.mapper = mapper;
        this.types = types;
    }

    public record Spec(String mode, String textFilter, List<String> types, Boolean searchFirstHalf,
                       String destination, Boolean reveal, Boolean shuffle, Boolean tapped) {}
    public record TypeOption(Long id, String name, String category) {}
    public record Eligibility(List<TypeOption> types, List<Long> cardIds) {}
    public record Snapshot(List<Long> library, List<Long> primary, List<Long> fallback, int fallbackLimit) {}
    public record Candidates(List<GameCardInstance> primary, List<GameCardInstance> fallback, int fallbackLimit) {}

    public Spec validate(Spec spec) {
        if (spec == null || spec.mode() == null || spec.destination() == null
                || !Set.of("ALL", "FILTERED", "SECTION").contains(spec.mode())
                || !Set.of("HAND", "BATTLEFIELD", "LIBRARY_TOP", "LIBRARY_BOTTOM").contains(spec.destination())
                || spec.searchFirstHalf() == null || spec.reveal() == null || spec.shuffle() == null
                || spec.tapped() == null || (spec.tapped() && !"BATTLEFIELD".equals(spec.destination()))) {
            throw invalid("Valid search mode, section, destination, reveal, shuffle and tapped settings are required.");
        }
        String text = spec.textFilter() == null ? "" : spec.textFilter().trim();
        List<String> names = spec.types() == null ? List.of() : spec.types();
        if (text.length() > 255 || names.size() > 30 || names.stream().anyMatch(value ->
                value == null || value.isBlank() || value.length() > 100)
                || ("FILTERED".equals(spec.mode()) && text.isEmpty() && names.isEmpty())
        || (!"FILTERED".equals(spec.mode()) && (!text.isEmpty() || !names.isEmpty()))) {
            throw invalid("Choose ALL, FILTERED with filters, or SECTION without filters.");
        }
        return new Spec(spec.mode(), text, names.stream().map(String::trim).toList(), spec.searchFirstHalf(),
                spec.destination(), spec.reveal(), spec.shuffle(), spec.tapped());
    }

    public List<TypeOption> typeOptions() {
        return types.findAll().stream().filter(type -> CATEGORIES.contains(type.getCategory()))
                .map(type -> new TypeOption(type.getId(), type.getName(), type.getCategory()))
                .sorted(java.util.Comparator.comparing(TypeOption::category).thenComparing(TypeOption::name))
                .toList();
    }

    public Eligibility eligibility(List<Long> typeIds, List<Long> cardIds, List<GameCardInstance> library) {
        List<Long> selectedTypes = typeIds == null ? List.of() : typeIds;
        List<Long> selectedCards = cardIds == null ? List.of() : cardIds;
        if (selectedTypes.size() > 100 || selectedCards.size() > 1000
                || selectedTypes.stream().anyMatch(id -> id == null || id < 1)
                || selectedCards.stream().anyMatch(id -> id == null || id < 1)
                || new HashSet<>(selectedTypes).size() != selectedTypes.size()
                || new HashSet<>(selectedCards).size() != selectedCards.size()) {
            throw invalid("Eligibility must contain distinct, valid card and type IDs.");
        }
        List<CardType> found = types.findAllById(selectedTypes);
        if (found.size() != selectedTypes.size() || found.stream().anyMatch(type -> !CATEGORIES.contains(type.getCategory()))
                || !library.stream().map(GameCardInstance::getId).toList().containsAll(selectedCards)) {
            throw invalid("Eligibility contains an unknown type or a card outside the target library.");
        }
        return new Eligibility(found.stream().map(type -> new TypeOption(type.getId(), type.getName(), type.getCategory()))
                .toList(), List.copyOf(selectedCards));
    }

    public Candidates candidates(List<GameCardInstance> library, Spec spec, Eligibility eligibility, int maxAmount) {
        List<GameCardInstance> eligible = library.stream().filter(card -> matchesEligibility(card, eligibility)).toList();
        if ("ALL".equals(spec.mode())) {
            return new Candidates(eligible, List.of(), 0);
        }
        int split = Math.min(library.size(), Math.max(40, (library.size() + 1) / 2));
        List<GameCardInstance> section = spec.searchFirstHalf()
                ? library.subList(0, split) : library.subList(split, library.size());
        if ("SECTION".equals(spec.mode())) {
            return new Candidates(section.stream().filter(card -> matchesEligibility(card, eligibility)).toList(),
                    List.of(), 0);
        }
        List<GameCardInstance> primary = eligible.stream().filter(card -> matchesPreference(card, spec)).toList();
        int remaining = Math.max(0, maxAmount - primary.size());
        Set<Long> primaryIds = new HashSet<>(ids(primary));
        List<GameCardInstance> fallback = remaining == 0 ? List.of() : section.stream()
                .filter(card -> matchesEligibility(card, eligibility) && !primaryIds.contains(card.getId())).toList();
        return new Candidates(primary, fallback, remaining);
    }

    public boolean matchesEligibility(GameCardInstance card, Eligibility eligibility) {
        if (!eligibility.cardIds().isEmpty() && !eligibility.cardIds().contains(card.getId())) {
            return false;
        }
        if (eligibility.types().isEmpty()) {
            return true;
        }
        if (card.getTypeLine() == null) {
            return false;
        }
        for (String face : card.getTypeLine().split("\\s+//\\s+")) {
            String[] halves = face.split("\\s+[—–-]\\s+", 2);
            boolean matches = CATEGORIES.stream().allMatch(category -> {
                List<TypeOption> group = eligibility.types().stream()
                        .filter(type -> category.equals(type.category())).toList();
                String part = "SUBTYPE".equals(category) ? (halves.length > 1 ? halves[1] : "") : halves[0];
                return group.isEmpty() || group.stream().anyMatch(type -> tokenMatch(part, type.name()));
            });
            if (matches) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesPreference(GameCardInstance card, Spec spec) {
        boolean text = !spec.textFilter().isBlank() && card.getText() != null
                && card.getText().toLowerCase(Locale.ROOT).contains(spec.textFilter().toLowerCase(Locale.ROOT));
        return text || spec.types().stream().anyMatch(type -> tokenMatch(card.getTypeLine(), type));
    }

    private static boolean tokenMatch(String line, String token) {
        return line != null && Pattern.compile("(?iu)(?<![\\p{L}\\p{N}])" + Pattern.quote(token)
                + "(?![\\p{L}\\p{N}])").matcher(line).find();
    }

    public Snapshot snapshot(List<GameCardInstance> library, Candidates candidates) {
        return new Snapshot(ids(library), ids(candidates.primary()), ids(candidates.fallback()), candidates.fallbackLimit());
    }

    private static List<Long> ids(List<GameCardInstance> cards) {
        return cards.stream().map(GameCardInstance::getId).toList();
    }

    public String write(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not save search data.", exception);
        }
    }

    public <T> T read(String value, Class<T> target) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The search data is missing.");
        }
        try {
            return Objects.requireNonNull(mapper.readValue(value, target));
        } catch (JsonProcessingException | NullPointerException exception) {
            throw new IllegalStateException("The saved search data is invalid.", exception);
        }
    }

    private static ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
