package com.ravcube.jcube.lib.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.EventOutboxWriter;
import com.ravcube.jcube.lib.event.EventPhase;
import com.ravcube.jcube.lib.event.EventSource;
import com.ravcube.jcube.lib.logger.Logger;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

final class JpaEventOutboxWriter implements EventOutboxWriter {

    private final OutboxEventRepository outboxEvents;
    private final OutboxAttemptRepository attempts;
    private final ObjectMapper objectMapper;
    private final Logger logger;
    private final TrustedEventPackages trustedPackages;
    private final TransactionTemplate independentTransaction;
    private final long staleAfterSeconds;

    JpaEventOutboxWriter(OutboxEventRepository outboxEvents, OutboxAttemptRepository attempts,
                         ObjectMapper objectMapper, PlatformTransactionManager transactionManager,
                         String trustedPackages, long staleAfterSeconds, Logger logger) {
        this.outboxEvents = Objects.requireNonNull(outboxEvents);
        this.attempts = Objects.requireNonNull(attempts);
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.logger = Objects.requireNonNull(logger);
        this.trustedPackages = new TrustedEventPackages(trustedPackages);
        this.staleAfterSeconds = staleAfterSeconds;
        independentTransaction = new TransactionTemplate(transactionManager);
        independentTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void publish(DomainEvent event, EventSource source) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("Kafka outbox publishers require an active transaction");
        }
        if (source == null || !source.isKafka()) {
            throw new IllegalArgumentException("Unsupported outbox event source: " + source);
        }
        OutboxMessage message = serialize(event, source);
        if (source.phase() == EventPhase.ROLLBACK) {
            registerRollback(message);
        } else {
            saveOutbox(UUID.randomUUID(), message);
        }
    }

    @Scheduled(fixedDelayString = "${ravcube.event.outbox.recovery-interval-ms:30000}")
    void recoverAbandoned() {
        independentTransaction.executeWithoutResult(status -> {
            Instant cutoff = Instant.now().minusSeconds(staleAfterSeconds);
            attempts.findTop100ByStatusAndCreatedAtBeforeOrderByCreatedAtAsc(
                    OutboxAttemptEntity.Status.PENDING, cutoff, PageRequest.of(0, 100)).forEach(attempt -> {
                attempt.abort();
                saveRollback(attempt);
            });
        });
    }

    private void registerRollback(OutboxMessage event) {
        UUID id = UUID.randomUUID();
        independentTransaction.executeWithoutResult(status -> attempts.saveAndFlush(
                new OutboxAttemptEntity(id, event.getTopic(), event.getKey(), event.getType(), event.getPayload())));
        lockAttempt(id);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void beforeCommit(boolean readOnly) {
                lockAttempt(id).commit();
            }

            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    completeRollback(id);
                }
            }
        });
    }

    private OutboxAttemptEntity lockAttempt(UUID id) {
        return attempts.findLockedById(id)
                .orElseThrow(() -> new IllegalStateException("Outbox attempt disappeared: " + id));
    }

    private void completeRollback(UUID id) {
        try {
            independentTransaction.executeWithoutResult(status -> attempts.findLockedById(id).ifPresent(attempt -> {
                if (attempt.isPending()) {
                    attempt.rollback();
                    saveRollback(attempt);
                }
            }));
        } catch (RuntimeException failure) {
            logger.error("Failed to persist rollback event {}; recovery will retry", failure, id);
        }
    }

    private void saveRollback(OutboxAttemptEntity attempt) {
        saveOutbox(attempt.getId(), OutboxMessage.rollback(attempt.getTopic(), attempt.getKey(),
                attempt.getType(), attempt.getPayload()));
    }

    private void saveOutbox(UUID id, OutboxMessage event) {
        outboxEvents.save(new OutboxEventEntity(id, event.getTopic(), event.getKey(), event.getType(),
                event.getPayload(), event.getSource().name()));
    }

    private OutboxMessage serialize(DomainEvent event, EventSource source) {
        DomainEvent payload = Objects.requireNonNull(event, "event must not be null");
        trustedPackages.requireTrusted(payload.getClass());
        try {
            return OutboxMessage.create(payload, source, objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Cannot serialize outbox event " + payload.getClass().getName(), exception);
        }
    }

}
