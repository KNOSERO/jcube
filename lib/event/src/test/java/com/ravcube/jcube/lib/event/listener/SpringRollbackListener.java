package com.ravcube.jcube.lib.event.listener;

import com.ravcube.jcube.lib.event.domain.SpringRollbackDomainEvent;
import com.ravcube.jcube.lib.event.EventListener;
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
