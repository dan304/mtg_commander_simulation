package com.mtg.commander.webapp;

import com.mtg.commander.service.HumanInteractionService;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/player/interactions")
public class PlayerInteractionController {
    private final SeatAccessService access;
    private final PlayerSeatService seats;
    private final HumanInteractionService interactions;

    public PlayerInteractionController(SeatAccessService access, PlayerSeatService seats,
                                       HumanInteractionService interactions) {
        this.access = access;
        this.seats = seats;
        this.interactions = interactions;
    }

    @PostMapping
    public HumanInteractionService.Result submit(@RequestBody HumanInteractionService.Request request,
                                                 HttpServletRequest servletRequest) {
        if (request == null || request.seat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A player seat is required.");
        }
        access.authorizeSeat(request.seat(), "perform this interaction");
        boolean admin = access.authenticatedAsHumanAdmin();
        if (admin && !seats.adminControlledSeats().contains(request.seat())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The administrator does not control this seat.");
        }
        HttpSession session = servletRequest.getSession(false);
        boolean skip = admin && session != null
                && Boolean.TRUE.equals(session.getAttribute(AdminControlController.SKIP_APPROVAL));
        HumanInteractionService.Actor actor = admin ? HumanInteractionService.Actor.ADMIN
                : access.authenticatedPlayerSeat() != null ? HumanInteractionService.Actor.AUTHENTICATED_PLAYER
                : HumanInteractionService.Actor.SHARED_DEVICE;
        return interactions.submit(request, actor, skip);
    }
}
