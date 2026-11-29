package com.mtg.commander.dto;

import java.util.List;

public record DeckAssignmentRequest(List<Assignment> assignments) {
    public record Assignment(int playerId, Long preparedDeckId) {
    }
}
