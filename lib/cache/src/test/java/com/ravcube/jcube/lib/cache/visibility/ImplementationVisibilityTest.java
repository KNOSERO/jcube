package com.ravcube.jcube.lib.cache.visibility;

import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ImplementationVisibilityTest {

    @Test
    void implementationClassesArePackagePrivate() throws ClassNotFoundException {
        for (String name : List.of(
                "com.ravcube.jcube.lib.cache.config.DefaultCacheStore",
                "com.ravcube.jcube.lib.cache.config.RedisCacheStore",
                "com.ravcube.jcube.lib.cache.config.DefaultConfigCache",
                "com.ravcube.jcube.lib.cache.config.RedisConfigCache"
        )) {
            Class<?> type = Class.forName(name, false, getClass().getClassLoader());
            assertFalse(Modifier.isPublic(type.getModifiers()), name);
        }
    }
}
