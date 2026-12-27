package com.ravcube.jcube.lib.stream;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravcube.jcube.lib.logger.Logger;
import com.ravcube.jcube.lib.logger.LoggerFactory;
import com.ravcube.jcube.lib.pubsub.MessageHandler;
import com.ravcube.jcube.lib.pubsub.Publisher;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.util.Objects;

@Component
final class RefreshAdapter implements RefreshNotifier, MessageHandler {

    private static final String CHANNEL_PREFIX = "ravcube:stream:refresh:";

    private final String channel;
    private final Publisher publisher;
    private final ObjectMapper objectMapper;
    private final StreamRegistry registry;
    private final Logger logger;

    RefreshAdapter(
            @Value("${ravcube.stream.pubsub.service-name:${spring.application.name:application}}") String serviceName,
            Publisher publisher,
            ObjectProvider<ObjectMapper> objectMapper,
            StreamRegistry registry,
            LoggerFactory loggerFactory
    ) {
        if (serviceName == null || serviceName.isBlank()) {
            throw new IllegalArgumentException("service-name must not be blank");
        }
        this.channel = CHANNEL_PREFIX + serviceName;
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
        this.objectMapper = objectMapper.getIfAvailable(ObjectMapper::new);
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
        this.logger = Objects.requireNonNull(loggerFactory, "loggerFactory must not be null")
                .getLogger(getClass());
    }

    @Override
    public void publish(Refresh message) {
        Objects.requireNonNull(message, "message must not be null");
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("Refresh message must be published inside an active transaction");
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                publishToRedis(message);
            }
        });
    }

    @Override
    public String channel() {
        return channel;
    }

    @Override
    public void onMessage(String payload) {
        try {
            registry.publish(objectMapper.readValue(payload, Refresh.class));
        } catch (IOException | RuntimeException exception) {
            logger.error("Failed to process Stream refresh message", exception);
        }
    }

    private void publishToRedis(Refresh message) {
        try {
            publisher.publish(channel, objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException | RuntimeException exception) {
            logger.error("Pub/Sub publish failed for Stream channel {}", exception, channel);
        }
    }
}
