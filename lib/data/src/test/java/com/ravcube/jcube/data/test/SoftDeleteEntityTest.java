package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.SoftDeleteTestItem;
import com.ravcube.jcube.data.repo.SoftDeleteTestItemRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
@Import(BaseEntityAuditorTest.AuditorConfiguration.class)
class SoftDeleteEntityTest {

    @Autowired private SoftDeleteTestItemRepository repository;
    @Autowired private BaseEntityAuditorTest.TestAuditor auditor;
    @Autowired private EntityManager entityManager;
    @Autowired private TransactionTemplate transactions;
    @Autowired private JdbcTemplate jdbc;

    @AfterEach
    void clearAuditor() {
        auditor.current.remove();
    }

    @Test
    void batchDeleteKeepsTheRowAndRecordsTheAuthor() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(new SoftDeleteTestItem(id));
        auditor.current.set("deleter");

        repository.deleteAllByIdInBatch(List.of(id));

        assertFalse(repository.existsById(id));
        Deletion deletion = findDeletion(id);
        assertNotNull(deletion.at());
        assertEquals("deleter", deletion.by());
    }

    @Test
    void removingAnEntityDirectlyAlsoSoftDeletesIt() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(new SoftDeleteTestItem(id));
        auditor.current.set("deleter");

        transactions.executeWithoutResult(status ->
                entityManager.remove(entityManager.find(SoftDeleteTestItem.class, id)));

        assertFalse(repository.existsById(id));
        Deletion deletion = findDeletion(id);
        assertNotNull(deletion.at());
        assertEquals("deleter", deletion.by());
    }

    @Test
    void deleteRecordsTimeWithoutAnAuthor() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(new SoftDeleteTestItem(id));
        auditor.current.remove();

        repository.deleteById(id);

        Deletion deletion = findDeletion(id);
        assertNotNull(deletion.at());
        assertNull(deletion.by());
    }

    private Deletion findDeletion(UUID id) {
        return jdbc.queryForObject("select deleted_at, deleted_by from soft_delete_test_item "
                        + "where id = ? and soft_deleted = true",
                (rs, row) -> new Deletion(rs.getTimestamp("deleted_at").toInstant(), rs.getString("deleted_by")), id);
    }

    private record Deletion(Instant at, String by) {}
}
