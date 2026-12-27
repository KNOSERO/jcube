package com.ravcube.jcube.event.test;

import com.ravcube.jcube.event.DomainEvent;
import com.ravcube.jcube.event.EventPublisher;
import com.ravcube.jcube.event.domain.OutboxCommitDomainEvent;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@OutboxIntegrationTest
class KafkaOutboxCommitPublisherTest {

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
    void eventIsHandledAfterCommit() {
        OutboxCommitDomainEvent event = new OutboxCommitDomainEvent(UUID.randomUUID(), "commit");

        transactions.executeWithoutResult(status -> {
            jdbc.update("insert into outbox_it.business_change (id) values (?)", event.id());
            publisher.publish(event);
        });

        assertEquals(1, businessChangeCount(event.id()));
        assertEquals(1, outbox.eventCount(event.id()));
        outbox.assertPublished(event, event.id(), event.message(), "outbox.event.commit", "KAFKA_AFTER_COMMIT");
    }

    @Test
    void eventIsNotHandledAfterRollback() {
        OutboxCommitDomainEvent event = new OutboxCommitDomainEvent(UUID.randomUUID(), "rollback");

        transactions.executeWithoutResult(status -> {
            jdbc.update("insert into outbox_it.business_change (id) values (?)", event.id());
            publisher.publish(event);
            status.setRollbackOnly();
        });

        assertEquals(0, businessChangeCount(event.id()));
        assertEquals(0, outbox.eventCount(event.id()));
        assertEquals(0, outbox.attemptCount(event.id()));
    }

    @Test
    void eventIsHandledAfterTransactionCompletes() {
        OutboxCommitDomainEvent event = new OutboxCommitDomainEvent(UUID.randomUUID(), "in-progress");

        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            assertEquals(0, outbox.eventCount(event.id()));
        });

        assertEquals(1, outbox.eventCount(event.id()));
    }

    @Test
    void batchEventsKeepTheOriginalTopicAndPayload() {
        OutboxCommitDomainEvent first = new OutboxCommitDomainEvent(UUID.randomUUID(), "first");
        OutboxCommitDomainEvent second = new OutboxCommitDomainEvent(UUID.randomUUID(), "second");

        transactions.executeWithoutResult(status -> publisher.publish(List.of(first, second)));

        assertEquals(1, outbox.eventCount(first.id()));
        assertEquals(1, outbox.eventCount(second.id()));
        outbox.assertPublished(first, first.id(), first.message(), "outbox.event.commit", "KAFKA_AFTER_COMMIT");
        outbox.assertPublished(second, second.id(), second.message(), "outbox.event.commit", "KAFKA_AFTER_COMMIT");
    }

    @Test
    void unannotatedEventIsRejectedWithoutCreatingOutboxRows() {
        UnregisteredEvent event = new UnregisteredEvent(UUID.randomUUID());

        assertThrows(IllegalArgumentException.class, () ->
                transactions.executeWithoutResult(status -> publisher.publish(event)));

        assertEquals(0, jdbc.queryForObject("select count(*) from " + OutboxTestProbe.EVENTS, Integer.class));
    }

    private int businessChangeCount(UUID id) {
        return jdbc.queryForObject("select count(*) from outbox_it.business_change where id = ?",
                Integer.class, id);
    }

    private record UnregisteredEvent(UUID id) implements DomainEvent {
    }
}
