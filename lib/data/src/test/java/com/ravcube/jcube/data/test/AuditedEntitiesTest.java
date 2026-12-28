package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.AuditedSoftVersionedTestItem;
import com.ravcube.jcube.data.service.AuditedSoftVersionedTestItemService;
import com.ravcube.jcube.data.view.AuditedSoftVersionedItemView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.history.RevisionMetadata.RevisionType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
@Import(BaseEntityAuditorTest.AuditorConfiguration.class)
class AuditedEntitiesTest {

    @Autowired private AuditedSoftVersionedTestItemService service;
    @Autowired private BaseEntityAuditorTest.TestAuditor auditor;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private TransactionTemplate transactions;

    @AfterEach
    void clearAuditor() {
        auditor.current.remove();
    }

    @Test
    void auditsSoftDeleteAndIncrementsVersion() {
        UUID id = UUID.randomUUID();
        auditor.current.set("creator");
        service.create(new AuditedSoftVersionedTestItem(id));

        auditor.current.set("editor");
        transactions.executeWithoutResult(status -> service.findOne(q -> q.id.eq(id)).orElseThrow().setName("changed"));
        AuditedSoftVersionedItemView view = service.findAll(q -> q.id.eq(id), AuditedSoftVersionedItemView.class).getFirst();
        assertEquals("changed", view.getName());

        auditor.current.set("deleter");
        service.delete(id);

        assertTrue(service.findAll(q -> q.id.eq(id), AuditedSoftVersionedItemView.class).isEmpty());
        Map<String, Object> row = jdbc.queryForMap("select version, deleted_by, deleted_at from audited_soft_versioned_test_item "
                + "where id = ? and soft_deleted = true", id);
        assertEquals(view.getVersion() + 1, ((Number) row.get("version")).longValue());
        assertEquals("deleter", row.get("deleted_by"));
        assertNotNull(row.get("deleted_at"));
        assertEquals(List.of(RevisionType.INSERT, RevisionType.UPDATE, RevisionType.DELETE),
                service.findRevisions(id).getContent().stream()
                        .map(revision -> revision.getMetadata().getRevisionType()).toList());
    }
}
