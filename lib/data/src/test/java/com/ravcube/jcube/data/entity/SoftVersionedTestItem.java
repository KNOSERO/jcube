package com.ravcube.jcube.data.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SoftVersionedTestItem extends SoftVersionedEntity implements EntityClass<UUID> {

    @Id
    private UUID id;

    @Setter
    private String name;

    public SoftVersionedTestItem(UUID id) {
        this.id = id;
    }
}
