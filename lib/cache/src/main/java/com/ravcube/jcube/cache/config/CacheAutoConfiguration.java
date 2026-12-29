package com.ravcube.jcube.cache.config;

import com.ravcube.jcube.cache.CacheStore;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@ConditionalOnMissingBean(CacheStore.class)
@Import(CacheApiConfiguration.class)
class CacheAutoConfiguration {}
