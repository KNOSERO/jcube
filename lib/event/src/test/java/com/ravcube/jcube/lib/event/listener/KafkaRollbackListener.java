package com.ravcube.jcube.lib.event.listener;

import com.ravcube.jcube.lib.event.domain.KafkaRollbackDomainEvent;
import com.ravcube.jcube.lib.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
public class KafkaRollbackListener implements EventListener<KafkaRollbackDomainEvent> {

    private static final EventInvocationTracker<KafkaRollbackDomainEvent, UUID> LEDGER = EventInvocationTracker.of(KafkaRollbackDomainEvent::id);

    @Override
    public void on(KafkaRollbackDomainEvent event) {
        LEDGER.register(event);
    }

    public static void reset() {
        LEDGER.reset();
    }

    public static int invocations(UUID eventId) {
        return LEDGER.invocations(eventId, Duration.ofSeconds(5));
    }
}
