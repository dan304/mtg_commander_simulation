package com.mtg.commander.dto;

import java.util.List;
import java.util.Map;

public final class AiGameDtos {
    private AiGameDtos() {
    }

    public record GameState(
            String slotKey,
            int turnNumber,
            String currentPhase,
            Integer currentPlayerId,
            long version) {
    }

    public record PlayerSummary(
            int playerId,
            String name,
            int lifePoints,
            int poisonCounters,
            Map<Integer, Integer> commanderDamageByPlayerId,
            int handSize,
            int deckSize,
            int battlefieldSize,
            int graveyardSize,
            int exileSize,
            int landsSize,
            int commandZoneSize,
            Card commander) {
    }

    public record PlayerZone(int playerId, List<Card> cards) {
    }

    public record PublicPlayerState(
            PlayerSummary player,
            List<Card> battlefield,
            List<Card> lands,
            List<Card> graveyard,
            List<Card> exile,
            List<Card> commandZone) {
    }

    public record PlayerTokenStacks(int playerId, List<TokenStack> stacks) {
    }

    public record TokenStack(Card card, boolean temporary, boolean legendary, int quantity) {
    }

    public record Card(
            String name,
            boolean faceDown,
            String text,
            String manaCost,
            String typeLine,
            List<String> colours,
            String power,
            String toughness,
            boolean tapped,
            boolean summoningSick,
            boolean token,
            boolean commander,
            int commanderManaTax,
            int planeswalkerLoyalty,
            int powerIncreaseFromText,
            int toughnessIncreaseFromText,
            List<Counter> counters,
            List<String> attachedCardNames) {
    }

    public record Counter(String type, int amount, String name) {
    }

    public record SeatInsight(
            int playerId,
            int permanentCount,
            int creatureCount,
            int totalCreaturePower,
            int artifactCount,
            String strongestCreatureName,
            int strongestCreaturePower,
            int threatScore) {
    }

    public record Insights(
            String classification,
            List<SeatInsight> seats,
            Integer biggestBoardPlayerId,
            Integer greatestThreatPlayerId,
            int totalArtifacts,
            Integer highestPowerCreaturePlayerId,
            String highestPowerCreatureName,
            int highestPowerCreaturePower) {
    }

    public record PrivateCards(int playerId, List<PrivateCard> cards) {
    }

    public record PrivateCard(
            Long instanceId,
            String name,
            String text,
            String manaCost,
            String typeLine,
            boolean faceDown,
            boolean foretold) {
    }

    public record PlayableCard(
            String name,
            String text,
            List<String> type,
            String power,
            String toughness,
            String manaCost,
            Map<String, Integer> colouredMana) {
    }

    public record PlannedPlay(
            int turnNumber,
            String phase,
            int playerSeatId,
            long gameVersion,
            String status,
            List<PlannedCard> newToBattlefield,
            List<PlannedCard> newToLandsZone,
            String playExplanationText) {
    }

    public record PlannedCard(
            String name,
            String text,
            String manaCost,
            String typeLine,
            List<String> colours,
            PlannedTarget target) {
    }

    public record PlannedTarget(
            String name,
            Integer playerOwner,
            Long cardInstanceId,
            String manaCost) {
    }
}
