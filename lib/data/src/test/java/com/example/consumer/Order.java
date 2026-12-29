package com.example.consumer;

import com.ravcube.jcube.data.entity.EntityClass;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "consumer_order")
public class Order implements EntityClass<UUID> {
    @Id
    private UUID id;
    private String name;

    protected Order() {
    }

    public Order(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
