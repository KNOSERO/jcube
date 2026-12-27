package com.ravcube.jcube.event.listener;

import com.ravcube.jcube.event.domain.SpringRollbackDomainEvent;
import com.ravcube.jcube.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SpringRollbackListener implements EventListener<SpringRollbackDomainEvent> {

    private static final EventInvocationTracker<SpringRollbackDomainEvent, UUID> LEDGER = EventInvocationTracker.of(SpringRollbackDomainEvent::id);

    @Override
    public void on(SpringRollbackDomainEvent event) {
        LEDGER.register(event);
    }

    public static void reset() {
        LEDGER.reset();
    }

    public static int invocations(UUID eventId) {
        return LEDGER.invocations(eventId);
    }
}
