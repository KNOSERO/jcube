package com.ravcube.jcube.data.service;

import com.ravcube.jcube.data.entity.EnversTestItem;
import com.ravcube.jcube.data.entity.QEnversTestItem;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class EnversTestItemService extends AuditedGenericService<EnversTestItem, QEnversTestItem, UUID> {
}
