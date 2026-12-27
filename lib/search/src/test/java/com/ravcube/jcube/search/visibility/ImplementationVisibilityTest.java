package com.ravcube.jcube.search.visibility;

import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ImplementationVisibilityTest {

    @Test
    void implementationClassesArePackagePrivate() throws ClassNotFoundException {
        for (String name : List.of(
                "com.ravcube.jcube.search.config.SearchRepositoryFactoryBean$SearchRepositoryFactory",
                "com.ravcube.jcube.search.config.SearchRepositoryFactoryBean",
                "com.ravcube.jcube.search.config.GenericSearchRepositoryImpl",
                "com.ravcube.jcube.search.config.GenericSearchRepositoryImpl$ElasticsearchQueryCompiler"
        )) {
            Class<?> type = Class.forName(name, false, getClass().getClassLoader());
            assertFalse(Modifier.isPublic(type.getModifiers()), name);
        }
    }
}
