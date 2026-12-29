package com.ravcube.jcube.data.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BaseTestItem extends BaseEntity implements EntityClass<UUID> {

    @Id
    private UUID id;

    @Override
    public UUID getId() {
        return id;
    }

    public BaseTestItem(UUID id) {
        this.id = id;
    }
}
