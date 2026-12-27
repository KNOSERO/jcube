package com.ravcube.jcube.outbox;

import com.ravcube.jcube.data.repository.GenericRepository;
import java.util.UUID;

interface OutboxEventRepository extends GenericRepository<OutboxEventEntity, UUID> {
}
