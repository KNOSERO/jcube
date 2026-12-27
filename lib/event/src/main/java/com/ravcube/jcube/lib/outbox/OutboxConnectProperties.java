package com.ravcube.jcube.lib.outbox;

import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("ravcube.event.outbox.connect")
record OutboxConnectProperties(
        URI url,
        String name,
        String databaseHost,
        @DefaultValue("5432") int databasePort,
        String databaseName,
        String databaseUser,
        String databasePassword,
        String username,
        String password
) {
    @Override
    public String toString() {
        return "OutboxConnectProperties[name=" + name + "]";
    }

    boolean hasCredentials() {
        return present(username);
    }

    void validate() {
        if (url() == null || url().getHost() == null || url().getUserInfo() != null
                || !("http".equalsIgnoreCase(url().getScheme()) || "https".equalsIgnoreCase(url().getScheme()))
                || url().getQuery() != null || url().getFragment() != null) {
            throw new IllegalArgumentException("Configure a Kafka Connect HTTP URL in ravcube.event.outbox.connect.url");
        }
        if (name() == null || !name().matches("[a-z][a-z0-9-]{0,62}")) {
            throw new IllegalArgumentException("Configure a unique lowercase connector name in ravcube.event.outbox.connect.name");
        }
        if (!present(databaseHost()) || !present(databaseName()) || !present(databaseUser())
                || !present(databasePassword()) || databasePort() < 1 || databasePort() > 65535) {
            throw new IllegalArgumentException("Configure the PostgreSQL connection for Kafka Connect under ravcube.event.outbox.connect");
        }
        if (present(username()) != present(password())) {
            throw new IllegalArgumentException("Configure both Kafka Connect username and password, or neither");
        }
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }
}
