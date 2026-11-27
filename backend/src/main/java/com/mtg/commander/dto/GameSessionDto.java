package com.mtg.commander.dto;

public record GameSessionDto(Long id, String slotKey, String sessionTitle, boolean defaultTemplate,
        boolean activeGame) {
}
