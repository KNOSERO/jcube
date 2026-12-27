package com.ravcube.jcube.lib.event;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.support.SendResult;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

class EventConfigurationTest {

    private AnnotationConfigApplicationContext context;
    private EventPublisher publisher;
    private TransactionTemplate transactions;
    private Ledger ledger;

    @BeforeEach
    void start() {
        context = new AnnotationConfigApplicationContext();
        context.getEnvironment().setActiveProfiles("kafka");
        context.register(EventConfiguration.class, TestConfiguration.class);
        context.refresh();
        publisher = context.getBean(EventPublisher.class);
        transactions = context.getBean(TransactionTemplate.class);
        ledger = context.getBean(Ledger.class);
    }

    @AfterEach
    void stop() {
        context.close();
    }

    @Test
    void defaultCommitRunsAfterCommit() {
        LocalCommit event = new LocalCommit();
        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            assertTrue(ledger.received.isEmpty());
        });
        assertEquals(List.of(event, event), ledger.received);
    }

    @Test
    void defaultCommitIsSkippedOnRollback() {
        transactions.executeWithoutResult(status -> {
            publisher.publish(new LocalCommit());
            status.setRollbackOnly();
        });
        assertTrue(ledger.received.isEmpty());
    }

    @Test
    void defaultRollbackRunsOnlyOnRollback() {
        LocalRollback event = new LocalRollback();
        transactions.executeWithoutResult(status -> publisher.publish(event));
        assertTrue(ledger.received.isEmpty());
        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            status.setRollbackOnly();
        });
        assertEquals(List.of(event), ledger.received);
    }

    @Test
    void batchPreservesOrder() {
        LocalCommit first = new LocalCommit();
        LocalCommit second = new LocalCommit();
        transactions.executeWithoutResult(status -> publisher.publish(List.of(first, second)));
        assertEquals(List.of(first, first, second, second), ledger.received);
    }

    @Test
    void publishingWithoutTransactionFails() {
        assertThrows(IllegalStateException.class, () -> publisher.publish(new LocalCommit()));
        assertThrows(IllegalStateException.class, () -> publisher.publish(new OutboxRollback()));
    }

    @Test
    void missingOrBlankAnnotationIsRejected() {
        transactions.executeWithoutResult(status -> {
            assertThrows(IllegalArgumentException.class, () -> publisher.publish(new Unannotated()));
            assertThrows(IllegalArgumentException.class, () -> publisher.publish(new Blank()));
        });
    }

    @Test
    void outboxIsRegisteredInsideTheTransactionWithItsPhase() {
        OutboxRollback event = new OutboxRollback();
        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            assertEquals(List.of(event), ledger.outboxEvents);
            assertEquals(List.of(EventSource.KAFKA_AFTER_ROLLBACK), ledger.sources);
            assertTrue(ledger.outboxTransactionActive);
            status.setRollbackOnly();
        });
    }

    @Test
    void outboxCommitUsesCommitSource() {
        transactions.executeWithoutResult(status -> publisher.publish(new OutboxCommit()));
        assertEquals(List.of(EventSource.KAFKA_AFTER_COMMIT), ledger.sources);
    }

    @Test
    void kafkaSendsAfterCommitAndUsesTheConfiguredTopic() {
        RecordingKafka kafka = context.getBean(RecordingKafka.class);
        transactions.executeWithoutResult(status -> {
            publisher.publish(new KafkaCommit());
            assertTrue(kafka.sent.isEmpty());
        });
        assertEquals(1, kafka.sent.size());
        assertEquals("orders.commit", kafka.sent.getFirst().topic());
        assertEquals("KAFKA_AFTER_COMMIT", new String(kafka.sent.getFirst().headers().lastHeader("source").value(),
                java.nio.charset.StandardCharsets.UTF_8));
    }

    @Test
    void kafkaSendsOnlyAfterRollback() {
        RecordingKafka kafka = context.getBean(RecordingKafka.class);
        transactions.executeWithoutResult(status -> publisher.publish(new KafkaRollback()));
        assertTrue(kafka.sent.isEmpty());
        transactions.executeWithoutResult(status -> {
            publisher.publish(new KafkaRollback());
            status.setRollbackOnly();
        });
        assertEquals("orders.rollback", kafka.sent.getFirst().topic());
    }

    @Test
    void kafkaConsumerDispatchesOnlyTheExpectedType() {
        ConcurrentMessageListenerContainer<String, Object> container = context.getBean(RecordingFactory.class).container;
        assertEquals(Set.of("orders.commit", "outbox.rollback"),
                Set.of(container.getContainerProperties().getTopics()));
        @SuppressWarnings("unchecked")
        MessageListener<String, Object> listener = (MessageListener<String, Object>) container.getContainerProperties().getMessageListener();
        KafkaCommit event = new KafkaCommit();
        listener.onMessage(new ConsumerRecord<>("orders.commit", 0, 0, "", event));
        assertEquals(List.of(event), ledger.received);
        assertThrows(IllegalArgumentException.class,
                () -> listener.onMessage(new ConsumerRecord<>("orders.commit", 0, 1, "", new OutboxRollback())));
    }

    @Test
    void explicitListenerTypeSupportsLambdas() {
        ExplicitEvent event = new ExplicitEvent();
        transactions.executeWithoutResult(status -> publisher.publish(event));
        assertEquals(List.of(event), ledger.received);
    }

    @Test
    void kafkaRequiresItsTemplate() {
        try (AnnotationConfigApplicationContext isolated = new AnnotationConfigApplicationContext(EventConfiguration.class)) {
            EventPublisher isolatedPublisher = isolated.getBean(EventPublisher.class);
            transactions.executeWithoutResult(status -> assertThrows(IllegalStateException.class,
                    () -> isolatedPublisher.publish(new KafkaCommit())));
        }
    }

    @Test
    void conflictingTopicTypesAreRejectedAtStartup() {
        AnnotationConfigApplicationContext isolated = new AnnotationConfigApplicationContext();
        isolated.register(EventConfiguration.class, ConflictingListeners.class);
        try {
            assertThrows(RuntimeException.class, isolated::refresh);
        } finally {
            isolated.close();
        }
    }

    @Test
    void outboxRequiresItsAdapter() {
        try (AnnotationConfigApplicationContext isolated = new AnnotationConfigApplicationContext(EventConfiguration.class)) {
            EventPublisher isolatedPublisher = isolated.getBean(EventPublisher.class);
            transactions.executeWithoutResult(status -> assertThrows(IllegalStateException.class,
                    () -> isolatedPublisher.publish(new OutboxCommit())));
        }
    }

    @Event(topic = "local") record LocalCommit() implements DomainEvent {}
    @Event(topic = "local", phase = EventPhase.ROLLBACK) record LocalRollback() implements DomainEvent {}
    @Event(topic = "orders", type = EventType.KAFKA) record KafkaCommit() implements DomainEvent {}
    @Event(topic = "orders", type = EventType.KAFKA, phase = EventPhase.ROLLBACK)
    record KafkaRollback() implements DomainEvent {}
    @Event(topic = "outbox", type = EventType.OUTBOX) record OutboxCommit() implements DomainEvent {}
    @Event(topic = "outbox", type = EventType.OUTBOX, phase = EventPhase.ROLLBACK)
    record OutboxRollback() implements DomainEvent {}
    @Event(topic = "explicit") record ExplicitEvent() implements DomainEvent {}
    @Event(topic = "dependent") record DependentEvent() implements DomainEvent {}
    record Unannotated() implements DomainEvent {}
    @Event(topic = " ") record Blank() implements DomainEvent {}

    static class Ledger {
        final List<DomainEvent> received = new ArrayList<>();
        final List<DomainEvent> outboxEvents = new ArrayList<>();
        final List<EventSource> sources = new ArrayList<>();
        boolean outboxTransactionActive;
    }

    static class LocalListener implements EventListener<LocalCommit> {
        private final Ledger ledger;
        LocalListener(Ledger ledger) { this.ledger = ledger; }
        public void on(LocalCommit event) { ledger.received.add(event); }
    }

    static class RollbackListener implements EventListener<LocalRollback> {
        private final Ledger ledger;
        RollbackListener(Ledger ledger) { this.ledger = ledger; }
        public void on(LocalRollback event) { ledger.received.add(event); }
    }

    static class KafkaListener implements EventListener<KafkaCommit> {
        private final Ledger ledger;
        KafkaListener(Ledger ledger) { this.ledger = ledger; }
        public void on(KafkaCommit event) { ledger.received.add(event); }
    }

    static class OutboxListener implements EventListener<OutboxRollback> {
        private final Ledger ledger;
        OutboxListener(Ledger ledger) { this.ledger = ledger; }
        public void on(OutboxRollback event) { ledger.received.add(event); }
    }

    static class RecordingKafka extends KafkaTemplate<String, DomainEvent> {
        final List<ProducerRecord<String, DomainEvent>> sent = new ArrayList<>();
        RecordingKafka() { super(new DefaultKafkaProducerFactory<>(Map.of("bootstrap.servers", "localhost:9092"))); }
        @Override
        public CompletableFuture<SendResult<String, DomainEvent>> send(ProducerRecord<String, DomainEvent> record) {
            sent.add(record);
            return CompletableFuture.completedFuture(null);
        }
    }

    static class RecordingFactory extends ConcurrentKafkaListenerContainerFactory<String, Object> {
        ConcurrentMessageListenerContainer<String, Object> container;
        RecordingFactory() {
            setConsumerFactory(new DefaultKafkaConsumerFactory<>(
                    Map.of(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092")));
            setAutoStartup(false);
        }
        @Override
        public ConcurrentMessageListenerContainer<String, Object> createContainer(String... topics) {
            container = super.createContainer(topics);
            return container;
        }
    }

    static class DependentListener implements EventListener<DependentEvent> {
        private final EventPublisher publisher;
        DependentListener(EventPublisher publisher) { this.publisher = publisher; }
        public void on(DependentEvent event) {}
    }

    @Event(topic = "orders", type = EventType.OUTBOX)
    record ConflictingEvent() implements DomainEvent {}

    @Configuration(proxyBeanMethods = false)
    static class ConflictingListeners {
        @Bean EventListener<KafkaCommit> first() {
            return EventListener.of(KafkaCommit.class, event -> {});
        }
        @Bean EventListener<ConflictingEvent> second() {
            return EventListener.of(ConflictingEvent.class, event -> {});
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class TestConfiguration {
        @Bean Ledger ledger() { return new Ledger(); }
        @Bean DependentListener dependent(EventPublisher publisher) { return new DependentListener(publisher); }
        @Bean EventListener<ExplicitEvent> explicit(Ledger ledger) {
            return EventListener.of(ExplicitEvent.class, ledger.received::add);
        }
        @Bean LocalListener first(Ledger ledger) { return new LocalListener(ledger); }
        @Bean LocalListener second(Ledger ledger) { return new LocalListener(ledger); }
        @Bean RollbackListener rollback(Ledger ledger) { return new RollbackListener(ledger); }
        @Bean KafkaListener kafkaListener(Ledger ledger) { return new KafkaListener(ledger); }
        @Bean OutboxListener outboxListener(Ledger ledger) { return new OutboxListener(ledger); }
        @Bean RecordingKafka kafka() { return new RecordingKafka(); }
        @Bean RecordingFactory factory() { return new RecordingFactory(); }
        @Bean EventOutboxWriter outbox(Ledger ledger) {
            return (event, source) -> {
                ledger.outboxEvents.add(event);
                ledger.sources.add(source);
                ledger.outboxTransactionActive = TransactionSynchronizationManager.isActualTransactionActive();
            };
        }
        @Bean TransactionTemplate transactions() {
            return new TransactionTemplate(new AbstractPlatformTransactionManager() {
                protected Object doGetTransaction() { return new Object(); }
                protected void doBegin(Object transaction, TransactionDefinition definition) {}
                protected void doCommit(DefaultTransactionStatus status) {}
                protected void doRollback(DefaultTransactionStatus status) {}
            });
        }
    }
}
