package com.mtg.commander.service;

import com.mtg.commander.dto.BattlefieldFeatureDtos.CreateTokenRequest;
import com.mtg.commander.dto.BattlefieldFeatureDtos.StackActionRequest;
import com.mtg.commander.dto.BattlefieldFeatureDtos.StackActionResult;
import com.mtg.commander.model.GameCardCounter;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import com.mtg.commander.repository.GameCardInstanceRepository;
import com.mtg.commander.repository.GameSessionRepository;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class BattlefieldFeatureService {
    private final GameSessionRepository gameSessions;
    private final GameCardInstanceRepository cardInstances;
    private final EntityManager entityManager;
    private final PublicGameEventService publicEvents;

    public BattlefieldFeatureService(GameSessionRepository gameSessions,
            GameCardInstanceRepository cardInstances, EntityManager entityManager, PublicGameEventService publicEvents) {
        this.gameSessions = gameSessions;
        this.cardInstances = cardInstances;
        this.entityManager = entityManager;
        this.publicEvents = publicEvents;
    }

    @Transactional
    public void createTokens(String slot, CreateTokenRequest request) {
        GameSession session = requireSession(slot);
        PlayerGameState owner = requirePlayer(session, request.playerSeatId());
        if (request.quantity() < 1 || request.quantity() > 99) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token quantity must be from 1 to 99.");
        }

        GameCardInstance template;
        if (request.copySourceInstanceId() != null) {
            template = cardInstances.findById(request.copySourceInstanceId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "The copy source card does not exist."));
            boolean onBattlefield = session.getPlayers().stream()
                    .anyMatch(player -> player.getBattlefield().contains(template));
            if (!onBattlefield) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Copy sources must be on a battlefield.");
            }
        } else {
            template = null;
            if (request.name() == null || request.name().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token name is required.");
            }
        }

        for (int i = 0; i < request.quantity(); i++) {
            GameCardInstance token = new GameCardInstance();
            token.setOwner(owner);
            token.setToken(true);
            token.setLegendary(request.legendary());
            token.setTemporaryToken(request.temporary());
            token.setTapped(false);
            token.setSummoningSick(true);

            if (template != null) {
                token.setCatalogCard(template.getCatalogCard());
                token.setName(template.getName());
                token.setText(template.getText());
                token.setManaCostString(template.getManaCostString());
                token.setTypeLine(template.getTypeLine());
                token.setPower(template.getPower());
                token.setToughness(template.getToughness());
                token.setColours(template.getColours());
            } else {
                token.setName(request.name().trim());
                token.setText(buildCustomText(request.keywords()));
                token.setManaCostString("");
                token.setTypeLine(buildTypeLine(request.types()));
                token.setPower(validateStat(request.power(), "Power"));
                token.setToughness(validateStat(request.toughness(), "Toughness"));
                token.setColours(request.colours());
            }
            entityManager.persist(token);
            owner.getBattlefield().add(token);
        }
        session.setVersion(session.getVersion());
        gameSessions.saveAndFlush(session);
        publicEvents.recordAutomatic(session, "Player " + request.playerSeatId() + " created "
                + request.quantity() + " battlefield token(s).");
    }

    @Transactional
    public void addCountersToCard(String slot, Long cardInstanceId, String counterName, int amount) {
        GameSession session = requireSession(slot);
        if (amount < 1 || amount > 99 || counterName == null || counterName.isBlank()
                || counterName.trim().length() > 40) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A counter type of at most 40 characters and an amount from 1 to 99 are required.");
        }
        GameCardInstance card = session.getPlayers().stream()
                .flatMap(player -> java.util.stream.Stream.concat(player.getBattlefield().stream(),
                        player.getLands().stream()))
                .filter(candidate -> Objects.equals(candidate.getId(), cardInstanceId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "The target permanent is not on a battlefield."));
        String name = counterName.trim();
        GameCardCounter existing = card.getCounters().stream()
                .filter(counter -> name.equalsIgnoreCase(counter.getName()))
                .findFirst().orElse(null);
        if (existing == null) {
            card.getCounters().add(new GameCardCounter(card, "OTHER", name, amount));
        } else {
            existing.setAmount(existing.getAmount() + amount);
        }
        gameSessions.saveAndFlush(session);
        publicEvents.recordAutomatic(session, "Added " + amount + " " + name + " counter(s) to "
                + card.getName() + ".");
    }

    @Transactional
    public StackActionResult actOnStack(String slot, StackActionRequest request) {
        GameSession session = requireSession(slot);
        GameCardInstance source = cardInstances.findById(request.sourceInstanceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "The source token does not exist."));
        if (!source.isToken()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The source must be a token.");
        }
        List<GameCardInstance> stack = findMatchingStack(session, source);
        if (request.quantity() < 1 || request.quantity() > stack.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Quantity must be between 1 and the token stack count.");
        }

        List<GameCardInstance> changed = new ArrayList<>(stack.subList(0, request.quantity()));
        String action = request.action() == null ? "" : request.action().trim().toUpperCase();
        switch (action) {
            case "TAP" -> changed.forEach(card -> card.setTapped(true));
            case "UNTAP" -> changed.forEach(card -> card.setTapped(false));
            case "ADD_COUNTER" -> addCounters(changed, request);
            case "REMOVE_COUNTER" -> removeCounters(changed, request);
            case "DESTROY", "EXILE", "REMOVE" -> removeTokens(changed, action);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported stack action.");
        }
        if (List.of("DESTROY", "EXILE", "REMOVE").contains(action)) {
            stack.removeAll(changed);
        }
        gameSessions.saveAndFlush(session);
        publicEvents.recordAutomatic(session, "Battlefield token action " + action + " affected "
                + changed.size() + " token(s).");
        return new StackActionResult(source.getId(), stack.size(), changed.size(), action);
    }

    private void removeTokens(List<GameCardInstance> tokens, String action) {
        for (GameCardInstance token : tokens) {
            token.setInExile(action.equals("EXILE"));
            token.setInGraveyard(false);
            token.getAttachedCards().clear();
            token.getOwner().getBattlefield().remove(token);
            token.getOwner().getLands().remove(token);
            cardInstances.delete(token);
        }
    }

    private void addCounters(List<GameCardInstance> cards, StackActionRequest request) {
        if (request.counterAmount() < 1 || request.counterName() == null || request.counterName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid counter and amount are required.");
        }
        for (GameCardInstance card : cards) {
            GameCardCounter existing = card.getCounters().stream()
                    .filter(counter -> Objects.equals(counter.getName(), request.counterName()))
                    .findFirst().orElse(null);
            if (existing == null) {
                card.getCounters().add(new GameCardCounter(card, request.counterType(), request.counterName(),
                        request.counterAmount()));
            } else {
                existing.setAmount(existing.getAmount() + request.counterAmount());
            }
        }
    }

    private void removeCounters(List<GameCardInstance> cards, StackActionRequest request) {
        for (GameCardInstance card : cards) {
            card.getCounters().removeIf(counter ->
                    Objects.equals(counter.getName(), request.counterName())
                            && (request.counterAmount() <= 0
                            || counter.getAmount() <= request.counterAmount()));
            card.getCounters().stream()
                    .filter(counter -> Objects.equals(counter.getName(), request.counterName()))
                    .filter(counter -> request.counterAmount() > 0
                            && counter.getAmount() > request.counterAmount())
                    .forEach(counter -> counter.setAmount(counter.getAmount() - request.counterAmount()));
        }
    }

    private List<GameCardInstance> findMatchingStack(GameSession session, GameCardInstance source) {
        for (PlayerGameState player : session.getPlayers()) {
            List<GameCardInstance> battlefield = player.getBattlefield();
            if (battlefield.contains(source)) {
                List<GameCardInstance> allBattlefields = session.getPlayers().stream()
                        .flatMap(seat -> seat.getBattlefield().stream()).toList();
                List<GameCardInstance> result = new ArrayList<>();
                result.add(source);
                battlefield.stream().filter(card -> card != source && card.isToken()
                        && AiGameInformationService.sameTokenStack(source, card, allBattlefields))
                        .forEach(result::add);
                return result;
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The source token is not on this battlefield.");
    }

    private GameSession requireSession(String slot) {
        return gameSessions.findBySlotKey(slot)
                .filter(game -> !game.isDefaultTemplate())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Save slot not found."));
    }

    private PlayerGameState requirePlayer(GameSession session, int seat) {
        return session.getPlayers().stream()
                .filter(player -> player.getPlayerId() == seat)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Player seat not found."));
    }

    private String buildCustomText(List<String> keywords) {
        return keywords == null || keywords.isEmpty()
                ? ""
                : String.join(", ", keywords);
    }

    private String buildTypeLine(List<String> types) {
        List<String> values = types == null || types.isEmpty()
                ? List.of("Creature")
                : types;
        List<String> nonCreatureCardTypes = List.of("artifact", "enchantment", "land", "planeswalker", "battle");
        boolean otherCardType = values.stream().anyMatch(type -> nonCreatureCardTypes.contains(type.toLowerCase()));
        return String.join(" ", values) + (values.stream().noneMatch("Creature"::equalsIgnoreCase) && !otherCardType
                ? " Creature" : "");
    }

    private String validateStat(String value, String label) {
        if (value == null || !value.matches("[0-9]{1,40}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " must be a non-negative integer of at most 40 digits.");
        }
        return value;
    }
}
