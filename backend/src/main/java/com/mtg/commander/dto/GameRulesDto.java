package com.mtg.commander.dto;

public record GameRulesDto(
        String gameMode,
        int playerCount,
        int startingLife,
        String manaRule,
        int peaceTimeTurns) {

    public static GameRulesDto commanderDefaults() {
        return new GameRulesDto("COMMANDER", 4, 40, "MTG", 0);
    }

    public static GameRulesDto normalized(GameRulesDto rules) {
        if (rules == null) {
            return commanderDefaults();
        }
        String mode = rules.gameMode() == null ? "COMMANDER" : rules.gameMode().toUpperCase();
        if (!mode.matches("COMMANDER|BRAWL|CUSTOM")) {
            throw new IllegalArgumentException("Game mode must be COMMANDER, BRAWL, or CUSTOM.");
        }
        int playerCount = switch (mode) {
            case "COMMANDER" -> 4;
            case "BRAWL" -> 2;
            default -> rules.playerCount();
        };
        if (mode.equals("CUSTOM") && (playerCount < 2 || playerCount > 4)) {
            throw new IllegalArgumentException("Custom games require 2, 3, or 4 players.");
        }
        int life = rules.startingLife();
        if (life < 1 || life > 999) {
            throw new IllegalArgumentException("Starting life must be from 1 to 999.");
        }
        String manaRule = rules.manaRule() == null ? "MTG" : rules.manaRule().toUpperCase();
        if (!manaRule.matches("MTG|HEARTSTONE")) {
            throw new IllegalArgumentException("Mana rule must be MTG or HEARTSTONE.");
        }
        int peaceTime = rules.peaceTimeTurns();
        if (peaceTime < 0 || peaceTime > 9) {
            throw new IllegalArgumentException("Peace time must be from 0 to 9 turns.");
        }
        return new GameRulesDto(mode, playerCount, life, manaRule, peaceTime);
    }
}
