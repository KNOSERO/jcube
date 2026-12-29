package com.ravcube.jcube.idempotency;

import io.github.josipmusa.idempotency.core.IdempotencyStore;
import io.github.josipmusa.idempotency.inmemory.InMemoryIdempotencyStore;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@AutoConfigureAfter(CacheStoreConfiguration.class)
@AutoConfigureBefore(name = "io.github.josipmusa.idempotency.springboot.IdempotencyAutoConfiguration")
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
