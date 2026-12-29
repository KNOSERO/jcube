package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.BaseTestItem;
import com.ravcube.jcube.data.repo.BaseTestItemRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
class BaseEntitySaveTest {

    @Autowired
    private BaseTestItemRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @Transactional
    void updatesTimestampOnEverySaveEvenWithoutOtherChanges() {
        BaseTestItem item = new BaseTestItem(UUID.randomUUID());
        BaseTestItem saved = repository.saveAndFlush(item);
        entityManager.refresh(saved);
        Instant createdAt = saved.getCreatedAt();
        Instant firstUpdate = saved.getUpdatedAt();

        repository.saveAndFlush(saved);
        entityManager.refresh(saved);
        Instant secondUpdate = saved.getUpdatedAt();
        assertTrue(secondUpdate.isAfter(firstUpdate));
        assertEquals(createdAt, saved.getCreatedAt());

        entityManager.clear();
        BaseTestItem detached = repository.findById(item.getId()).orElseThrow();
        entityManager.clear();
        BaseTestItem merged = repository.saveAllAndFlush(List.of(detached)).getFirst();
        entityManager.refresh(merged);
        assertTrue(merged.getUpdatedAt().isAfter(secondUpdate));
        assertEquals(createdAt, merged.getCreatedAt());
    }
}
