package com.ravcube.jcube.outbox;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(name = {
        "com.ravcube.jcube.data.config.BlazeConfig",
        "com.ravcube.jcube.logger.LoggerFactory",
        "org.springframework.data.jpa.repository.JpaRepository",
        "com.fasterxml.jackson.databind.ObjectMapper"
})
@ConditionalOnProperty(prefix = "ravcube.event.outbox.connect", name = "url")
@Import(EventOutboxConfiguration.class)
public class OutboxEnabledConfiguration {}
