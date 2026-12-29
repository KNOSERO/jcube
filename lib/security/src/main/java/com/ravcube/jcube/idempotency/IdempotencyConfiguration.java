package com.ravcube.jcube.idempotency;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import({CacheStoreConfiguration.class, MemoryConfiguration.class})
public class IdempotencyConfiguration {}
