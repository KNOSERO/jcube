package com.ravcube.jcube.search.visibility;

import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ImplementationVisibilityTest {

    @Test
    void implementationClassesArePackagePrivate() throws ClassNotFoundException {
        for (String name : List.of(
                "com.ravcube.jcube.search.config.RepositoryFactoryBean$Factory",
                "com.ravcube.jcube.search.config.RepositoryFactoryBean",
                "com.ravcube.jcube.search.config.RepositoryImpl",
                "com.ravcube.jcube.search.config.RepositoryImpl$QueryCompiler"
        )) {
            Class<?> type = Class.forName(name, false, getClass().getClassLoader());
            assertFalse(Modifier.isPublic(type.getModifiers()), name);
        }
    }
}
