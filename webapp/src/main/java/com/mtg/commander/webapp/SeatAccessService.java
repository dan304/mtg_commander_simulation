package com.mtg.commander.webapp;

import com.mtg.commander.dto.GameStateDto;
import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.repository.GameCardInstanceRepository;
import com.mtg.commander.service.PlayerSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class SeatAccessService {
    private static final String HUMAN_AUTHORITY = "ROLE_HUMAN";
    private static final String PLAYER_AUTHORITY_PREFIX = "ROLE_PLAYER_SEAT_";

    private final PlayerSeatService seats;
    private final GameCardInstanceRepository cardInstances;

    public SeatAccessService(PlayerSeatService seats, GameCardInstanceRepository cardInstances) {
        this.seats = seats;
        this.cardInstances = cardInstances;
    }

    public Integer authenticatedPlayerSeat() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String name = authority.getAuthority();
            if (name.startsWith(PLAYER_AUTHORITY_PREFIX)) {
                try {
                    int seat = Integer.parseInt(name.substring(PLAYER_AUTHORITY_PREFIX.length()));
                    if (seat >= 1 && seat <= PlayerSeatService.SEAT_COUNT) {
                        return seat;
                    }
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    public boolean authenticatedAsHumanAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() && authentication.getAuthorities().stream()
                .anyMatch(authority -> HUMAN_AUTHORITY.equals(authority.getAuthority()));
    }

    public void authorizeMutation(String action) {
        if (authenticatedAsHumanAdmin()) {
            return;
        }
        Integer seat = authenticatedPlayerSeat();
        if (seat == null && seats.hasProtectedSeats()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Log in to a protected player seat before " + action + ".");
        }
        if (seat != null && !seats.listSeats().stream()
                .anyMatch(player -> player.seat() == seat && player.human()
                        && player.pinEnabled())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The authenticated seat does not have protected human-seat access.");
        }
    }

    public void authorizeSeat(int seat, String action) {
        authorizeMutation(action);
        Integer authenticatedSeat = authenticatedPlayerSeat();
        if (authenticatedSeat != null && authenticatedSeat != seat) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The authenticated player seat cannot " + action + " for another seat.");
        }
    }

    public void authorizeAdminMutation(String action) {
        if (!authenticatedAsHumanAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Administrator authentication is required to " + action + ".");
        }
    }

    public void authorizeSharedOrAdminMutation(String action) {
        if (authenticatedAsHumanAdmin()) {
            return;
        }
        if (authenticatedPlayerSeat() != null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Use the protected game snapshot endpoint to " + action + ".");
        }
        if (seats.hasProtectedSeats()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Log in to a protected player seat before " + action + ".");
        }
    }

    public void authorizeCardInstance(String slotKey, Long instanceId, String action) {
        authorizeMutation(action);
        Integer authenticatedSeat = authenticatedPlayerSeat();
        if (authenticatedSeat == null) {
            return;
        }
        if (instanceId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A source card is required.");
        }
        GameCardInstance instance = cardInstances.findById(instanceId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Source card not found."));
        if (instance.getOwner() == null || instance.getOwner().getGameSession() == null
                || !slotKey.equals(instance.getOwner().getGameSession().getSlotKey())
                || instance.getOwner().getPlayerId() != authenticatedSeat) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The authenticated seat cannot " + action + " this card.");
        }
    }

    public GameStateDto projectGameState(GameStateDto state) {
        if (state == null) {
            return null;
        }
        if (authenticatedAsHumanAdmin()) {
            return state;
        }
        Integer authenticatedSeat = authenticatedPlayerSeat();
        List<PlayerSeatDto> seatConfiguration = seats.listSeats();
        List<GameStateDto.PlayerStateDto> projected = new ArrayList<>();
        for (GameStateDto.PlayerStateDto player : state.players()) {
            boolean protectedSeat = seatConfiguration.stream()
                    .anyMatch(seat -> seat.seat() == player.playerId()
                            && seat.human() && seat.pinEnabled());
            boolean ownSeat = authenticatedSeat != null && authenticatedSeat == player.playerId();
            if (protectedSeat && !ownSeat) {
                projected.add(new GameStateDto.PlayerStateDto(
                        player.playerId(), player.name(), player.lifePoints(), player.poisonCounters(),
                        player.humanPlayer(), player.commanderDamageByPlayerId(), player.commander(),
                        List.of(), List.of(), player.graveyard(), player.battlefield(), player.exiled(),
                        player.lands(), player.commandZone(), player.floatingMana(), player.floatingManaExpires()));
            } else {
                projected.add(player);
            }
        }
        return new GameStateDto(state.slotKey(), state.turnNumber(), state.currentPhase(),
                state.currentPlayerId(), state.version(), projected, state.rules(), state.interactionKey());
    }

    public GameStateDto mergeSeatSave(GameStateDto original, GameStateDto submitted) {
        if (submitted == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game state is required.");
        }
        Integer seat = authenticatedPlayerSeat();
        if (seat == null) {
            if (seats.hasProtectedSeats()) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Log in to a protected player seat before saving.");
            }
            return submitted;
        }
        if (authenticatedAsHumanAdmin()) {
            return submitted;
        }
        if (!seats.listSeats().stream().anyMatch(player ->
                player.seat() == seat && player.human() && player.pinEnabled())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "The authenticated seat does not have protected human-seat access.");
        }
        GameStateDto.PlayerStateDto submittedPlayer = submitted.players().stream()
                .filter(player -> player.playerId() == seat)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "The submitted state does not contain the authenticated seat."));
        List<GameStateDto.PlayerStateDto> merged = new ArrayList<>(original.players());
        for (int i = 0; i < merged.size(); i++) {
            if (merged.get(i).playerId() == seat) {
                merged.set(i, submittedPlayer);
                break;
            }
        }
        return new GameStateDto(submitted.slotKey(), submitted.turnNumber(), submitted.currentPhase(),
                submitted.currentPlayerId(), submitted.version(), merged, submitted.rules(), submitted.interactionKey());
    }
}
