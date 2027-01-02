package com.ravcube.jcube.security;

import com.ravcube.jcube.idempotency.IdempotencyConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration(afterName = "com.ravcube.jcube.cache.config.CacheAutoConfiguration", beforeName = {
        "org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration",
        "org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration",
        "io.github.josipmusa.idempotency.springboot.IdempotencyAutoConfiguration"
})
@Import({SecurityContextConfiguration.class, SecurityWebConfiguration.class, IdempotencyConfiguration.class})
class SecurityAutoConfiguration {}
