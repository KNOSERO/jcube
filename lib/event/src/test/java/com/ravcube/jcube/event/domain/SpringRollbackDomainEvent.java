package com.ravcube.jcube.event.domain;

import com.ravcube.jcube.event.DomainEvent;
import com.ravcube.jcube.event.Event;
import com.ravcube.jcube.event.EventPhase;
import com.ravcube.jcube.event.EventType;

import java.util.UUID;

@Event(topic = "spring.event.rollback", type = EventType.DEFAULT, phase = EventPhase.ROLLBACK)
public record SpringRollbackDomainEvent(UUID id, String message) implements DomainEvent {
}
