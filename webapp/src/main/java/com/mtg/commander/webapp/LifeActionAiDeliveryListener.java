package com.mtg.commander.webapp;

import com.mtg.commander.service.GameMessageAiDeliveryService;
import com.mtg.commander.service.GameMessageAiWorker;
import com.mtg.commander.service.LifeActionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class LifeActionAiDeliveryListener {
    private static final Logger LOG = LoggerFactory.getLogger(LifeActionAiDeliveryListener.class);
    private final GameMessageAiDeliveryService delivery;
    private final GameMessageAiWorker worker;

    public LifeActionAiDeliveryListener(GameMessageAiDeliveryService delivery, GameMessageAiWorker worker) {
        this.delivery = delivery;
        this.worker = worker;
    }

    @Async("aiMessageExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliver(LifeActionService.AiDeliveryRequested event) {
        try {
            delivery.deliverExisting(event.slotKey(), event.messageId());
        } catch (RuntimeException exception) {
            LOG.error("Life action message {} could not be delivered", event.messageId(), exception);
            worker.fail(event.messageId(), event.gameId(), "Life action delivery failed. Check the server logs and retry.");
        }
    }

    @Async("aiMessageExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void closePrompt(LifeActionService.ClosePromptRequested event) {
        worker.closePrompt(event.messageId(), event.gameId());
    }
}
