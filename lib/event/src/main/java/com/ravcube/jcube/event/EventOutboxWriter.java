package com.ravcube.jcube.event;

/** Persists an event for the configured Debezium outbox connector. */
public interface EventOutboxWriter {

    void publish(DomainEvent event, EventSource source);
}
