package com.ravcube.jcube.event;

import com.ravcube.jcube.outbox.OutboxEnabledConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Import;

@AutoConfiguration(beforeName = "com.ravcube.jcube.data.config.DataAutoConfiguration")
@ConditionalOnClass(name = {
        "org.springframework.kafka.core.KafkaTemplate",
        "org.springframework.transaction.support.TransactionSynchronizationManager",
        "com.ravcube.jcube.logger.LoggerFactory"
})
@Import({EventConfiguration.class, OutboxEnabledConfiguration.class})
class EventAutoConfiguration {}
