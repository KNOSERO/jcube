package com.ravcube.jcube.lib.event.domain;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.Event;
import com.ravcube.jcube.lib.event.EventPhase;
import com.ravcube.jcube.lib.event.EventType;

import java.util.UUID;

@Event(topic = "spring.event.rollback", type = EventType.DEFAULT, phase = EventPhase.ROLLBACK)
public record SpringRollbackDomainEvent(UUID id, String message) implements DomainEvent {
}
