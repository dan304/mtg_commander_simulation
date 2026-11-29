package com.mtg.commander.dto;

import java.util.List;

public final class BattlefieldFeatureDtos {
    private BattlefieldFeatureDtos() {
    }

    public record CreateTokenRequest(
            int playerSeatId,
            Long copySourceInstanceId,
            boolean legendary,
            String name,
            String power,
            String toughness,
            List<String> colours,
            List<String> keywords,
            List<String> types,
            boolean temporary,
            int quantity) {
    }

    public record StackActionRequest(
            Long sourceInstanceId,
            int quantity,
            String action,
            boolean tapped,
            String counterType,
            String counterName,
            int counterAmount,
            Long attachedCardInstanceId) {
    }

    public record StackActionResult(
            Long sourceInstanceId,
            int remainingCount,
            int changedCount,
            String action) {
    }
}
