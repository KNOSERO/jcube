package com.ravcube.jcube.lib.stream;

import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class StreamVisibilityTest {

    @Test
    void implementationClassesArePackagePrivate() {
        for (Class<?> type : List.of(StreamController.class, RefreshAdapter.class, StreamRegistry.class,
                StreamProperties.class, Subscription.class)) {
            assertFalse(Modifier.isPublic(type.getModifiers()), type.getName());
        }
    }
}
