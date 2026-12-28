package com.ravcube.jcube.data.service;

import com.ravcube.jcube.data.entity.AuditedVersionedTestItem;
import com.ravcube.jcube.data.entity.QAuditedVersionedTestItem;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditedVersionedTestItemService extends AuditedGenericService<
        AuditedVersionedTestItem, QAuditedVersionedTestItem, UUID> {
}
