package com.mtg.commander.webapp;

import com.mtg.commander.dto.AiAdminQueueDtos;
import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.model.GameSession;
import com.mtg.commander.repository.GameSessionRepository;
import com.mtg.commander.service.ActiveGameService;
import com.mtg.commander.service.AiAdminQueueService;
import com.mtg.commander.service.AiMessageService;
import com.mtg.commander.service.OllamaClient;
import com.mtg.commander.service.PlayerSeatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:aimessaging;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
class AiMessageH2IntegrationTest {
    @Autowired GameSessionRepository games;
    @Autowired ActiveGameService activeGames;
    @Autowired PlayerSeatService seats;
    @Autowired AiAdminQueueService queue;
    @Autowired AiMessageService messages;
    @MockBean OllamaClient ollama;

    @Test
    void persistsExistingSubmissionsAndConcurrentResponses() throws Exception {
        GameSession game = new GameSession();
        game.setSlotKey("h2-ai-messaging");
        game = games.saveAndFlush(game);
        activeGames.activate(game);
        seats.setHuman(2, false);
        seats.setHuman(3, false);
        seats.setOllamaModel(2, "slow");
        seats.setOllamaModel(3, "fast");
        queue.submit(2, new AiAdminQueueDtos.Submission(game.getSlotKey(), "MOVE",
                new AiAdminQueueDtos.Move(List.of(), "existing"), null));
        assertThat(queue.list().items().get(0).status()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);

        CountDownLatch slowStarted = new CountDownLatch(1);
        CountDownLatch releaseSlow = new CountDownLatch(1);
        when(ollama.generate("slow", "first")).thenAnswer(invocation -> {
            assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
            slowStarted.countDown();
            if (!releaseSlow.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Slow request was not released");
            }
            return "first response";
        });
        when(ollama.generate("fast", "second")).thenReturn("second response");
        try {
            messages.sendMessage(2, "first");
            assertThat(slowStarted.await(3, TimeUnit.SECONDS)).isTrue();
            messages.sendMessage(3, "second");
            eventually(() -> {
                var items = queue.list().items();
                assertThat(items.get(0).status()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
                assertThat(items.get(0).move().comment()).isEqualTo("second response");
                assertThat(items.get(1).status()).isEqualTo(AiAdminQueueItem.STATUS_PENDING);
                assertThat(items.get(1).move().comment()).isEqualTo("first");
            });
            releaseSlow.countDown();
            eventually(() -> {
                var item = queue.list().items().get(1);
                assertThat(item.status()).isEqualTo(AiAdminQueueItem.STATUS_COMPLETED);
                assertThat(item.senderSeat()).isEqualTo(2);
                assertThat(item.move().comment()).isEqualTo("first response");
            });
        } finally {
            releaseSlow.countDown();
        }
    }

    private static void eventually(Runnable assertion) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (true) {
            try {
                assertion.run();
                return;
            } catch (AssertionError error) {
                if (System.nanoTime() >= deadline) {
                    throw error;
                }
                Thread.sleep(25);
            }
        }
    }
}
