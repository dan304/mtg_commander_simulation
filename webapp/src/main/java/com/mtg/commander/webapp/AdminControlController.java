package com.mtg.commander.webapp;

import com.mtg.commander.service.PlayerSeatService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/admin/control")
public class AdminControlController {
    static final String SKIP_APPROVAL = AdminControlController.class.getName() + ".skipApproval";
    private final PlayerSeatService seats;

    public AdminControlController(PlayerSeatService seats) {
        this.seats = seats;
    }

    public record Control(List<Integer> adminControlledSeats, boolean skipApproval) {}
    public record SeatSetting(Boolean enabled) {}
    public record ApprovalSetting(Boolean skipApproval) {}

    @GetMapping
    public Control get(HttpSession session) {
        return new Control(seats.adminControlledSeats(), Boolean.TRUE.equals(session.getAttribute(SKIP_APPROVAL)));
    }

    @PutMapping("/seats/{seat}")
    public Control setSeat(@PathVariable int seat, @RequestBody SeatSetting setting, HttpSession session) {
        if (setting == null || setting.enabled() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The enabled setting is required.");
        }
        seats.setAdminControlled(seat, setting.enabled());
        return get(session);
    }

    @PutMapping("/approval")
    public Control setApproval(@RequestBody ApprovalSetting setting, HttpSession session) {
        if (setting == null || setting.skipApproval() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The approval setting is required.");
        }
        session.setAttribute(SKIP_APPROVAL, setting.skipApproval());
        return get(session);
    }
}
