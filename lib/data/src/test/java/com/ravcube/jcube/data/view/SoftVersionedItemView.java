package com.ravcube.jcube.data.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.ravcube.jcube.data.entity.SoftVersionedTestItem;

import java.util.UUID;

@EntityView(SoftVersionedTestItem.class)
public interface SoftVersionedItemView {
    @IdMapping
    UUID getId();

    String getName();

    Long getVersion();
}
