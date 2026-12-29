package com.ravcube.jcube.data.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.ravcube.jcube.data.entity.AuditedSoftVersionedTestItem;

import java.util.UUID;

@EntityView(AuditedSoftVersionedTestItem.class)
public interface AuditedSoftVersionedItemView {
    @IdMapping
    UUID getId();

    String getName();

    Long getVersion();
}
