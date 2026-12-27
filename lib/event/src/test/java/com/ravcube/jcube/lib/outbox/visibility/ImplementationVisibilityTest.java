package com.ravcube.jcube.lib.outbox.visibility;

import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ImplementationVisibilityTest {

    @Test
    void persistenceTypesArePackagePrivate() throws ClassNotFoundException {
        for (String name : List.of("OutboxAttemptEntity", "OutboxEventEntity",
                "OutboxAttemptRepository", "OutboxEventRepository")) {
            Class<?> type = Class.forName("com.ravcube.jcube.lib.outbox." + name,
                    false, getClass().getClassLoader());
            assertFalse(Modifier.isPublic(type.getModifiers()), name);
        }
    }

    @Test
    void implementationClassesArePackagePrivate() throws ClassNotFoundException {
        for (String name : List.of(
                "JpaEventOutboxWriter", "OutboxTables", "OutboxConnectorRegistrar",
                "OutboxConnectProperties", "OutboxJpaConfiguration"
        )) {
            Class<?> type = Class.forName(
                    "com.ravcube.jcube.lib.outbox." + name,
                    false, getClass().getClassLoader());
            assertFalse(Modifier.isPublic(type.getModifiers()), name);
        }
    }
}
