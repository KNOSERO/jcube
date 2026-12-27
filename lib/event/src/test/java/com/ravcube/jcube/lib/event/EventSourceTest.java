package com.ravcube.jcube.lib.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventSourceTest {
    @Test
    void springSourcesHaveNoKafkaSuffix() {
        assertFalse(EventSource.SPRING_AFTER_COMMIT.isKafka());
        assertFalse(EventSource.SPRING_AFTER_ROLLBACK.isKafka());
        assertEquals(EventPhase.COMMIT, EventSource.SPRING_AFTER_COMMIT.phase());
        assertEquals(EventPhase.ROLLBACK, EventSource.SPRING_AFTER_ROLLBACK.phase());
        assertEquals("orders", EventSource.SPRING_AFTER_COMMIT.formatTopic("orders"));
        assertEquals("orders", EventSource.SPRING_AFTER_ROLLBACK.formatTopic("orders"));
    }

    @Test
    void kafkaSourcesExposeTheirPhaseAndTopic() {
        assertTrue(EventSource.KAFKA_AFTER_COMMIT.isKafka());
        assertTrue(EventSource.KAFKA_AFTER_ROLLBACK.isKafka());
        assertEquals(EventPhase.COMMIT, EventSource.KAFKA_AFTER_COMMIT.phase());
        assertEquals(EventPhase.ROLLBACK, EventSource.KAFKA_AFTER_ROLLBACK.phase());
        assertEquals("orders.commit", EventSource.KAFKA_AFTER_COMMIT.formatTopic("orders"));
        assertEquals("orders.rollback", EventSource.KAFKA_AFTER_ROLLBACK.formatTopic("orders"));
    }
}
