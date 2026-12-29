package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.SoftDeleteTestItem;
import com.ravcube.jcube.data.repo.SoftDeleteTestItemRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
class SoftDeleteWithoutAuditorTest {

    @Autowired private SoftDeleteTestItemRepository repository;
    @Autowired private EntityManager em;

    @Test
    @Transactional
    void recordsTimeWithoutAnAuditorBean() {
        UUID id = UUID.randomUUID();
        SoftDeleteTestItem item = new SoftDeleteTestItem(id);
        repository.saveAndFlush(item);
        repository.delete(item);
        em.flush();
        Object[] deletion = (Object[]) em.createNativeQuery(
                        "select deleted_at, deleted_by from soft_delete_test_item where id = :id")
                .setParameter("id", id).getSingleResult();
        assertNotNull(deletion[0]);
        assertNull(deletion[1]);
    }
}
