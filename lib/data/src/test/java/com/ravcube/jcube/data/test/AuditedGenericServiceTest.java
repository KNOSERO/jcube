package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.AuditedVersionedTestItem;
import com.ravcube.jcube.data.service.AuditedVersionedTestItemService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.history.Revision;
import org.springframework.data.history.RevisionMetadata.RevisionType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
@Import(BaseEntityAuditorTest.AuditorConfiguration.class)
class AuditedGenericServiceTest {

    @Autowired private AuditedVersionedTestItemService service;
    @Autowired private TransactionTemplate transactions;
    @Autowired private BaseEntityAuditorTest.TestAuditor auditor;

    @AfterEach
    void clearAuditor() {
        auditor.current.remove();
    }

    @Test
    void restoresAuditedFieldsAsANewRevision() {
        UUID id = UUID.randomUUID();
        auditor.current.set("creator");
        AuditedVersionedTestItem item = new AuditedVersionedTestItem(id);
        item.setName("original");
        item.setInternalNote("old note");
        service.create(item);
        int originalRevision = service.findLastChangeRevision(id).orElseThrow().getRequiredRevisionNumber();

        auditor.current.set("editor");
        transactions.executeWithoutResult(status -> {
            AuditedVersionedTestItem current = service.findOne(q -> q.id.eq(id)).orElseThrow();
            current.setName("changed");
            current.setInternalNote("current note");
        });
        AuditedVersionedTestItem before = service.findOne(q -> q.id.eq(id)).orElseThrow();
        auditor.current.set("restorer");

        service.restore(id, originalRevision);

        AuditedVersionedTestItem restored = service.findOne(q -> q.id.eq(id)).orElseThrow();
        assertEquals("original", restored.getName());
        assertEquals("current note", restored.getInternalNote());
        assertEquals(before.getVersion() + 1, restored.getVersion());
        assertEquals(before.getCreatedAt(), restored.getCreatedAt());
        assertEquals("creator", restored.getCreatedBy());
        assertEquals("restorer", restored.getUpdatedBy());
        assertEquals(RevisionType.UPDATE, service.findLastChangeRevision(id).orElseThrow().getMetadata().getRevisionType());
    }

    @Test
    void rejectsRestoringADeletionRevision() {
        UUID id = UUID.randomUUID();
        service.create(new AuditedVersionedTestItem(id));
        int originalRevision = service.findLastChangeRevision(id).orElseThrow().getRequiredRevisionNumber();
        service.delete(id);
        int deletionRevision = service.findLastChangeRevision(id).orElseThrow().getRequiredRevisionNumber();

        assertThrows(IllegalArgumentException.class, () -> service.restore(id, deletionRevision));
        assertThrows(EntityNotFoundException.class, () -> service.restore(id, originalRevision));
    }

    @Test
    void restoresTheRevisionBeforeTheLatestChange() {
        UUID id = UUID.randomUUID();
        AuditedVersionedTestItem item = new AuditedVersionedTestItem(id);
        item.setName("original");
        service.create(item);
        transactions.executeWithoutResult(status -> service.findOne(q -> q.id.eq(id)).orElseThrow().setName("second"));
        transactions.executeWithoutResult(status -> service.findOne(q -> q.id.eq(id)).orElseThrow().setName("third"));
        long version = service.findOne(q -> q.id.eq(id)).orElseThrow().getVersion();

        AuditedVersionedTestItem restored = service.restoreLast(id);

        assertEquals("second", restored.getName());
        assertEquals(version + 1, restored.getVersion());
        assertEquals(4, service.findRevisions(id).getContent().size());
        assertEquals("second", service.findOne(q -> q.id.eq(id)).orElseThrow().getName());
    }

    @Test
    void restoreLastRequiresAPreviousRevision() {
        UUID id = UUID.randomUUID();
        service.create(new AuditedVersionedTestItem(id));

        assertThrows(EntityNotFoundException.class, () -> service.restoreLast(id));
    }


    @Test
    void readsRevisionHistoryAfterCreateUpdateAndDelete() {
        UUID id = UUID.randomUUID();
        AuditedVersionedTestItem item = new AuditedVersionedTestItem(id);
        item.setName("original");
        service.create(item);

        transactions.executeWithoutResult(status -> {
            AuditedVersionedTestItem current = service.findOne(q -> q.id.eq(id)).orElseThrow();
            current.setName("changed");
        });
        service.delete(id);

        List<Revision<Integer, AuditedVersionedTestItem>> revisions = service.findRevisions(id).getContent();
        assertEquals(List.of(RevisionType.INSERT, RevisionType.UPDATE, RevisionType.DELETE),
                revisions.stream().map(revision -> revision.getMetadata().getRevisionType()).toList());
        int updateNumber = revisions.get(1).getRequiredRevisionNumber();
        assertEquals("changed", service.findRevision(id, updateNumber).orElseThrow().getEntity().getName());
        assertEquals(RevisionType.DELETE, service.findLastChangeRevision(id).orElseThrow().getMetadata().getRevisionType());
        assertEquals(3, service.findRevisions(id, PageRequest.of(0, 2)).getTotalElements());
        assertTrue(service.findOne(q -> q.id.eq(id)).isEmpty());
    }
}
