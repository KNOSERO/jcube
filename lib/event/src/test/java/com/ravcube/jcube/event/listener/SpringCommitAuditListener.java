package com.ravcube.jcube.event.listener;

import com.ravcube.jcube.event.domain.SpringDomainEvent;
import com.ravcube.jcube.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SpringCommitAuditListener implements EventListener<SpringDomainEvent> {

    private static final EventInvocationTracker<SpringDomainEvent, UUID> LEDGER = EventInvocationTracker.of(SpringDomainEvent::id);

    @Override
    public void on(SpringDomainEvent event) {
        LEDGER.register(event);
    }

    public static void reset() {
        LEDGER.reset();
    }

    public static int invocations(UUID eventId) {
        return LEDGER.invocations(eventId);
    }
}
