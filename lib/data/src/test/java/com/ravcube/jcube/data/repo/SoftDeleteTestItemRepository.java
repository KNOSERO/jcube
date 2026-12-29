package com.ravcube.jcube.data.repo;

import com.ravcube.jcube.data.entity.SoftDeleteTestItem;
import com.ravcube.jcube.data.repository.GenericRepository;

import java.util.UUID;

public interface SoftDeleteTestItemRepository extends GenericRepository<SoftDeleteTestItem, UUID> {
}
