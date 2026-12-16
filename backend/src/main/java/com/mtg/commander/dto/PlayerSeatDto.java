package com.mtg.commander.dto;

public record PlayerSeatDto(int seat, boolean human, String ollamaModel, boolean pinEnabled) {
    public PlayerSeatDto(int seat, boolean human) {
        this(seat, human, null, false);
    }

    public PlayerSeatDto(int seat, boolean human, String ollamaModel) {
        this(seat, human, ollamaModel, false);
    }
}
