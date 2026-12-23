package example;

import com.ravcube.jcube.lib.event.outbox.EventOutboxWriter;
import com.ravcube.jcube.lib.logger.LoggerFactory;
import com.ravcube.jcube.lib.pubsub.PubSubPublisher;
import com.ravcube.jcube.lib.search.query.SearchPage;
import com.ravcube.jcube.lib.security.SecurityContext;
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshMessage;

final class CommonConsumer {
    static final Class<?>[] CONTRACTS = {
            EventOutboxWriter.class, LoggerFactory.class, PubSubPublisher.class,
            SearchPage.class, SecurityContext.class, RefreshMessage.class
    };
}
