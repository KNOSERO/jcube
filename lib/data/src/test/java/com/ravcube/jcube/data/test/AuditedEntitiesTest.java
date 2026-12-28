package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.AuditedSoftVersionedTestItem;
import com.ravcube.jcube.data.entity.AuditedVersionedTestItem;
import com.ravcube.jcube.data.entity.QAuditedSoftVersionedTestItem;
import com.ravcube.jcube.data.entity.QAuditedVersionedTestItem;
import com.ravcube.jcube.data.repo.AuditedSoftVersionedTestItemRepository;
import com.ravcube.jcube.data.repo.AuditedVersionedTestItemRepository;
import com.ravcube.jcube.data.repository.AuditedGenericRepository;
import com.ravcube.jcube.data.view.AuditedSoftVersionedItemView;
import com.ravcube.jcube.data.view.AuditedVersionedItemView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.history.Revision;
import org.springframework.data.history.RevisionMetadata.RevisionType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
@Import(BaseEntityAuditorTest.AuditorConfiguration.class)
class AuditedEntitiesTest {

    @Autowired private AuditedVersionedTestItemRepository versioned;
    @Autowired private AuditedSoftVersionedTestItemRepository soft;
    @Autowired private BaseEntityAuditorTest.TestAuditor auditor;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private TransactionTemplate tx;

    @AfterEach
    void clearAuditor() {
        auditor.current.remove();
    }

    @Test
    void auditsVersionedEntityThroughBlaze() {
        UUID id = UUID.randomUUID();
        versioned.saveAndFlush(new AuditedVersionedTestItem(id));
        tx.executeWithoutResult(status -> {
            var item = versioned.findById(id).orElseThrow();
            item.setName("changed");
            versioned.saveAndFlush(item);
        });
        var view = versioned.findOne(QAuditedVersionedTestItem.auditedVersionedTestItem.id.eq(id),
                AuditedVersionedItemView.class).orElseThrow();
        assertEquals("changed", view.getName());
        versioned.deleteById(id);
        assertHistory(versioned, id);
    }

    @Test
    void auditsSoftDeleteAndIncrementsVersion() {
        UUID id = UUID.randomUUID();
        auditor.current.set("creator");
        soft.saveAndFlush(new AuditedSoftVersionedTestItem(id));
        auditor.current.set("editor");
        tx.executeWithoutResult(status -> {
            var item = soft.findById(id).orElseThrow();
            item.setName("changed");
            soft.saveAndFlush(item);
        });
        var predicate = QAuditedSoftVersionedTestItem.auditedSoftVersionedTestItem.id.eq(id);
        var view = soft.findOne(predicate, AuditedSoftVersionedItemView.class).orElseThrow();
        assertEquals("changed", view.getName());
        long version = view.getVersion();
        auditor.current.set("deleter");
        soft.deleteById(id);
        assertTrue(soft.findOne(predicate, AuditedSoftVersionedItemView.class).isEmpty());
        var row = jdbc.queryForMap("select version, deleted_by, deleted_at from audited_soft_versioned_test_item "
                + "where id = ? and soft_deleted = true", id);
        assertEquals(version + 1, ((Number) row.get("version")).longValue());
        assertEquals("deleter", row.get("deleted_by"));
        assertTrue(row.get("deleted_at") != null);
        assertHistory(soft, id);
    }

    private <T> void assertHistory(AuditedGenericRepository<T, UUID> repository, UUID id) {
        List<Revision<Integer, T>> history = repository.findRevisions(id).getContent();
        assertEquals(List.of(RevisionType.INSERT, RevisionType.UPDATE, RevisionType.DELETE),
                history.stream().map(revision -> revision.getMetadata().getRevisionType()).toList());

        int updateRevision = history.get(1).getRequiredRevisionNumber();
        assertTrue(repository.findRevision(id, updateRevision).isPresent());
        assertEquals(RevisionType.DELETE, repository.findLastChangeRevision(id).orElseThrow().getMetadata().getRevisionType());
        assertEquals(3, repository.findRevisions(id, PageRequest.of(0, 2)).getTotalElements());
    }
}
