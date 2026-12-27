package com.ravcube.jcube.cache.visibility;

import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ImplementationVisibilityTest {

    @Test
    void implementationClassesArePackagePrivate() throws ClassNotFoundException {
        for (String name : List.of(
                "com.ravcube.jcube.cache.config.DefaultConfigCache$DefaultCacheStore",
                "com.ravcube.jcube.cache.config.RedisConfigCache$RedisCacheStore",
                "com.ravcube.jcube.cache.config.DefaultConfigCache",
                "com.ravcube.jcube.cache.config.RedisConfigCache"
        )) {
            Class<?> type = Class.forName(name, false, getClass().getClassLoader());
            assertFalse(Modifier.isPublic(type.getModifiers()), name);
        }
    }
}
