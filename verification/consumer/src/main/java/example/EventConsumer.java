package example;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.Event;
import com.ravcube.jcube.lib.event.EventListener;
import com.ravcube.jcube.lib.event.EventConfiguration;
import com.ravcube.jcube.lib.event.EventPublisher;
import com.ravcube.jcube.lib.outbox.EventOutboxConfiguration;

final class EventConsumer implements EventListener<EventConsumer.ExampleEvent> {
    @Event(topic = "example")
    record ExampleEvent() implements DomainEvent {}

    static final Class<?> CONFIGURATION = EventConfiguration.class;
    static final Class<?> OUTBOX_CONFIGURATION = EventOutboxConfiguration.class;

    void publish(EventPublisher publisher) { publisher.publish(new ExampleEvent()); }

    @Override
    public void on(ExampleEvent event) {}
}
