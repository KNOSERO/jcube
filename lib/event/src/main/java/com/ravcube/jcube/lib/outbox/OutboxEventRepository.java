package com.ravcube.jcube.lib.outbox;

import com.ravcube.jcube.lib.data.repository.GenericRepository;
import java.util.UUID;

interface OutboxEventRepository extends GenericRepository<OutboxEventEntity, UUID> {
}
