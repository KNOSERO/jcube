package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.SpecializedTestItem;
import com.ravcube.jcube.data.entity.TestItem;
import com.ravcube.jcube.data.entity.TestItemEntry;
import com.ravcube.jcube.data.repo.TestItemRepository;
import com.ravcube.jcube.data.service.TestItemService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.util.concurrent.ThreadLocalRandom;

import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;

@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
@SpringBootTest(classes = TestApplication.class)
@ResourceLock("data-test-items")
abstract class GenericServiceContainerTestBase {

    @Autowired
    protected TestItemService service;

    @Autowired
    protected TestItemRepository repository;

    @Autowired
    protected EntityManager entityManager;

    @BeforeEach
    void clearData() {
        repository.deleteAll();
    }

    static class TestItemFixtures {
        private TestItemFixtures() {
        }

        static TestItem testItem(String name) {
            TestItem item = new TestItem(newId());
            item.setName(name);
            return item;
        }

        static SpecializedTestItem specializedItem(String name, Long byId) {
            SpecializedTestItem item = new SpecializedTestItem(newId());
            item.setName(name);
            item.setById(byId);
            return item;
        }

        static TestItemEntry testItemEntry(String value) {
            TestItemEntry entry = new TestItemEntry();
            entry.setValue(value);
            return entry;
        }

        private static long newId() {
            return ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
        }
    }

}
