package com.ravcube.jcube.idempotency;

import io.github.josipmusa.idempotency.core.IdempotencyStore;
import io.github.josipmusa.idempotency.inmemory.InMemoryIdempotencyStore;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.context.annotation.Bean;

@Configuration(proxyBeanMethods = false)
@ConditionalOnMissingClass("com.ravcube.jcube.cache.CacheStore")
@ConditionalOnClass(name = {
        "io.github.josipmusa.idempotency.core.IdempotencyStore",
        "io.github.josipmusa.idempotency.inmemory.InMemoryIdempotencyStore",
        "io.github.josipmusa.idempotency.springboot.IdempotencyAutoConfiguration"
})
class MemoryConfiguration {

    @Bean
    @ConditionalOnMissingBean(IdempotencyStore.class)
    IdempotencyStore inMemoryIdempotencyStore() {
        return new InMemoryIdempotencyStore();
    }
}
