package com.ravcube.jcube.data.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.UUID;

@Getter
@Entity
@Audited
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditedVersionedTestItem extends VersionedEntity implements EntityClass<UUID> {
    @Id
    private UUID id;

    @Setter
    private String name;

    @Setter
    @NotAudited
    private String internalNote;

    public AuditedVersionedTestItem(UUID id) {
        this.id = id;
    }
}
