package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.EnversTestItem;
import com.ravcube.jcube.data.entity.QEnversTestItem;
import com.ravcube.jcube.data.repo.EnversTestItemRepository;
import com.ravcube.jcube.data.view.EnversItemView;
import jakarta.persistence.EntityManager;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
@Import(BaseEntityAuditorTest.AuditorConfiguration.class)
class EnversTest {

    @Autowired private EntityManager em;
    @Autowired private TransactionTemplate tx;
    @Autowired private EnversTestItemRepository repository;

    @Test
    void recordsCreateUpdateAndDeleteRevisions() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(new EnversTestItem(id, "original"));
        tx.executeWithoutResult(status -> {
            EnversTestItem item = repository.findById(id).orElseThrow();
            item.setName("changed");
            repository.saveAndFlush(item);
        });
        var view = repository.findOne(QEnversTestItem.enversTestItem.id.eq(id), EnversItemView.class).orElseThrow();
        assertEquals("changed", view.getName());
        repository.deleteById(id);
        assertTrue(repository.findOne(QEnversTestItem.enversTestItem.id.eq(id), EnversItemView.class).isEmpty());

        tx.executeWithoutResult(status -> {
            var reader = AuditReaderFactory.get(em);
            List<?> history = reader.createQuery().forRevisionsOfEntity(EnversTestItem.class, false, true)
                    .add(AuditEntity.id().eq(id)).addOrder(AuditEntity.revisionNumber().asc()).getResultList();
            assertEquals(3, history.size());
            assertEquals(RevisionType.ADD, ((Object[]) history.get(0))[2]);
            assertEquals(RevisionType.MOD, ((Object[]) history.get(1))[2]);
            assertEquals(RevisionType.DEL, ((Object[]) history.get(2))[2]);
            assertEquals("changed", ((EnversTestItem) ((Object[]) history.get(1))[0]).getName());
        });
    }
}
