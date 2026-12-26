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
import org.springframework.transaction.TransactionStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ActionDecisionAiDelivery {
    private static final Logger LOG = LoggerFactory.getLogger(ActionDecisionAiDelivery.class);
    private final GameMessageAiDeliveryService delivery;
    private final GameMessageRepository messages;
    private final TransactionTemplate transactions;

    public ActionDecisionAiDelivery(GameMessageAiDeliveryService delivery, GameMessageRepository messages,
            TransactionTemplate transactions) {
        this.delivery = delivery;
        this.messages = messages;
        this.transactions = transactions;
    }

    @Async("aiMessageExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliver(DiscardDecisionService.Requested event) {
        deliver(event.slotKey(), event.messageId());
    }

    @Async("aiMessageExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliver(CommanderReturnService.Requested event) {
        deliver(event.slotKey(), event.messageId());
    }

    private void deliver(String slotKey, long messageId) {
        try {
            delivery.deliverExisting(slotKey, messageId);
        } catch (ResponseStatusException exception) {
            LOG.warn("Could not deliver action prompt {}", messageId, exception);
            transactions.executeWithoutResult((TransactionStatus status) ->
                    messages.findById(messageId).ifPresent((GameMessage message) -> {
                if (message.getAiResponseStatus() == null) {
                    message.setAiResponseStatus(GameMessage.AiResponseStatus.FAILED);
                    message.setAiResponseError(exception.getReason());
                }
            }));
        }
    }
}
