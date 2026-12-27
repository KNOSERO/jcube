package com.ravcube.jcube.lib.outbox;

import com.ravcube.jcube.lib.data.entity.EntityClass;
import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "ravcube_event_outbox_attempt", schema = "ravcube_outbox_schema", indexes =
        @Index(columnList = "status, created_at"))
class OutboxAttemptEntity implements EntityClass<UUID> {

    @Id
    @Getter
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "rollback_topic", nullable = false)
    @Getter(AccessLevel.PACKAGE)
    private String topic;

    @Column(name = "rollback_key", nullable = false)
    @Getter(AccessLevel.PACKAGE)
    private String key;

    @Column(name = "rollback_type", nullable = false)
    @Getter(AccessLevel.PACKAGE)
    private String type;

    @Column(name = "rollback_payload", nullable = false, columnDefinition = "text")
    @Getter(AccessLevel.PACKAGE)
    private String payload;

    OutboxAttemptEntity(UUID id, String topic, String key, String type, String payload) {
        this.id = id;
        this.status = Status.PENDING;
        this.createdAt = Instant.now();
        this.topic = topic;
        this.key = key;
        this.type = type;
        this.payload = payload;
    }

    boolean isPending() {
        return status == Status.PENDING;
    }

    void commit() {
        finish(Status.COMMITTED);
    }

    void rollback() {
        finish(Status.ROLLED_BACK);
    }

    void abort() {
        finish(Status.ABORTED);
    }

    private void finish(Status result) {
        if (!isPending()) {
            throw new IllegalStateException("Outbox attempt is no longer pending: " + id);
        }
        status = result;
    }

    @Override
    public void setId(UUID id) { this.id = id; }

    enum Status { PENDING, COMMITTED, ROLLED_BACK, ABORTED }
}
