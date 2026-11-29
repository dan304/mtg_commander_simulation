package com.mtg.commander.dto;

import java.util.List;

/**
 * Where a prepared deck is still referenced: the player names that have it assigned in the default
 * template, and the titles of other game sessions whose players reference it.
 */
public record PreparedDeckUsageDto(List<String> assignedPlayers, List<String> sessionTitles) {
}
