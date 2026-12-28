package com.ravcube.jcube.data.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
public class VersionedTestItem extends VersionedEntity {

    @Id
    private UUID id;

    @Setter
    private String name;

    protected VersionedTestItem() {}

    public VersionedTestItem(UUID id) {
        this.id = id;
    }
}
