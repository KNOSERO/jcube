package com.ravcube.jcube.outbox;

import com.ravcube.jcube.event.domain.OutboxRollbackDomainEvent;
import com.ravcube.jcube.event.test.OutboxIntegrationTest;
import com.ravcube.jcube.event.test.OutboxTestProbe;
import com.ravcube.jcube.test.awaitility.Eventually;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import static com.ravcube.jcube.event.test.OutboxTestProbe.ATTEMPTS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@OutboxIntegrationTest
class KafkaOutboxRecoveryTest {

    @Autowired private TransactionTemplate transactions;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private OutboxAttemptRepository attempts;
    @Value("${spring.kafka.bootstrap-servers}") private String bootstrapServers;
    private OutboxTestProbe outbox;

    @BeforeEach
    void beforeEach() {
        outbox = new OutboxTestProbe(jdbc, bootstrapServers);
        outbox.clear();
    }

    @Test
    void recoveryPublishesAbandonedRollbackExactlyOnce() {
        OutboxRollbackDomainEvent abandoned = new OutboxRollbackDomainEvent(UUID.randomUUID(), "process-stopped-after-rollback");
        insertPendingAttempt(abandoned, true);

        Eventually.until(Duration.ofSeconds(10), Duration.ofMillis(100),
                () -> "ABORTED".equals(outbox.attemptStatus(abandoned.id())));

        assertEquals(1, outbox.eventCount(abandoned.id()));
        assertEquals("ABORTED", outbox.attemptStatus(abandoned.id()));
        outbox.assertPublished(abandoned, abandoned.id(), "abandoned", "outbox.event.rollback", "KAFKA_AFTER_ROLLBACK");
    }

    @Test
    void recoverySkipsAttemptLockedByAnotherService() throws Exception {
        OutboxRollbackDomainEvent pending = new OutboxRollbackDomainEvent(UUID.randomUUID(), "locked-by-worker");
        insertPendingAttempt(pending, false);
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<?> lockOwner = executor.submit(() -> transactions.executeWithoutResult(status -> {
                jdbc.queryForObject("select id from " + ATTEMPTS + " where rollback_payload like ? for update",
                        UUID.class, "%" + pending.id() + "%");
                locked.countDown();
                await(release);
            }));

            assertTrue(locked.await(5, TimeUnit.SECONDS));
            try {
                List<OutboxAttemptEntity> selected = pendingAttempts();
                assertTrue(selected.isEmpty());
            } finally {
                release.countDown();
            }
            lockOwner.get(5, TimeUnit.SECONDS);
        }

        assertEquals(1, pendingAttempts().size());
    }

    private void insertPendingAttempt(OutboxRollbackDomainEvent event, boolean stale) {
        String payload = "{\"id\":\"%s\",\"message\":\"abandoned\"}".formatted(event.id());
        jdbc.update("""
                insert into %s (id, status, created_at, rollback_topic, rollback_key, rollback_type, rollback_payload)
                values (?, 'PENDING', %s, ?, ?, ?, ?)
                """.formatted(ATTEMPTS, stale ? "now() - interval '3 minutes'" : "now()"),
                UUID.randomUUID(), "outbox.event.rollback", event.getKey(), OutboxRollbackDomainEvent.class.getName(), payload);
    }

    private List<OutboxAttemptEntity> pendingAttempts() {
        return transactions.execute(status -> attempts.findTop100ByStatusAndCreatedAtBeforeOrderByCreatedAtAsc(
                OutboxAttemptEntity.Status.PENDING, Instant.now().plusSeconds(1), PageRequest.of(0, 100)));
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for the test to release a database lock");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while holding a database lock", exception);
        }
    }
}
