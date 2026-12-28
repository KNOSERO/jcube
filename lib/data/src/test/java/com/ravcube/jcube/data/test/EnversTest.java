package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.EnversTestItem;
import com.ravcube.jcube.data.service.EnversTestItemService;
import com.ravcube.jcube.data.view.EnversItemView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.history.Revision;
import org.springframework.data.history.RevisionMetadata.RevisionType;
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
class EnversTest {

    @Autowired private EnversTestItemService service;
    @Autowired private TransactionTemplate transactions;

    @Test
    void recordsCreateUpdateAndDeleteRevisions() {
        UUID id = UUID.randomUUID();
        service.create(new EnversTestItem(id, "original"));
        transactions.executeWithoutResult(status -> service.findOne(q -> q.id.eq(id)).orElseThrow().setName("changed"));

        EnversItemView view = service.findAll(q -> q.id.eq(id), EnversItemView.class).getFirst();
        assertEquals("changed", view.getName());
        service.delete(id);

        assertTrue(service.findAll(q -> q.id.eq(id), EnversItemView.class).isEmpty());
        List<Revision<Integer, EnversTestItem>> history = service.findRevisions(id).getContent();
        assertEquals(List.of(RevisionType.INSERT, RevisionType.UPDATE, RevisionType.DELETE),
                history.stream().map(revision -> revision.getMetadata().getRevisionType()).toList());
        assertEquals("changed", history.get(1).getEntity().getName());
    }
}
