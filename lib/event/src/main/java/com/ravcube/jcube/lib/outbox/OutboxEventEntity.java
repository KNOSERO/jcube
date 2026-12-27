package com.ravcube.jcube.lib.outbox;

import com.ravcube.jcube.lib.data.entity.EntityClass;
import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "ravcube_event_outbox", schema = "ravcube_outbox_schema")
class OutboxEventEntity implements EntityClass<UUID> {

    @Id
    @Getter
    @Setter
    private UUID id;

    @Column(name = "aggregatetype", nullable = false)
    private String aggregateType;

    @Column(name = "aggregateid", nullable = false)
    private String aggregateId;

    @Column(nullable = false)
    private String type;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(nullable = false, length = 32)
    private String source;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    OutboxEventEntity(UUID id, String topic, String key, String type, String payload, String source) {
        this.id = id;
        this.aggregateType = topic;
        this.aggregateId = key;
        this.type = type;
        this.payload = payload;
        this.source = source;
        this.createdAt = Instant.now();
    }

}
