package com.mtg.commander.webapp;

import com.mtg.commander.service.GameMessageAiDeliveryService;
import com.mtg.commander.service.SearchActionService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SearchActionAiDeliveryListener {
    private final GameMessageAiDeliveryService delivery;

    public SearchActionAiDeliveryListener(GameMessageAiDeliveryService delivery) {
        this.delivery = delivery;
    }

    @Async("aiMessageExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliver(SearchActionService.AiDeliveryRequested event) {
        delivery.deliverExisting(event.slotKey(), event.messageId());
    }
}
