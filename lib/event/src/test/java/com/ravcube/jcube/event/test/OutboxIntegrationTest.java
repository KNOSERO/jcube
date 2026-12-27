package com.ravcube.jcube.event.test;

import com.ravcube.jcube.event.config.OutboxTestApplication;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import static com.ravcube.jcube.test.kafka.KafkaTestProfiles.TEST_KAFKA_PROFILE;
import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@ActiveProfiles({"kafka", "postgresql", TEST_KAFKA_PROFILE, TEST_POSTGRESQL_PROFILE})
@ContextConfiguration(initializers = OutboxTestApplication.class)
@SpringBootTest(classes = OutboxTestApplication.class, properties = {
        "ravcube.event.outbox.trusted-event-packages=com.ravcube.jcube.event.domain",
        "ravcube.event.outbox.schema=outbox_it",
        "ravcube.event.outbox.event-table=test_event_outbox",
        "ravcube.event.outbox.attempt-table=test_event_outbox_attempt",
        "ravcube.event.outbox.recovery-interval-ms=200",
        "ravcube.event.outbox.recovery-stale-after-seconds=120",
        "spring.sql.init.mode=always",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@ResourceLock("event-integration-state")
public @interface OutboxIntegrationTest {
}
