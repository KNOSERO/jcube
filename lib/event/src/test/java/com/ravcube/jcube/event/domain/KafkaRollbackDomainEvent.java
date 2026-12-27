package com.ravcube.jcube.event.domain;

import com.ravcube.jcube.event.DomainEvent;
import com.ravcube.jcube.event.Event;
import com.ravcube.jcube.event.EventPhase;
import com.ravcube.jcube.event.EventType;

import java.util.UUID;

@Event(topic = "kafka.event", type = EventType.KAFKA, phase = EventPhase.ROLLBACK)
public record KafkaRollbackDomainEvent(UUID id, String message) implements DomainEvent {
}
