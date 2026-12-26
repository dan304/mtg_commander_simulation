package com.mtg.commander.webapp;

import com.mtg.commander.service.FloatingManaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/floating-mana")
public class FloatingManaController {
    private final FloatingManaService mana;
    private final SeatAccessService access;

    public FloatingManaController(FloatingManaService mana, SeatAccessService access) {
        this.mana = mana;
        this.access = access;
    }

    @GetMapping
    public FloatingManaService.State current() {
        access.authorizeAdminMutation("view floating mana");
        return mana.current();
    }

    @PostMapping
    public FloatingManaService.State add(@RequestBody FloatingManaService.Add request) {
        access.authorizeAdminMutation("add floating mana");
        return mana.add(request);
    }

    @PostMapping("/expiration")
    public FloatingManaService.State setExpiration(@RequestBody FloatingManaService.Expiration request) {
        access.authorizeAdminMutation("set floating mana expiration");
        return mana.setExpiration(request);
    }
}
