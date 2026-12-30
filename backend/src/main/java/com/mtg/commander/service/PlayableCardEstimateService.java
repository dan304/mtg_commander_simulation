package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.GameStateDto.CardInstanceDto;
import com.mtg.commander.dto.GameStateDto.CardTypeDto;
import com.mtg.commander.dto.GameStateDto.PlayerStateDto;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.ManaPayment;
import com.mtg.commander.model.PlayerGameState;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class PlayableCardEstimateService {
    private PlayableCardEstimateService() {
    }

    public static List<Integer> getPlayableHandIndexes(GameStateDto state, int playerId,
                                                       boolean withLandDropPossibleCheck,
                                                       boolean wantsToPayLife) {
        return getPlayableHints(state, playerId, withLandDropPossibleCheck, wantsToPayLife).handIndexes();
    }

    public record PlayableHints(List<Integer> handIndexes, boolean commanderPlayable,
                                Long commanderInstanceId, String commanderSourceZone) {
    }

    public static PlayableHints getPlayableHints(GameStateDto state, int playerId,
                                                  boolean withLandDropPossibleCheck,
                                                  boolean wantsToPayLife) {
        if (state == null || state.players() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game state is required.");
        }
        PlayerStateDto playerState = state.players().stream()
                .filter(candidate -> candidate != null && candidate.playerId() == playerId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Player not found in game state"));
        PlayerGameState player = new PlayerGameState();
        player.setPlayerId(playerId);
        player.setLifePoints(playerState.lifePoints());
        player.setFloatingMana(playerState.floatingMana());
        player.setCommander(estimateCard(playerState.commander()));
        player.getHand().addAll(estimateCards(playerState.hand()));
        player.getLands().addAll(estimateCards(playerState.lands()));
        player.getBattlefield().addAll(estimateCards(playerState.battlefield()));
        Set<Long> handIds = playerState.hand() == null ? Set.of() : playerState.hand().stream()
                .filter(Objects::nonNull).map(CardInstanceDto::gameInstanceId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        List<CardInstanceDto> commandDtos = playerState.commandZone() == null
                ? List.of() : playerState.commandZone().stream().filter(Objects::nonNull)
                .filter(card -> card.gameInstanceId() == null || !handIds.contains(card.gameInstanceId())).toList();
        player.getCommandZone().addAll(estimateCards(commandDtos));

        Set<GameCardInstance> playable = Collections.newSetFromMap(new IdentityHashMap<>());
        getPlayableCardsOnHand(player, withLandDropPossibleCheck, wantsToPayLife).stream()
                .filter(card -> !card.isFaceDown() && card.getName() != null)
                .forEach(playable::add);
        List<Integer> playableIndexes = new ArrayList<>();
        for (int index = 0; index < player.getHand().size(); index++) {
            if (playable.contains(player.getHand().get(index))) {
                playableIndexes.add(index);
            }
        }
        for (int index = 0; index < player.getCommandZone().size(); index++) {
            GameCardInstance card = player.getCommandZone().get(index);
            if (card.isCommander()) {
                return new PlayableHints(List.copyOf(playableIndexes), playable.contains(card),
                        commandDtos.get(index).gameInstanceId(), "COMMAND_ZONE");
            }
        }
        return new PlayableHints(List.copyOf(playableIndexes), false, null, null);
    }

    static List<GameCardInstance> getPlayableCardsOnHand(PlayerGameState player,
                                                         boolean withLandDropPossibleCheck,
                                                         boolean wantsToPayLife) {
        Set<String> identity = ManaPayment.commanderColours(player.getCommander());
        List<GameCardInstance> controlledLands = new ArrayList<>(player.getLands());
        player.getBattlefield().stream().filter(ManaPayment::isLand).forEach(controlledLands::add);
        List<GameCardInstance> possibleLands = withLandDropPossibleCheck
                ? player.getHand().stream().filter(ManaPayment::isLand)
                        .filter(land -> entersUntapped(land, controlledLands)).toList()
                : List.of();
        List<GameCardInstance> candidates = new ArrayList<>(player.getHand());
        for (GameCardInstance card : player.getCommandZone()) {
            if (card.isCommander() && !ManaPayment.isLand(card) && candidates.stream().noneMatch(candidate -> candidate == card
                    || (card.getId() != null && card.getId().equals(candidate.getId())))) {
                candidates.add(card);
            }
        }
        return candidates.stream().filter(card -> {
            if (ManaPayment.isLand(card)) {
                return true;
            }
            boolean castFromCmdZone = !player.getHand().contains(card);
            if (ManaPayment.canPay(card.getManaCost(castFromCmdZone), player.getLands(), player.getBattlefield(),
                    player.getLifePoints(), wantsToPayLife, identity, ManaPayment.isCreature(card), player.getFloatingMana())) {
                return true;
            }
            for (GameCardInstance land : possibleLands) {
                List<GameCardInstance> lands = new ArrayList<>(player.getLands());
                lands.add(land);
                if (ManaPayment.canPay(card.getManaCost(castFromCmdZone), lands, player.getBattlefield(),
                        player.getLifePoints(), wantsToPayLife, identity, ManaPayment.isCreature(card), player.getFloatingMana())) {
                    return true;
                }
            }
            return false;
        }).toList();
    }

    private static List<GameCardInstance> estimateCards(List<CardInstanceDto> cardDtos) {
        if (cardDtos == null) {
            return List.of();
        }
        return cardDtos.stream().map(PlayableCardEstimateService::estimateCard)
                .filter(Objects::nonNull).toList();
    }

    private static GameCardInstance estimateCard(CardInstanceDto cardDto) {
        if (cardDto == null) {
            return null;
        }
        GameCardInstance card = new GameCardInstance();
        card.setName(cardDto.name());
        card.setText(cardDto.text());
        card.setManaCostString(cardDto.manaAsString() == null ? cardDto.manaCost() : cardDto.manaAsString());
        String typeLine = cardDto.typeLine();
        if (typeLine == null && cardDto.type() != null) {
            typeLine = cardDto.type().stream()
                    .map(CardTypeDto::name)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(" "));
        }
        card.setTypeLine(typeLine);
        card.setColours(cardDto.colour());
        card.setTapped(cardDto.tapped());
        card.setSummoningSick(cardDto.summoningSick());
        card.setFaceDown(cardDto.faceDown());
        card.setCommander(cardDto.isCommander());
        card.setCommanderManaTax(cardDto.commanderManaTax());
        return card;
    }

    private static boolean entersUntapped(GameCardInstance land, List<GameCardInstance> lands) {
        String text = land.getText();
        if (text == null) {
            return true;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        if (!lower.matches("(?s).*enters (?:the battlefield )?tapped.*")) {
            return true;
        }
        if (lower.contains("unless you control two or more basic lands")) {
            return lands.stream().filter(card -> card.getTypeLine() != null
                    && card.getTypeLine().matches("(?i).*\\bbasic\\b.*\\bland\\b.*")).count() >= 2;
        }
        Matcher condition = Pattern.compile(
                "unless you control (?:an? )?(forest|plains|island|swamp|mountain)"
                        + "(?: or (?:an? )?(forest|plains|island|swamp|mountain))?",
                Pattern.CASE_INSENSITIVE).matcher(text);
        if (!condition.find()) {
            return false;
        }
        return lands.stream().anyMatch(card -> card.getTypeLine() != null
                && (card.getTypeLine().matches("(?i).*\\b" + condition.group(1) + "\\b.*")
                || (condition.group(2) != null
                && card.getTypeLine().matches("(?i).*\\b" + condition.group(2) + "\\b.*"))));
    }
}
