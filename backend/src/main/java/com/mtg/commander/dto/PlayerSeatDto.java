package com.mtg.commander.dto;

public record PlayerSeatDto(int seat, boolean human, String ollamaModel) {
    public PlayerSeatDto(int seat, boolean human) {
        this(seat, human, null);
    }
}
