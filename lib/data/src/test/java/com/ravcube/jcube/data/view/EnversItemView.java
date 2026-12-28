package com.ravcube.jcube.data.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.ravcube.jcube.data.entity.EnversTestItem;

import java.util.UUID;

@EntityView(EnversTestItem.class)
public interface EnversItemView {
    @IdMapping
    UUID getId();

    String getName();
}
