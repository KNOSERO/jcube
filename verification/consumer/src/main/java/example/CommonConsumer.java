package example;

import com.ravcube.jcube.event.EventOutboxWriter;
import com.ravcube.jcube.logger.LoggerFactory;
import com.ravcube.jcube.pubsub.Publisher;
import com.ravcube.jcube.search.query.PageResult;
import com.ravcube.jcube.security.SecurityContext;
import com.ravcube.jcube.stream.Refresh;

final class CommonConsumer {
    static final Class<?>[] CONTRACTS = {
            EventOutboxWriter.class, LoggerFactory.class, Publisher.class,
            PageResult.class, SecurityContext.class, Refresh.class
    };
}
