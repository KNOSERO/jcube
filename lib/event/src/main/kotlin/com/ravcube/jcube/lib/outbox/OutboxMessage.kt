package com.ravcube.jcube.lib.outbox

import com.ravcube.jcube.lib.event.DomainEvent
import com.ravcube.jcube.lib.event.EventSource
import java.util.Objects

private class OutboxMessage(
    val topic: String,
    val key: String,
    val type: String,
    val payload: String,
    val source: EventSource
) {
    companion object {
        @JvmStatic
        fun rollback(topic: String, key: String, type: String, payload: String): OutboxMessage =
            OutboxMessage(topic, key, type, payload, EventSource.KAFKA_AFTER_ROLLBACK)

        @JvmStatic
        fun create(event: DomainEvent, source: EventSource, payload: String): OutboxMessage = OutboxMessage(
            topic = source.formatTopic(DomainEvent.getTopic(event.javaClass)),
            key = Objects.requireNonNull(event.key, "event key must not be null"),
            type = event.javaClass.name,
            payload = payload,
            source = source
        )
    }
}
