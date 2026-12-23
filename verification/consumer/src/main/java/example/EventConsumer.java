package example;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.publisher.DefaultCommitPublisher;

final class EventConsumer extends DefaultCommitPublisher<DomainEvent> {
}
