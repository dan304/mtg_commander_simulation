package com.mtg.commander.dto;

import java.util.List;

/**
 * Update of a prepared deck. When {@code cards} is not null it lists the deck cards that remain,
 * with their amounts; deck cards that are missing from the list are removed.
 */
public record PreparedDeckUpdateDto(String name, String description, List<CardAmount> cards) {
    public record CardAmount(Long id, int amount) {
    }
}
