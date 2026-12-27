package com.ravcube.jcube.event.domain;

import com.ravcube.jcube.event.DomainEvent;
import com.ravcube.jcube.event.Event;
import com.ravcube.jcube.event.EventPhase;
import com.ravcube.jcube.event.EventType;

import java.util.UUID;

@Event(topic = "outbox.event", type = EventType.OUTBOX, phase = EventPhase.ROLLBACK)
public record OutboxRollbackDomainEvent(UUID id, String message) implements DomainEvent {
}
