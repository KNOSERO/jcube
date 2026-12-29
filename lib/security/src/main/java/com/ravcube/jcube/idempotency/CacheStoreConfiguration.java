package com.ravcube.jcube.idempotency;

import com.ravcube.jcube.cache.CacheStore;
import io.github.josipmusa.idempotency.core.IdempotencyStore;
import io.github.josipmusa.idempotency.inmemory.InMemoryIdempotencyStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(name = {
        "com.ravcube.jcube.cache.CacheStore",
        "io.github.josipmusa.idempotency.core.IdempotencyStore",
        "io.github.josipmusa.idempotency.inmemory.InMemoryIdempotencyStore",
        "io.github.josipmusa.idempotency.springboot.IdempotencyAutoConfiguration"
})
class CacheStoreConfiguration {

    @Bean
    @ConditionalOnMissingBean(IdempotencyStore.class)
    IdempotencyStore idempotencyStore(
            ObjectProvider<CacheStore> cacheStores,
            @Value("${ravcube.idempotency.key-prefix:idempotency}") String keyPrefix
    ) {
        CacheStore cacheStore = cacheStores.getIfAvailable();
        return cacheStore == null ? new InMemoryIdempotencyStore() : new CachedStore(cacheStore, keyPrefix);
    }
}
