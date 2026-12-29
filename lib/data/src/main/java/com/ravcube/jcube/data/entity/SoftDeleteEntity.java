package com.ravcube.jcube.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.envers.NotAudited;

import java.time.Instant;

@Getter
@MappedSuperclass
@SoftDelete(columnName = "soft_deleted")
public abstract class SoftDeleteEntity extends BaseEntity {

    @NotAudited
    @Column(name = "soft_deleted", insertable = false, updatable = false)
    private boolean softDeleted;

    private Instant deletedAt;
    private String deletedBy;
}
