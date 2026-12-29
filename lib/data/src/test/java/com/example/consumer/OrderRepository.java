package com.example.consumer;

import com.ravcube.jcube.data.repository.GenericRepository;

import java.util.UUID;

public interface OrderRepository extends GenericRepository<Order, UUID> {
}
