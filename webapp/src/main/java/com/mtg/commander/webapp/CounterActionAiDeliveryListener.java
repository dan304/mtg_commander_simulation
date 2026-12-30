package com.mtg.commander.webapp;

import com.mtg.commander.service.CounterActionService;
import com.mtg.commander.service.GameMessageAiDeliveryService;
import com.mtg.commander.service.GameMessageAiWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class CounterActionAiDeliveryListener {
    private static final Logger LOG = LoggerFactory.getLogger(CounterActionAiDeliveryListener.class);
    private final GameMessageAiDeliveryService delivery;
    private final GameMessageAiWorker worker;

    public CounterActionAiDeliveryListener(GameMessageAiDeliveryService delivery, GameMessageAiWorker worker) {
        this.delivery = delivery;
        this.worker = worker;
    }

    @Async("aiMessageExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliver(CounterActionService.AiDeliveryRequested event) {
        try {
            delivery.deliverExisting(event.slotKey(), event.messageId());
        } catch (RuntimeException exception) {
            LOG.error("Counter action message {} could not be delivered", event.messageId(), exception);
            worker.fail(event.messageId(), event.gameId(), "Counter action delivery failed. Check the server logs and retry.");
        }
    }

    @Async("aiMessageExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void closePrompt(CounterActionService.ClosePromptRequested event) {
        worker.closePrompt(event.messageId(), event.gameId());
    }
}
