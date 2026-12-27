package com.ravcube.jcube.lib.event;

public enum EventType {
    DEFAULT(false),
    KAFKA(true),
    OUTBOX(true);

    private final boolean external;

    EventType(boolean external) {
        this.external = external;
    }

    boolean isExternal() {
        return external;
    }

    void dispatch(Runnable local, Runnable kafka, Runnable outbox) {
        switch (this) {
            case DEFAULT -> local.run();
            case KAFKA -> kafka.run();
            case OUTBOX -> outbox.run();
        }
    }
}
