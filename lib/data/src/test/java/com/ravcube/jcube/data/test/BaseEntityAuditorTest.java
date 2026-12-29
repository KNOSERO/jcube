package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.BaseTestItem;
import com.ravcube.jcube.data.repo.BaseTestItemRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.AuditorAware;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
@Import(BaseEntityAuditorTest.AuditorConfiguration.class)
class BaseEntityAuditorTest {

    @Autowired
    private BaseTestItemRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private TestAuditor auditor;

    @AfterEach
    void clearAuditor() {
        auditor.current.remove();
    }

    @Test
    @Transactional
    void recordsCreatorAndCurrentUpdater() {
        auditor.current.set("creator");
        BaseTestItem item = new BaseTestItem(UUID.randomUUID());
        BaseTestItem saved = repository.saveAndFlush(item);
        entityManager.refresh(saved);
        assertEquals("creator", saved.getCreatedBy());
        assertEquals("creator", saved.getUpdatedBy());

        auditor.current.set("editor");
        repository.saveAndFlush(saved);
        entityManager.refresh(saved);
        assertEquals("creator", saved.getCreatedBy());
        assertEquals("editor", saved.getUpdatedBy());
    }

    @TestConfiguration
    static class AuditorConfiguration {
        @Bean
        TestAuditor testAuditor() {
            return new TestAuditor();
        }
    }

    static class TestAuditor implements AuditorAware<String> {
        final ThreadLocal<String> current = new ThreadLocal<>();

        @Override
        public Optional<String> getCurrentAuditor() {
            return Optional.ofNullable(current.get());
        }
    }
}
