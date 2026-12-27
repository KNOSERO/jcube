package com.ravcube.jcube.lib.event;

public enum EventSource {
    SPRING_AFTER_COMMIT(EventPhase.COMMIT, false, ""),
    SPRING_AFTER_ROLLBACK(EventPhase.ROLLBACK, false, ""),
    KAFKA_AFTER_COMMIT(EventPhase.COMMIT, true, ".commit"),
    KAFKA_AFTER_ROLLBACK(EventPhase.ROLLBACK, true, ".rollback");

    private final EventPhase phase;
    private final boolean kafka;
    private final String suffix;

    EventSource(EventPhase phase, boolean kafka, String suffix) {
        this.phase = phase;
        this.kafka = kafka;
        this.suffix = suffix;
    }

    public EventPhase phase() {
        return phase;
    }

    public boolean isKafka() {
        return kafka;
    }

    static EventSource forPhase(EventPhase phase) {
        return switch (phase) {
            case COMMIT -> KAFKA_AFTER_COMMIT;
            case ROLLBACK -> KAFKA_AFTER_ROLLBACK;
        };
    }

    public String formatTopic(String topic) {
        return topic + suffix;
    }
}
