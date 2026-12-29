package com.ravcube.jcube.data.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.UUID;

@Getter
@Entity
@Audited
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EnversTestItem implements EntityClass<UUID> {

    @Id
    private UUID id;

    @Setter
    private String name;

    public EnversTestItem(UUID id, String name) {
        this.id = id;
        this.name = name;
    }
}
