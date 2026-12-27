package com.ravcube.jcube.lib.outbox;

import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OutboxAttemptEntityTest {

    @Test
    void commitsOnlyPendingAttempts() {
        OutboxAttemptEntity attempt = pendingAttempt();
        assertTrue(attempt.isPending());

        attempt.commit();

        assertFalse(attempt.isPending());
        assertThrows(IllegalStateException.class, attempt::commit);
    }

    @Test
    void cannotCommitRolledBackOrAbortedAttempts() {
        OutboxAttemptEntity rolledBack = pendingAttempt();
        rolledBack.rollback();
        assertThrows(IllegalStateException.class, rolledBack::commit);

        OutboxAttemptEntity aborted = pendingAttempt();
        aborted.abort();
        assertThrows(IllegalStateException.class, aborted::commit);
    }

    @Test
    void completedAttemptsCannotBeRolledBackOrAborted() {
        OutboxAttemptEntity committed = pendingAttempt();
        committed.commit();
        assertThrows(IllegalStateException.class, committed::rollback);
        assertThrows(IllegalStateException.class, committed::abort);

        OutboxAttemptEntity rolledBack = pendingAttempt();
        rolledBack.rollback();
        assertThrows(IllegalStateException.class, rolledBack::rollback);
        assertThrows(IllegalStateException.class, rolledBack::abort);

        OutboxAttemptEntity aborted = pendingAttempt();
        aborted.abort();
        assertThrows(IllegalStateException.class, aborted::rollback);
        assertThrows(IllegalStateException.class, aborted::abort);
    }

    private OutboxAttemptEntity pendingAttempt() {
        return new OutboxAttemptEntity(UUID.randomUUID(), "orders", "key", "OrderEvent", "{}");
    }
}
