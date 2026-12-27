package com.ravcube.jcube.lib.idempotency;

import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ImplementationVisibilityTest {

    @Test
    void implementationClassesArePackagePrivate() throws ClassNotFoundException {
        for (String name : List.of(
                "com.ravcube.jcube.lib.idempotency.CachedStore",
                "com.ravcube.jcube.lib.idempotency.CacheStoreConfiguration",
                "com.ravcube.jcube.lib.idempotency.MemoryConfiguration"
        )) {
            Class<?> type = Class.forName(name, false, getClass().getClassLoader());
            assertFalse(Modifier.isPublic(type.getModifiers()), name);
        }
    }
}
