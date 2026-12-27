package example;

import com.ravcube.jcube.lib.cache.CacheStore;
import com.ravcube.jcube.lib.cache.config.CacheApiConfiguration;
import com.ravcube.jcube.lib.event.EventPublisher;
import com.ravcube.jcube.lib.search.config.SearchApiConfiguration;
import com.ravcube.jcube.lib.security.SecurityConfiguration;

final class Consumer {
    static final Class<?>[] CONFIGURATIONS = {
            CacheApiConfiguration.class, SearchApiConfiguration.class, SecurityConfiguration.class
    };
    private final CacheStore cache;
    private final EventPublisher events;

    Consumer(CacheStore cache, EventPublisher events) {
        this.cache = cache;
        this.events = events;
    }
}
