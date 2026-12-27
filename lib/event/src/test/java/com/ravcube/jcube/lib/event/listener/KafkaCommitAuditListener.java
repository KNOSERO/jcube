package com.ravcube.jcube.lib.event.listener;

import com.ravcube.jcube.lib.event.domain.KafkaDomainEvent;

import com.ravcube.jcube.lib.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
public class KafkaCommitAuditListener implements EventListener<KafkaDomainEvent> {

    private static final EventInvocationTracker<KafkaDomainEvent, UUID> LEDGER = EventInvocationTracker.of(KafkaDomainEvent::id);

    @Override
    public void on(KafkaDomainEvent event) {
        LEDGER.register(event);
    }

    public static void reset() {
        LEDGER.reset();
    }

    public static int invocations(UUID eventId) {
        return LEDGER.invocations(eventId, Duration.ofSeconds(5));
    }
}
