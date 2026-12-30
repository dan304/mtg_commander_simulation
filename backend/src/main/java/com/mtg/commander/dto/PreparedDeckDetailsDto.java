package com.mtg.commander.dto;

import java.util.List;

public record PreparedDeckDetailsDto(Long id, String name, String description, List<DeckCardDto> cards) {
    public record DeckCardDto(Long id, String cardName, int amount, boolean commander, boolean basicLand, String imagePath,
            String backImagePath) {
    }
}
