package com.mtg.commander.service;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.PlayerGameState;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Keeps the active side of double-faced cards consistent; single-faced cards are never changed. */
final class CardFaceRules {
    private CardFaceRules() {}

    /** Lands and attached cards count as being on the battlefield, whoever controls them. */
    static Set<GameCardInstance> onBattlefield(GameSession game) {
        Set<GameCardInstance> cards = new HashSet<>();
        for (PlayerGameState player : game.getPlayers()) {
            player.getBattlefield().forEach((GameCardInstance card) -> addWithAttachments(card, cards));
            player.getLands().forEach((GameCardInstance card) -> addWithAttachments(card, cards));
        }
        return cards;
    }

    static void resetCardsThatLeft(GameSession game, Set<GameCardInstance> previouslyOnBattlefield) {
        Set<GameCardInstance> current = onBattlefield(game);
        previouslyOnBattlefield.stream()
                .filter((GameCardInstance card) -> !current.contains(card))
                .forEach(GameCardInstance::resetToFrontFace);
    }

    /** Repairs cards still holding the combined "front // back" data from before back faces were imported. */
    static void syncAll(GameSession game) {
        for (PlayerGameState player : game.getPlayers()) {
            for (Iterable<GameCardInstance> zone : List.of(player.getDeck(), player.getHand(),
                    player.getGraveyard(), player.getBattlefield(), player.getExiled(), player.getLands(),
                    player.getCommandZone())) {
                zone.forEach((GameCardInstance card) -> card.syncFace(null));
            }
            if (player.getCommander() != null) {
                player.getCommander().syncFace(null);
            }
        }
    }

    private static void addWithAttachments(GameCardInstance card, Set<GameCardInstance> cards) {
        if (cards.add(card)) {
            card.getAttachedCards().forEach((GameCardInstance attached) -> addWithAttachments(attached, cards));
        }
    }
}
