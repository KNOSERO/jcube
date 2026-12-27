package com.ravcube.jcube.lib.search.visibility;

import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ImplementationVisibilityTest {

    @Test
    void implementationClassesArePackagePrivate() throws ClassNotFoundException {
        for (String name : List.of(
                "com.ravcube.jcube.lib.search.config.SearchRepositoryFactoryBean$SearchRepositoryFactory",
                "com.ravcube.jcube.lib.search.config.SearchRepositoryFactoryBean",
                "com.ravcube.jcube.lib.search.config.GenericSearchRepositoryImpl",
                "com.ravcube.jcube.lib.search.config.GenericSearchRepositoryImpl$ElasticsearchQueryCompiler"
        )) {
            Class<?> type = Class.forName(name, false, getClass().getClassLoader());
            assertFalse(Modifier.isPublic(type.getModifiers()), name);
        }
    }
}
