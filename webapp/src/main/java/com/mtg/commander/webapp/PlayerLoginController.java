package com.mtg.commander.webapp;

import com.mtg.commander.service.PlayerSeatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/player")
public class PlayerLoginController {
    private static final String PLAYER_ROLE_PREFIX = "ROLE_PLAYER_SEAT_";

    private final PlayerSeatService seats;
    private final SeatAccessService access;
    private final SecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();
    private final SecurityContextHolderStrategy contextStrategy = SecurityContextHolder.getContextHolderStrategy();

    public PlayerLoginController(PlayerSeatService seats, SeatAccessService access) {
        this.seats = seats;
        this.access = access;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody(required = false) Map<String, Object> body,
                                     HttpServletRequest request, HttpServletResponse response, CsrfToken csrfToken) {
        Integer seat = body == null || !(body.get("seat") instanceof Number)
                ? null : ((Number) body.get("seat")).intValue();
        String pin = body == null ? null : (body.get("pin") instanceof String
                ? (String) body.get("pin") : null);
        if (seat == null || !seats.verifyPin(seat, pin)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid player PIN.");
        }
        request.getSession(true);
        request.changeSessionId();
        SecurityContext context = contextStrategy.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "player-seat-" + seat, null,
                List.of(new SimpleGrantedAuthority(PLAYER_ROLE_PREFIX + seat))));
        contextStrategy.setContext(context);
        contextRepository.saveContext(context, request, response);
        csrfToken.getToken();
        return Map.of("authenticated", true, "seat", seat);
    }

    @GetMapping("/session")
    public Map<String, Object> session(CsrfToken csrfToken) {
        csrfToken.getToken();
        Integer seat = access.authenticatedPlayerSeat();
        if (seat == null || seats.listSeats().stream().noneMatch(entry ->
                entry.seat() == seat && entry.human() && entry.pinEnabled())) {
            return Map.of("authenticated", false, "hasProtectedSeats", seats.hasProtectedSeats());
        }
        return Map.of("authenticated", true, "seat", seat, "hasProtectedSeats", seats.hasProtectedSeats());
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpServletRequest request) {
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }
        SecurityContextHolder.clearContext();
        return Map.of("authenticated", false);
    }
}
