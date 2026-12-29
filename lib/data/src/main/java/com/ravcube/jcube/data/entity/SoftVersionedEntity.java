package com.ravcube.jcube.data.entity;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;

@Getter
@MappedSuperclass
public abstract class SoftVersionedEntity extends SoftDeleteEntity {

    @Version
    private Long version;
}
