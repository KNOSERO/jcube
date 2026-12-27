package com.ravcube.jcube.cache;

import com.ravcube.jcube.cache.config.CacheApiConfiguration;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootConfiguration
@EnableAutoConfiguration
@Import(CacheApiConfiguration.class)
class TestApplication {
}
