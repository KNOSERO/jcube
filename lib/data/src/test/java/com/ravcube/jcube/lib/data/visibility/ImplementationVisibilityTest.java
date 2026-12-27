package com.ravcube.jcube.lib.data.visibility;

import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ImplementationVisibilityTest {

    @Test
    void implementationClassesArePackagePrivate() throws ClassNotFoundException {
        for (String name : List.of(
                "com.ravcube.jcube.lib.data.config.BlazeRepositoryFactoryBean$BlazeRepositoryFactory",
                "com.ravcube.jcube.lib.data.config.BlazeRepositoryFactoryBean",
                "com.ravcube.jcube.lib.data.config.EntityViewExecutorImpl"
        )) {
            Class<?> type = Class.forName(name, false, getClass().getClassLoader());
            assertFalse(Modifier.isPublic(type.getModifiers()), name);
        }
    }
}
