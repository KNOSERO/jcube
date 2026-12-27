package com.ravcube.jcube.lib.event;

import java.util.List;

public interface EventPublisher {

    void publish(DomainEvent event);

    void publish(List<? extends DomainEvent> events);
}
