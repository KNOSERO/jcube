package example;

import com.ravcube.jcube.lib.event.EventOutboxWriter;
import com.ravcube.jcube.lib.logger.LoggerFactory;
import com.ravcube.jcube.lib.pubsub.Publisher;
import com.ravcube.jcube.lib.search.query.SearchPage;
import com.ravcube.jcube.lib.security.SecurityContext;
import com.ravcube.jcube.lib.stream.Refresh;

final class CommonConsumer {
    static final Class<?>[] CONTRACTS = {
            EventOutboxWriter.class, LoggerFactory.class, Publisher.class,
            SearchPage.class, SecurityContext.class, Refresh.class
    };
}
