package com.mtg.commander.service;

import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

@Service
public class AiGameInformationService {
    private final ActiveGameService activeGameService;

    public AiGameInformationService(ActiveGameService activeGameService) {
        this.activeGameService = activeGameService;
    }

    @Transactional(readOnly = true)
    public AiGameDtos.GameState getGameState() {
        GameSession game = activeGameService.getActiveGame();
        Integer currentPlayerId = game.getCurrentPlayer() == null
                ? null
                : game.getCurrentPlayer().getPlayerId();
        return new AiGameDtos.GameState(game.getSlotKey(), game.getTurnNumber(), game.getCurrentPhase(),
                currentPlayerId, game.getVersion());
    }

    @Transactional(readOnly = true)
    public AiGameDtos.PlannedPlay getPlannedPlay() {
        String json = activeGameService.getActiveGame().getPlannedPlayJson();
        if (json == null || json.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "There is no planned play.");
        }
        try {
            return new ObjectMapper().readValue(json, AiGameDtos.PlannedPlay.class);
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The planned play is not readable.");
        }
    }

    @Transactional
    public AiGameDtos.PlannedPlay updatePlannedPlay(AiGameDtos.PlannedPlay plannedPlay) {
        if (plannedPlay == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Planned play is required.");
        }
        activeGameService.setPlannedPlay(plannedPlay);
        return getPlannedPlay();
    }

    @Transactional(readOnly = true)
    public List<AiGameDtos.PlayerSummary> getPlayers() {
        return activeGameService.getActiveGame().getPlayers().stream()
                .map(this::playerSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AiGameDtos.PlayerZone> getBattlefield() {
        return zones(PlayerGameState::getBattlefield);
    }

    @Transactional(readOnly = true)
    public List<AiGameDtos.PlayerZone> getGraveyards() {
        return zones(PlayerGameState::getGraveyard);
    }

    @Transactional(readOnly = true)
    public List<AiGameDtos.PlayerZone> getCommandZones() {
        return zones(PlayerGameState::getCommandZone);
    }

    @Transactional(readOnly = true)
    public List<AiGameDtos.PlayerZone> getLands() {
        return zones(PlayerGameState::getLands);
    }

    @Transactional(readOnly = true)
    public List<AiGameDtos.PlayerZone> getPublicExile() {
        return zones(PlayerGameState::getExiled);
    }

    @Transactional(readOnly = true)
    public AiGameDtos.PrivateCards getHand(int playerId) {
        PlayerGameState player = requirePlayer(playerId);
        return new AiGameDtos.PrivateCards(playerId, player.getHand().stream()
                .map(this::privateCard)
                .toList());
    }

    @Transactional(readOnly = true)
    public AiGameDtos.PrivateCards getForetoldCards(int playerId) {
        PlayerGameState player = requirePlayer(playerId);
        return new AiGameDtos.PrivateCards(playerId, player.getExiled().stream()
                .filter(card -> card.isForetold() && card.isFaceDown())
                .map(this::privateCard)
                .toList());
    }

    @Transactional(readOnly = true)
    public List<AiGameDtos.Card> getAvailableAttackers(int playerId) {
        return requirePlayer(playerId).getBattlefield().stream()
                .filter(card -> !card.isFaceDown() && !card.isTapped() && !card.isSummoningSick())
                .filter(card -> card.getTypeLine() != null
                        && card.getTypeLine().toLowerCase(Locale.ROOT).contains("creature"))
                .filter(card -> card.getCounters().stream()
                        .noneMatch(counter -> "stun".equalsIgnoreCase(counter.getType()) && counter.getAmount() > 0))
                .map(this::publicCard)
                .toList();
    }

    /** Aggregates public (face-up battlefield) information only; threat score is a simple heuristic. */
    @Transactional(readOnly = true)
    public AiGameDtos.Insights getInsights() {
        List<AiGameDtos.SeatInsight> seats = activeGameService.getActiveGame().getPlayers().stream()
                .map(this::seatInsight)
                .toList();
        AiGameDtos.SeatInsight biggest = seats.stream()
                .max(Comparator.comparingInt(AiGameDtos.SeatInsight::permanentCount)).orElse(null);
        AiGameDtos.SeatInsight threat = seats.stream()
                .max(Comparator.comparingInt(AiGameDtos.SeatInsight::threatScore)).orElse(null);
        AiGameDtos.SeatInsight strongest = seats.stream()
                .max(Comparator.comparingInt(AiGameDtos.SeatInsight::strongestCreaturePower)).orElse(null);
        boolean hasCreature = strongest != null && strongest.strongestCreatureName() != null;
        return new AiGameDtos.Insights("HEURISTIC_SUGGESTION_NOT_A_RULES_RULING", seats,
                biggest == null || biggest.permanentCount() == 0 ? null : biggest.playerId(),
                threat == null || threat.threatScore() == 0 ? null : threat.playerId(),
                seats.stream().mapToInt(AiGameDtos.SeatInsight::artifactCount).sum(),
                hasCreature ? strongest.playerId() : null,
                hasCreature ? strongest.strongestCreatureName() : null,
                hasCreature ? strongest.strongestCreaturePower() : 0);
    }

    private AiGameDtos.SeatInsight seatInsight(PlayerGameState player) {
        List<GameCardInstance> visible = player.getBattlefield().stream()
                .filter(card -> !card.isFaceDown()).toList();
        List<GameCardInstance> creatures = visible.stream().filter(this::isCreature).toList();
        int totalPower = creatures.stream().mapToInt(this::numericPower).sum();
        GameCardInstance strongest = creatures.stream()
                .max(Comparator.comparingInt(this::numericPower)).orElse(null);
        int artifacts = (int) visible.stream().filter(card -> typeLineContains(card, "artifact")).count();
        int permanents = player.getBattlefield().size() + player.getLands().size();
        return new AiGameDtos.SeatInsight(player.getPlayerId(), permanents, creatures.size(), totalPower,
                artifacts, strongest == null ? null : strongest.getName(),
                strongest == null ? 0 : numericPower(strongest), totalPower + creatures.size());
    }

    private boolean isCreature(GameCardInstance card) {
        return typeLineContains(card, "creature");
    }

    private static boolean typeLineContains(GameCardInstance card, String type) {
        return card.getTypeLine() != null && card.getTypeLine().toLowerCase(Locale.ROOT).contains(type);
    }

    private int numericPower(GameCardInstance card) {
        try {
            return Integer.parseInt(card.getPower().trim()) + card.getPowerIncreaseFromText();
        } catch (RuntimeException notANumber) {
            return 0;
        }
    }

    private List<AiGameDtos.PlayerZone> zones(Function<PlayerGameState, List<GameCardInstance>> select) {
        return activeGameService.getActiveGame().getPlayers().stream()
                .map(player -> new AiGameDtos.PlayerZone(player.getPlayerId(),
                        select.apply(player).stream().map(this::publicCard).toList()))
                .toList();
    }

    private AiGameDtos.PlayerSummary playerSummary(PlayerGameState player) {
        return new AiGameDtos.PlayerSummary(
                player.getPlayerId(),
                player.getDisplayName(),
                player.getLifePoints(),
                player.getPoisonCounters(),
                new HashMap<>(player.getCommanderDamageByPlayerId()),
                player.getHand().size(),
                player.getDeck().size(),
                player.getBattlefield().size(),
                player.getGraveyard().size(),
                player.getExiled().size(),
                player.getLands().size(),
                player.getCommandZone().size(),
                player.getCommander() == null ? null : publicCard(player.getCommander()));
    }

    private PlayerGameState requirePlayer(int playerId) {
        return activeGameService.getActiveGame().getPlayers().stream()
                .filter(player -> player.getPlayerId() == playerId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown player seat."));
    }

    private AiGameDtos.Card publicCard(GameCardInstance card) {
        if (card.isFaceDown()) {
            return new AiGameDtos.Card(placeholderName(card), true, null, null, null, List.of(),
                    null, null, card.isTapped(), card.isSummoningSick(), false, false, 0, 0, 0, 0,
                    card.getCounters().stream()
                            .map(counter -> new AiGameDtos.Counter(
                                    counter.getType(), counter.getAmount(), counter.getName()))
                            .toList(),
                    attachedNames(card));
        }

        return new AiGameDtos.Card(
                card.getName(),
                false,
                card.getText(),
                card.getManaCost(),
                card.getTypeLine(),
                List.copyOf(card.getColours()),
                card.getPower(),
                card.getToughness(),
                card.isTapped(),
                card.isSummoningSick(),
                card.isToken(),
                card.isCommander(),
                card.getCommanderManaTax(),
                card.getPlaneswalkerLoyalty(),
                card.getPowerIncreaseFromText(),
                card.getToughnessIncreaseFromText(),
                card.getCounters().stream()
                        .map(counter -> new AiGameDtos.Counter(
                                counter.getType(), counter.getAmount(), counter.getName()))
                        .toList(),
                attachedNames(card));
    }

    private List<String> attachedNames(GameCardInstance card) {
        return card.getAttachedCards().stream()
                .map(attached -> attached.isFaceDown() ? placeholderName(attached) : attached.getName())
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    private static String placeholderName(GameCardInstance card) {
        return card.isForetold() ? "Foretold" : "Face-down card";
    }

    private AiGameDtos.PrivateCard privateCard(GameCardInstance card) {
        return new AiGameDtos.PrivateCard(card.getId(), card.getName(), card.getText(), card.getManaCost(),
                card.getTypeLine(), card.isFaceDown(), card.isForetold());
    }
}
