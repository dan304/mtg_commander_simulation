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

    public BattlefieldFeatureService(GameSessionRepository gameSessions,
            GameCardInstanceRepository cardInstances, EntityManager entityManager) {
        this.gameSessions = gameSessions;
        this.cardInstances = cardInstances;
        this.entityManager = entityManager;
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
                token.setManaCost(template.getManaCost());
                token.setTypeLine(template.getTypeLine());
                token.setPower(template.getPower());
                token.setToughness(template.getToughness());
                token.setColours(template.getColours());
            } else {
                token.setName(request.name().trim());
                token.setText(buildCustomText(request.keywords()));
                token.setManaCost("");
                token.setTypeLine(buildTypeLine(request.types()));
                token.setPower(validateOneDigit(request.power(), "Power"));
                token.setToughness(validateOneDigit(request.toughness(), "Toughness"));
                token.setColours(request.colours());
            }
            entityManager.persist(token);
            owner.getBattlefield().add(token);
        }
        session.setVersion(session.getVersion());
        gameSessions.saveAndFlush(session);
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
        List<GameCardInstance> result = new ArrayList<>();
        for (PlayerGameState player : session.getPlayers()) {
            for (GameCardInstance card : player.getBattlefield()) {
                if (card.isToken() && sameStack(source, card)) {
                    result.add(card);
                }
            }
        }
        return result;
    }

    private boolean sameStack(GameCardInstance left, GameCardInstance right) {
        return left.isTapped() == right.isTapped()
                && Objects.equals(left.getName(), right.getName())
                && Objects.equals(left.getPower(), right.getPower())
                && Objects.equals(left.getToughness(), right.getToughness())
                && Objects.equals(left.getTypeLine(), right.getTypeLine())
                && left.getColours().equals(right.getColours())
                && left.getAttachedCards().isEmpty()
                && right.getAttachedCards().isEmpty()
                && counterSignature(left).equals(counterSignature(right));
    }

    private String counterSignature(GameCardInstance card) {
        return card.getCounters().stream()
                .map(counter -> counter.getType() + ":" + counter.getName() + ":" + counter.getAmount())
                .sorted()
                .reduce("", (all, value) -> all + "|" + value);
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
        return String.join(" ", values) + (values.stream().noneMatch("Creature"::equalsIgnoreCase)
                ? " Creature" : "");
    }

    private String validateOneDigit(String value, String label) {
        if (value == null || !value.matches("[0-9]")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " must be one digit.");
        }
        return value;
    }
}
