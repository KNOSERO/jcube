package com.ravcube.jcube.data.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SoftDeleteTestItem extends SoftDeleteEntity implements EntityClass<UUID> {

    @Id
    private UUID id;

    public SoftDeleteTestItem(UUID id) {
        this.id = id;
    }
}
