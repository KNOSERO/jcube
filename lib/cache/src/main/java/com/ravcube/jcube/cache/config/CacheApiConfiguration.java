package com.ravcube.jcube.cache.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import({DefaultConfigCache.class, RedisConfigCache.class})
public class CacheApiConfiguration {
}
