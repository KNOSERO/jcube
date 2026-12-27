package com.ravcube.jcube.lib.event.domain;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.Event;
import com.ravcube.jcube.lib.event.EventPhase;
import com.ravcube.jcube.lib.event.EventType;

import java.util.UUID;

@Event(topic = "kafka.event", type = EventType.OUTBOX, phase = EventPhase.ROLLBACK)
public record OutboxRollbackDomainEvent(UUID id, String message) implements DomainEvent {
}
