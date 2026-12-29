package com.ravcube.jcube.data.service;

import com.ravcube.jcube.data.entity.AuditedSoftVersionedTestItem;
import com.ravcube.jcube.data.entity.QAuditedSoftVersionedTestItem;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditedSoftVersionedTestItemService extends AuditedGenericService<
        AuditedSoftVersionedTestItem, QAuditedSoftVersionedTestItem, UUID> {
}
