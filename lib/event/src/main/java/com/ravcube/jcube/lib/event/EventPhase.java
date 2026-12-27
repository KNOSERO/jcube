package com.ravcube.jcube.lib.event;

import org.springframework.transaction.support.TransactionSynchronization;

public enum EventPhase {
    COMMIT(TransactionSynchronization.STATUS_COMMITTED),
    ROLLBACK(TransactionSynchronization.STATUS_ROLLED_BACK);

    private final int completionStatus;

    EventPhase(int completionStatus) {
        this.completionStatus = completionStatus;
    }

    boolean matches(int status) {
        return completionStatus == status;
    }
}
