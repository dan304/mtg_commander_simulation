package com.mtg.commander.webapp;

import com.mtg.commander.service.DrawActionService;
import com.mtg.commander.service.GameMessageAiDeliveryService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class DrawActionAiDeliveryListener {
    private final GameMessageAiDeliveryService delivery;

    public DrawActionAiDeliveryListener(GameMessageAiDeliveryService delivery) {
        this.delivery = delivery;
    }

    @Async("aiMessageExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliver(DrawActionService.AiDeliveryRequested event) {
        delivery.deliverExisting(event.slotKey(), event.messageId());
    }
}
