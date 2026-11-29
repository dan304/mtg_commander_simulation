package com.mtg.commander.dto;

public record PlayerGameStateDto(
        Long id,
        Long playerId,
        String slotKey,
        long version,
        Long preparedDeckId,
        GameStateDto.PlayerStateDto player) {
}
