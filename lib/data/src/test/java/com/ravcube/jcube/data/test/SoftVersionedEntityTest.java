package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.QSoftVersionedTestItem;
import com.ravcube.jcube.data.entity.SoftVersionedTestItem;
import com.ravcube.jcube.data.repo.SoftVersionedTestItemRepository;
import com.ravcube.jcube.data.view.SoftVersionedItemView;
import com.querydsl.core.types.dsl.BooleanExpression;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.UUID;

import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
@Import(BaseEntityAuditorTest.AuditorConfiguration.class)
class SoftVersionedEntityTest {

    @Autowired private SoftVersionedTestItemRepository repository;
    @Autowired private BaseEntityAuditorTest.TestAuditor auditor;
    @Autowired private EntityManager entityManager;
    @Autowired private TransactionTemplate transactions;
    @Autowired private JdbcTemplate jdbc;

    @AfterEach
    void clearAuditor() {
        auditor.current.remove();
    }

    @Test
    void deleteHidesTheBlazeViewAndIncrementsTheVersion() {
        UUID id = UUID.randomUUID();
        SoftVersionedTestItem item = new SoftVersionedTestItem(id);
        item.setName("original");
        repository.saveAndFlush(item);

        transactions.executeWithoutResult(status -> {
            SoftVersionedTestItem current = repository.findById(id).orElseThrow();
            current.setName("changed");
            repository.saveAndFlush(current);
        });
        BooleanExpression predicate = QSoftVersionedTestItem.softVersionedTestItem.id.eq(id);
        SoftVersionedItemView view = repository.findOne(predicate, SoftVersionedItemView.class).orElseThrow();
        assertEquals("changed", view.getName());
        long versionBeforeDelete = view.getVersion();
        auditor.current.set("deleter");

        repository.deleteById(id);

        assertTrue(repository.findById(id).isEmpty());
        assertTrue(repository.findOne(predicate, SoftVersionedItemView.class).isEmpty());
        DeletedRow row = jdbc.queryForObject("select version, deleted_at, deleted_by "
                        + "from soft_versioned_test_item where id = ? and soft_deleted = true",
                (rs, index) -> new DeletedRow(rs.getLong("version"), rs.getTimestamp("deleted_at").toInstant(),
                        rs.getString("deleted_by")), id);
        assertNotNull(row);
        assertEquals(versionBeforeDelete + 1, row.version());
        assertNotNull(row.deletedAt());
        assertEquals("deleter", row.deletedBy());
    }

    @Test
    void directRemoveIncrementsTheVersion() {
        UUID id = UUID.randomUUID();
        long version = repository.saveAndFlush(new SoftVersionedTestItem(id)).getVersion();

        transactions.executeWithoutResult(status ->
                entityManager.remove(entityManager.find(SoftVersionedTestItem.class, id)));

        Long deletedVersion = jdbc.queryForObject("select version from soft_versioned_test_item "
                + "where id = ? and soft_deleted = true", Long.class, id);
        assertEquals(version + 1, deletedVersion);
    }

    @Test
    void deletingAStaleEntityFails() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(new SoftVersionedTestItem(id));
        TransactionTemplate independent = new TransactionTemplate(transactions.getTransactionManager());
        independent.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        assertThrows(OptimisticLockException.class, () -> transactions.executeWithoutResult(status -> {
            SoftVersionedTestItem stale = entityManager.find(SoftVersionedTestItem.class, id);
            independent.executeWithoutResult(inner -> entityManager.find(SoftVersionedTestItem.class, id).setName("changed"));
            entityManager.remove(stale);
        }));

        assertTrue(repository.existsById(id));
    }

    private record DeletedRow(long version, Instant deletedAt, String deletedBy) {}
}
