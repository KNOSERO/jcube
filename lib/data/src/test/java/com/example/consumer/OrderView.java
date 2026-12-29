package com.example.consumer;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

import java.util.UUID;

@EntityView(Order.class)
public interface OrderView {
    @IdMapping
    UUID getId();
    String getName();
}
