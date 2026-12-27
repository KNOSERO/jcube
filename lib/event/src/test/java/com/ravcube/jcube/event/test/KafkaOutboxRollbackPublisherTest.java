package com.ravcube.jcube.event.test;

import com.ravcube.jcube.event.EventPublisher;
import com.ravcube.jcube.event.domain.OutboxRollbackDomainEvent;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@OutboxIntegrationTest
class KafkaOutboxRollbackPublisherTest {

    @Autowired private EventPublisher publisher;
    @Autowired private TransactionTemplate transactions;
    @Autowired private JdbcTemplate jdbc;
    @Value("${spring.kafka.bootstrap-servers}") private String bootstrapServers;
    private OutboxTestProbe outbox;

    @BeforeEach
    void beforeEach() {
        outbox = new OutboxTestProbe(jdbc, bootstrapServers);
        outbox.clear();
    }

    @Test
    void eventIsHandledAfterRollback() {
        OutboxRollbackDomainEvent event = new OutboxRollbackDomainEvent(UUID.randomUUID(), "rollback");

        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            status.setRollbackOnly();
        });

        assertEquals(1, outbox.eventCount(event.id()));
        assertEquals("ROLLED_BACK", outbox.attemptStatus(event.id()));
        outbox.assertPublished(event, event.id(), event.message(), "outbox.event.rollback", "KAFKA_AFTER_ROLLBACK");
    }

    @Test
    void eventIsNotHandledAfterCommit() {
        OutboxRollbackDomainEvent event = new OutboxRollbackDomainEvent(UUID.randomUUID(), "commit");

        transactions.executeWithoutResult(status -> publisher.publish(event));

        assertEquals(0, outbox.eventCount(event.id()));
        assertEquals("COMMITTED", outbox.attemptStatus(event.id()));
    }

    @Test
    void eventIsHandledAfterTransactionCompletes() {
        OutboxRollbackDomainEvent event = new OutboxRollbackDomainEvent(UUID.randomUUID(), "in-progress");

        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            assertEquals(0, outbox.eventCount(event.id()));
        });

        assertEquals(0, outbox.eventCount(event.id()));
        assertEquals("COMMITTED", outbox.attemptStatus(event.id()));
    }

    @Test
    void batchRollbackPublishesEveryEventOnOriginalRollbackTopic() {
        OutboxRollbackDomainEvent first = new OutboxRollbackDomainEvent(UUID.randomUUID(), "first");
        OutboxRollbackDomainEvent second = new OutboxRollbackDomainEvent(UUID.randomUUID(), "second");

        transactions.executeWithoutResult(status -> {
            publisher.publish(List.of(first, second));
            status.setRollbackOnly();
        });

        assertEquals(1, outbox.eventCount(first.id()));
        assertEquals(1, outbox.eventCount(second.id()));
        outbox.assertPublished(first, first.id(), first.message(), "outbox.event.rollback", "KAFKA_AFTER_ROLLBACK");
        outbox.assertPublished(second, second.id(), second.message(), "outbox.event.rollback", "KAFKA_AFTER_ROLLBACK");
    }

    @Test
    void rollbackAttemptRemainsForAuditAndUnrelatedRollbackDoesNotRepublishIt() {
        OutboxRollbackDomainEvent event = new OutboxRollbackDomainEvent(UUID.randomUUID(), "keep-attempt");

        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            status.setRollbackOnly();
        });

        assertEquals(1, outbox.attemptCount(event.id()));
        assertEquals("ROLLED_BACK", outbox.attemptStatus(event.id()));
        transactions.executeWithoutResult(status -> status.setRollbackOnly());
        assertEquals(1, outbox.eventCount(event.id()));
    }
}
