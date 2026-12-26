package com.mtg.commander.service;

import com.mtg.commander.model.GameMessage;
import com.mtg.commander.repository.GameMessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DiscardAiDelivery {
    private static final Logger LOG = LoggerFactory.getLogger(DiscardAiDelivery.class);
    private final GameMessageAiDeliveryService delivery;
    private final GameMessageRepository messages;
    private final TransactionTemplate transactions;

    public DiscardAiDelivery(GameMessageAiDeliveryService delivery, GameMessageRepository messages,
            TransactionTemplate transactions) {
        this.delivery = delivery;
        this.messages = messages;
        this.transactions = transactions;
    }

    @Async("aiMessageExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliver(DiscardDecisionService.Requested event) {
        try {
            delivery.deliverExisting(event.slotKey(), event.messageId());
        } catch (ResponseStatusException exception) {
            LOG.warn("Could not deliver discard prompt {}", event.messageId(), exception);
            transactions.executeWithoutResult(status -> messages.findById(event.messageId()).ifPresent(message -> {
                if (message.getAiResponseStatus() == null) {
                    message.setAiResponseStatus(GameMessage.AiResponseStatus.FAILED);
                    message.setAiResponseError(exception.getReason());
                }
            }));
        }
    }
}
