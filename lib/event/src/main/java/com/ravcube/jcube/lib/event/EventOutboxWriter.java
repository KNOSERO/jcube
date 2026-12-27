package com.ravcube.jcube.lib.event;

/** Persists an event for the configured Debezium outbox connector. */
public interface EventOutboxWriter {

    void publish(DomainEvent event, EventSource source);
}
