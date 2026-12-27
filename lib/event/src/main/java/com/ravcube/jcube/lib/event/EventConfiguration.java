package com.ravcube.jcube.lib.event;

import com.ravcube.jcube.lib.logger.Logger;
import com.ravcube.jcube.lib.logger.LoggerFactory;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ResolvableType;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.function.SingletonSupplier;

@Configuration(proxyBeanMethods = false)
public class EventConfiguration {
    @Bean
    public EventPublisher eventPublisher(
            ObjectProvider<EventListener<?>> listeners,
            ObjectProvider<EventOutboxWriter> outbox,
            ObjectProvider<KafkaTemplate<?, ?>> kafka,
            ObjectProvider<LoggerFactory> loggers) {
        return new EventRuntime(listeners, outbox, kafka, loggers);
    }

    @Bean
    @Profile("kafka")
    public SmartLifecycle eventKafkaConsumer(
            @Qualifier("eventPublisher") EventPublisher publisher,
            ObjectProvider<KafkaListenerContainerFactory<?>> factories) {
        return new KafkaConsumer((EventRuntime) publisher, factories);
    }

    private static final class KafkaConsumer implements SmartLifecycle, SmartInitializingSingleton, DisposableBean {
        private final EventRuntime runtime;
        private final ObjectProvider<KafkaListenerContainerFactory<?>> factories;
        private volatile MessageListenerContainer container;

        private KafkaConsumer(EventRuntime runtime, ObjectProvider<KafkaListenerContainerFactory<?>> factories) {
            this.runtime = runtime;
            this.factories = factories;
        }

        @Override
        public void afterSingletonsInstantiated() {
            Set<String> topics = runtime.getTopics();
            if (topics.isEmpty()) return;
            KafkaListenerContainerFactory<?> factory = factories.getIfAvailable();
            if (factory == null) throw new IllegalStateException("Kafka listener container factory is required");
            MessageListenerContainer listener = factory.createContainer(topics.toArray(String[]::new));
            listener.getContainerProperties().setMessageListener(
                    (MessageListener<String, Object>) record -> runtime.receive(record.topic(), record.value()));
            container = listener;
        }

        @Override
        public boolean isAutoStartup() {
            return container == null || container.isAutoStartup();
        }

        @Override
        public void start() {
            if (container != null) container.start();
        }

        @Override
        public void stop() {
            if (container != null) container.stop();
        }

        @Override
        public void destroy() {
            stop();
            if (container != null) container.destroy();
        }

        @Override
        public boolean isRunning() {
            return container != null && container.isRunning();
        }
    }

    private static final class EventRuntime implements EventPublisher, SmartInitializingSingleton {
        private final ObjectProvider<EventListener<?>> beans;
        private final EventFactory factory;
        private final SingletonSupplier<EventRoutes> routes = SingletonSupplier.of(this::createRoutes);

        EventRuntime(ObjectProvider<EventListener<?>> beans, ObjectProvider<EventOutboxWriter> outbox,
                     ObjectProvider<KafkaTemplate<?, ?>> kafka, ObjectProvider<LoggerFactory> loggers) {
            this.beans = beans;
            this.factory = new EventFactory(outbox, kafka, loggers);
        }

        @Override
        public void afterSingletonsInstantiated() {
            routes.obtain();
        }

        Set<String> getTopics() {
            return routes.obtain().getTopics();
        }

        @Override
        public void publish(DomainEvent event) {
            routes.obtain();
            factory.publish(event, EventDefinition.of(event.getClass()), () -> routes.obtain().dispatch(event));
        }

        @Override
        public void publish(List<? extends DomainEvent> events) {
            events.forEach(this::publish);
        }

        void receive(String topic, Object payload) {
            EventRoutes current = routes.obtain();
            current.dispatch(current.accept(topic, payload));
        }

        private EventRoutes createRoutes() {
            EventRoutes result = new EventRoutes();
            for (EventListener<?> listener : beans.orderedStream().toList()) {
                result.register(resolveEventType(listener), listener);
            }
            return result;
        }

        private Class<? extends DomainEvent> resolveEventType(EventListener<?> listener) {
            Class<?> type = listener.eventType();
            if (type == null) {
                type = ResolvableType.forClass(AopUtils.getTargetClass(listener))
                        .as(EventListener.class).getGeneric(0).resolve();
            }
            if (type == null || !DomainEvent.class.isAssignableFrom(type) || type == DomainEvent.class) {
                throw new IllegalArgumentException("Cannot resolve event type for " + listener.getClass().getName());
            }
            return type.asSubclass(DomainEvent.class);
        }

        private static final class EventFactory {
            private final ObjectProvider<EventOutboxWriter> outbox;
            private final ObjectProvider<KafkaTemplate<?, ?>> kafka;
            private final ObjectProvider<LoggerFactory> loggers;

            private EventFactory(ObjectProvider<EventOutboxWriter> outbox,
                                 ObjectProvider<KafkaTemplate<?, ?>> kafka, ObjectProvider<LoggerFactory> loggers) {
                this.outbox = outbox;
                this.kafka = kafka;
                this.loggers = loggers;
            }

            private void publish(DomainEvent event, EventDefinition definition, Runnable dispatch) {
                if (!TransactionSynchronizationManager.isActualTransactionActive()
                        || !TransactionSynchronizationManager.isSynchronizationActive()) {
                    throw new IllegalStateException("Event publication requires an active transaction");
                }
                EventPhase phase = definition.getPhase();
                definition.getType().dispatch(
                        () -> afterCompletion(phase, dispatch),
                        () -> publishKafka(event, definition),
                        () -> publishOutbox(event, phase));
            }

            private void publishKafka(DomainEvent event, EventDefinition definition) {
                KafkaTemplate<?, ?> template = kafka.getIfAvailable();
                if (template == null) throw new IllegalStateException("KafkaTemplate is required for KAFKA events");
                afterCompletion(definition.getPhase(), () -> sendKafka(template, event, definition));
            }

            private void publishOutbox(DomainEvent event, EventPhase phase) {
                EventOutboxWriter writer = outbox.getIfAvailable();
                if (writer == null) throw new IllegalStateException("Import EventOutboxConfiguration for OUTBOX events");
                writer.publish(event, EventSource.forPhase(phase));
            }

            @SuppressWarnings("unchecked")
            private void sendKafka(KafkaTemplate<?, ?> template, DomainEvent event, EventDefinition definition) {
                ProducerRecord<String, DomainEvent> record = kafkaRecord(event, definition);
                Logger logger = logger();
                ((KafkaTemplate<String, DomainEvent>) template).send(record).whenComplete((result, failure) -> {
                    if (failure != null) logger.error("Kafka event publication failed for topic {}", failure, record.topic());
                });
            }

            private static ProducerRecord<String, DomainEvent> kafkaRecord(DomainEvent event, EventDefinition definition) {
                EventSource source = EventSource.forPhase(definition.getPhase());
                ProducerRecord<String, DomainEvent> record = new ProducerRecord<>(
                        source.formatTopic(definition.getTopic()), Objects.requireNonNull(event.getKey()), event);
                record.headers().add("source", source.name().getBytes(StandardCharsets.UTF_8));
                return record;
            }

            private Logger logger() {
                LoggerFactory factory = loggers.getIfAvailable();
                return factory == null ? Logger.noop() : factory.getLogger(EventConfiguration.class);
            }

            private void afterCompletion(EventPhase phase, Runnable action) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (phase.matches(status)) action.run();
                    }
                });
            }
        }
    }
}
