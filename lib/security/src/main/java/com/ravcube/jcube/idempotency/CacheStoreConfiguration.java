package com.ravcube.jcube.idempotency;

import com.ravcube.jcube.cache.CacheStore;
import io.github.josipmusa.idempotency.core.IdempotencyStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@AutoConfigureBefore(name = "io.github.josipmusa.idempotency.springboot.IdempotencyAutoConfiguration")
@ConditionalOnClass(name = {
        "com.ravcube.jcube.cache.CacheStore",
        "io.github.josipmusa.idempotency.core.IdempotencyStore",
        "io.github.josipmusa.idempotency.springboot.IdempotencyAutoConfiguration"
})
@ConditionalOnBean(type = "com.ravcube.jcube.cache.CacheStore")
class CacheStoreConfiguration {

    @Bean
    @ConditionalOnMissingBean(IdempotencyStore.class)
    IdempotencyStore cacheStoreIdempotencyStore(
            CacheStore cacheStore,
            @Value("${ravcube.idempotency.key-prefix:idempotency}") String keyPrefix
    ) {
        return new CachedStore(cacheStore, keyPrefix);
    }
}
