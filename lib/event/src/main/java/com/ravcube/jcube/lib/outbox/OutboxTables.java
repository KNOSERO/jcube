package com.ravcube.jcube.lib.outbox;

import org.springframework.core.env.Environment;

record OutboxTables(String schema, String events, String attempts) {
    OutboxTables {
        schema = identifier(schema, "schema");
        events = identifier(events, "event-table");
        attempts = identifier(attempts, "attempt-table");
    }

    private static String identifier(String value, String property) {
        if (value == null || !value.matches("[a-z_][a-z0-9_]*")) {
            throw new IllegalArgumentException("Invalid outbox " + property + " identifier: " + value);
        }
        return value;
    }

    static OutboxTables from(Environment environment) {
        return new OutboxTables(
                environment.getProperty("ravcube.event.outbox.schema", "public"),
                environment.getProperty("ravcube.event.outbox.event-table", "ravcube_event_outbox"),
                environment.getProperty("ravcube.event.outbox.attempt-table", "ravcube_event_outbox_attempt"));
    }
}
