package com.mtg.commander.service;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.model.ManaPayment;
import com.mtg.commander.model.PlayerGameState;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class CommanderRemovalRules {
    private CommanderRemovalRules() {}

    static void move(GameSession game, GameCardInstance commander, CommanderReturnService.Removal cause,
                     int controller) {
        validateAttachments(game, commander, new HashSet<>());
        if (cause == CommanderReturnService.Removal.DESTROY && indestructible(game, commander, controller)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Indestructible prevents destroying this commander.");
        }
        List<GameCardInstance> departing = new ArrayList<>();
        collectAuras(commander, departing, new HashSet<>());
        for (GameCardInstance card : departing) {
            if (card.getOwner() == null || !game.getPlayers().contains(card.getOwner())
                    || game.getPlayers().stream().noneMatch((PlayerGameState player) -> player.getBattlefield().contains(card))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A departing permanent has an invalid owner or location.");
            }
        }
        List<GameCardInstance> relevant = new ArrayList<>(departing);
        game.getPlayers().forEach((PlayerGameState player) -> relevant.addAll(player.getBattlefield()));
        for (GameCardInstance card : relevant) {
            if (card.isFaceDown()) {
                continue;
            }
            String text = text(card);
            if (text.contains("instead") && Pattern.compile("\\b(die|dies|graveyard|exile|destroy|battlefield)\\b").matcher(text).find()) {
                throw unsupported("Removal replacement effects require manual resolution; no cards were moved.");
            }
            if (cause == CommanderReturnService.Removal.DESTROY && text.contains("regenerat")
                    && (departing.contains(card) || commander.getAttachedCards().contains(card))) {
                throw unsupported("Regeneration is not supported; resolve it explicitly before removal.");
            }
        }
        for (GameCardInstance card : departing) {
            game.getPlayers().forEach((PlayerGameState player) -> player.getBattlefield().remove(card));
            boolean exile = card == commander && cause == CommanderReturnService.Removal.EXILE;
            (exile ? card.getOwner().getExiled() : card.getOwner().getGraveyard()).add(card);
            card.setInExile(exile);
            card.setInGraveyard(!exile);
            card.setTapped(false);
            card.setSummoningSick(false);
            card.setFaceDown(false);
            card.setForetold(false);
            card.resetToFrontFace();
            card.getAttachedCards().clear();
        }
        game.getPlayers().forEach((PlayerGameState player) -> player.getBattlefield().forEach(
                (GameCardInstance card) -> card.getAttachedCards().removeAll(departing)));
    }

    private static void validateAttachments(GameSession game, GameCardInstance card, Set<GameCardInstance> seen) {
        if (!seen.add(card)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Attachments contain a cycle or duplicate.");
        }
        if (card.getOwner() == null || !game.getPlayers().contains(card.getOwner())
                || game.getPlayers().stream().noneMatch(
                    (PlayerGameState player) -> player.getBattlefield().contains(card))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An attached permanent has an invalid owner or location.");
        }
        for (GameCardInstance attached : card.getAttachedCards()) {
            if (!type(attached, "Aura") && !type(attached, "Equipment") && !type(attached, "Fortification")) {
                throw unsupported("Only Aura, Equipment and Fortification attachments are supported for removal.");
            }
            validateAttachments(game, attached, seen);
        }
    }

    private static void collectAuras(GameCardInstance card, List<GameCardInstance> departing, Set<GameCardInstance> seen) {
        if (!seen.add(card)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Attachments contain a cycle or duplicate.");
        }
        departing.add(card);
        for (GameCardInstance attached : card.getAttachedCards()) {
            if (type(attached, "Aura")) {
                collectAuras(attached, departing, seen);
            } else if (!type(attached, "Equipment") && !type(attached, "Fortification")) {
                throw unsupported("Only Aura, Equipment and Fortification attachments are supported for removal.");
            }
        }
    }

    private static boolean indestructible(GameSession game, GameCardInstance commander, int controller) {
        if (!commander.isFaceDown()
                && Pattern.compile("(?im)(?:^|,)\\s*indestructible\\s*(?:$|[,(])").matcher(text(commander)).find()) {
            return true;
        }
        for (GameCardInstance attached : commander.getAttachedCards()) {
            if (!attached.isFaceDown() && text(attached).contains("indestructible")
                    && text(attached).contains("as long as")) {
                throw unsupported("Conditional indestructible effects require manual resolution before destruction.");
            }
            if (!attached.isFaceDown() && Pattern.compile("(enchanted|equipped) (creature|permanent) has indestructible")
                    .matcher(text(attached)).find()) {
                return true;
            }
        }
        for (GameCardInstance grant : game.getPlayerById(controller).getBattlefield()) {
            if (grant.isFaceDown()) {
                continue;
            }
            String text = text(grant);
            if (text.contains("indestructible") && text.contains("as long as")) {
                throw unsupported("Conditional indestructible effects require manual resolution before destruction.");
            }
            String recipients = ManaPayment.isCreature(commander) ? "(creatures|permanents)" : "permanents";
            Matcher effect = Pattern.compile("(?m)(?:^|[.])\\s*(other )?" + recipients
                    + " you control have indestructible").matcher(text);
            boolean supported = false;
            while (effect.find()) {
                supported = true;
                if (Pattern.compile("\\b(if|unless|during|while)\\b").matcher(text).find()) {
                    throw unsupported("Conditional indestructible effects require manual resolution before destruction.");
                }
                if (grant != commander || effect.group(1) == null) {
                    return true;
                }
            }
            if (!supported && text.contains("you control") && text.contains("indestructible")) {
                throw unsupported("Restricted indestructible grants require manual resolution before destruction.");
            }
        }
        return false;
    }

    private static String text(GameCardInstance card) {
        return card.getText() == null ? "" : card.getText().toLowerCase(Locale.ROOT);
    }

    private static boolean type(GameCardInstance card, String type) {
        return card.getTypeLine() != null && Pattern.compile("\\b" + type + "\\b", Pattern.CASE_INSENSITIVE)
                .matcher(card.getTypeLine()).find();
    }

    private static ResponseStatusException unsupported(String message) {
        return new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, message);
    }
}
