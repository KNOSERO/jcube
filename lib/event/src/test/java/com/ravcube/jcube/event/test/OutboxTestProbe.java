package com.ravcube.jcube.event.test;

import com.ravcube.jcube.event.DomainEvent;
import com.ravcube.jcube.test.kafka.KafkaTestMessages;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class OutboxTestProbe {
    public static final String EVENTS = "outbox_it.test_event_outbox";
    public static final String ATTEMPTS = "outbox_it.test_event_outbox_attempt";

    private final JdbcTemplate jdbc;
    private final String bootstrapServers;

    public OutboxTestProbe(JdbcTemplate jdbc, String bootstrapServers) {
        this.jdbc = jdbc;
        this.bootstrapServers = bootstrapServers;
    }

    public void clear() {
        jdbc.update("delete from " + EVENTS);
        jdbc.update("delete from " + ATTEMPTS);
    }

    public int eventCount(UUID id) {
        return jdbc.queryForObject("select count(*) from " + EVENTS + " where payload::text like ?",
                Integer.class, "%" + id + "%");
    }

    public String attemptStatus(UUID id) {
        return jdbc.queryForObject("select status from " + ATTEMPTS + " where rollback_payload like ?",
                String.class, "%" + id + "%");
    }

    public int attemptCount(UUID id) {
        return jdbc.queryForObject("select count(*) from " + ATTEMPTS + " where rollback_payload like ?",
                Integer.class, "%" + id + "%");
    }

    public void assertPublished(DomainEvent event, UUID id, String message, String topic, String source) {
        Map<String, Object> row = jdbc.queryForMap("select id, aggregatetype, aggregateid, type, source from "
                + EVENTS + " where payload::text like ?", "%" + id + "%");
        assertNotNull(row.get("id"));
        assertEquals(topic, row.get("aggregatetype"));
        assertEquals(event.getKey(), row.get("aggregateid"));
        assertEquals(event.getClass().getName(), row.get("type"));
        assertEquals(source, row.get("source"));

        ConsumerRecord<String, String> record = KafkaTestMessages.await(
                bootstrapServers, topic, item -> item.value().contains(id.toString()));
        assertEquals(event.getKey(), record.key());
        assertEquals(event.getClass().getName(), KafkaTestMessages.header(record, "__TypeId__"));
        assertEquals(source, KafkaTestMessages.header(record, "source"));
        assertTrue(record.value().contains(message));
    }
}
