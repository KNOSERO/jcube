package com.ravcube.jcube.data.test;

import com.ravcube.jcube.data.config.TestApplication;
import com.ravcube.jcube.data.entity.QVersionedTestItem;
import com.ravcube.jcube.data.entity.VersionedTestItem;
import com.ravcube.jcube.data.repo.VersionedTestItemRepository;
import com.ravcube.jcube.data.view.VersionedItemView;
import com.querydsl.core.types.dsl.BooleanExpression;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = TestApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
class VersionedEntityTest {

    @Autowired private VersionedTestItemRepository repository;
    @Autowired private TransactionTemplate transactions;

    @Test
    void updateIncrementsTheVersionAndRejectsStaleSaves() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(new VersionedTestItem(id));
        VersionedTestItem stale = repository.findById(id).orElseThrow();

        transactions.executeWithoutResult(status -> {
            VersionedTestItem current = repository.findById(id).orElseThrow();
            current.setName("changed");
            repository.saveAndFlush(current);
        });

        BooleanExpression predicate = QVersionedTestItem.versionedTestItem.id.eq(id);
        VersionedItemView view = repository.findOne(predicate, VersionedItemView.class).orElseThrow();
        assertEquals("changed", view.getName());
        assertEquals(stale.getVersion() + 1, view.getVersion());

        stale.setName("stale");
        assertThrows(OptimisticLockingFailureException.class, () -> repository.saveAndFlush(stale));
    }
}
