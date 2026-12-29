package com.ravcube.jcube.data.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.ravcube.jcube.data.entity.VersionedTestItem;

import java.util.UUID;

@EntityView(VersionedTestItem.class)
public interface VersionedItemView {
    @IdMapping
    UUID getId();

    String getName();

    Long getVersion();
}
