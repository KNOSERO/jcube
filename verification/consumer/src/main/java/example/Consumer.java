package example;

import com.ravcube.jcube.cache.CacheStore;
import com.ravcube.jcube.cache.config.CacheApiConfiguration;
import com.ravcube.jcube.event.EventPublisher;
import com.ravcube.jcube.search.config.SearchConfiguration;
import com.ravcube.jcube.security.SecurityConfiguration;

final class Consumer {
    static final Class<?>[] CONFIGURATIONS = {
            CacheApiConfiguration.class, SearchConfiguration.class, SecurityConfiguration.class
    };
    private final CacheStore cache;
    private final EventPublisher events;

    Consumer(CacheStore cache, EventPublisher events) {
        this.cache = cache;
        this.events = events;
    }
}
