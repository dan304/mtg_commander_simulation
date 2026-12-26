package com.mtg.commander.webapp;

import com.mtg.commander.model.GameAction;
import com.mtg.commander.repository.GameActionRepository;
import com.mtg.commander.service.GameMessageAiDeliveryService;
import com.mtg.commander.service.HumanScryService;
import com.mtg.commander.service.ScryActionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/actions/scry")
public class ScryActionController {
    private final ScryActionService scries;
    private final GameActionRepository actions;
    private final GameMessageAiDeliveryService delivery;
    private final SeatAccessService access;

    public ScryActionController(ScryActionService scries, GameActionRepository actions,
            GameMessageAiDeliveryService delivery, SeatAccessService access) {
        this.scries = scries;
        this.actions = actions;
        this.delivery = delivery;
        this.access = access;
    }

    @PostMapping
    public HumanScryService.View start(@RequestBody HumanScryService.Start request) {
        access.authorizeAdminMutation("start a scry");
        HumanScryService.View result = scries.start(request);
        GameAction action = actions.findById(result.id()).orElseThrow();
        delivery.deliverExisting(request.slotKey(), action.getGameMessageId());
        return result;
    }
}
