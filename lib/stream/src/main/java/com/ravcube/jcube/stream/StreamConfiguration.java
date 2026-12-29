package com.ravcube.jcube.stream;

import com.ravcube.jcube.pubsub.PubSubConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("stream & redis")
@ConditionalOnClass(name = {
        "org.springframework.data.redis.core.StringRedisTemplate",
        "org.springframework.web.servlet.mvc.method.annotation.SseEmitter",
        "com.ravcube.jcube.logger.LoggerFactory",
        "com.fasterxml.jackson.databind.ObjectMapper"
})
@Import(PubSubConfiguration.class)
@ComponentScan(basePackages = "com.ravcube.jcube.stream")
public class StreamConfiguration {
}
