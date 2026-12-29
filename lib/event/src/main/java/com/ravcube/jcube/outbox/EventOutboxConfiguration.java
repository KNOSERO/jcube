package com.ravcube.jcube.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravcube.jcube.logger.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@EnableConfigurationProperties(OutboxConnectProperties.class)
@AutoConfigurationPackage(basePackageClasses = OutboxEventRepository.class)
@Import(OutboxJpaConfiguration.class)
public class EventOutboxConfiguration {

    @Bean
    OutboxConnectorRegistrar outboxConnectorRegistrar(
            OutboxConnectProperties properties,
            ObjectMapper json,
            LoggerFactory loggerFactory,
            Environment environment
    ) {
        return new OutboxConnectorRegistrar(properties, json, loggerFactory.getLogger(OutboxConnectorRegistrar.class),
                OutboxTables.from(environment));
    }

    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    ObjectMapper outboxObjectMapper() {
        return new ObjectMapper();
    }

    @Bean
    JpaEventOutboxWriter eventOutboxWriter(
            OutboxEventRepository outboxEvents,
            OutboxAttemptRepository attempts,
            ObjectMapper objectMapper,
            PlatformTransactionManager transactionManager,
            @Value("${ravcube.event.outbox.trusted-event-packages}") String trustedPackages,
            @Value("${ravcube.event.outbox.recovery-stale-after-seconds:120}") long staleAfterSeconds,
            LoggerFactory loggerFactory
    ) {
        return new JpaEventOutboxWriter(outboxEvents, attempts, objectMapper, transactionManager, trustedPackages, staleAfterSeconds,
                loggerFactory.getLogger(JpaEventOutboxWriter.class));
    }

}
