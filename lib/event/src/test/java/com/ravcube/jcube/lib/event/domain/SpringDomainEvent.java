package com.ravcube.jcube.lib.event.domain;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.Event;
import com.ravcube.jcube.lib.event.EventPhase;
import com.ravcube.jcube.lib.event.EventType;

import java.util.UUID;

@Event(topic = "spring.event", type = EventType.DEFAULT, phase = EventPhase.COMMIT)
public record SpringDomainEvent(UUID id, String message) implements DomainEvent {
}
