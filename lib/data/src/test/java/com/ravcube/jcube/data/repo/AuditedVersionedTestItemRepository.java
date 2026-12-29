package com.ravcube.jcube.data.repo;

import com.ravcube.jcube.data.entity.AuditedVersionedTestItem;
import com.ravcube.jcube.data.repository.AuditedGenericRepository;

import java.util.UUID;

public interface AuditedVersionedTestItemRepository extends AuditedGenericRepository<AuditedVersionedTestItem, UUID> {
}
