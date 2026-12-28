package com.ravcube.jcube.data.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.ravcube.jcube.data.entity.AuditedVersionedTestItem;

import java.util.UUID;

@EntityView(AuditedVersionedTestItem.class)
public interface AuditedVersionedItemView {
    @IdMapping
    UUID getId();

    String getName();

    Long getVersion();
}
