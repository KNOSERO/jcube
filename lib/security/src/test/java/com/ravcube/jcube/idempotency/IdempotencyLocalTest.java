package com.ravcube.jcube.idempotency;

import io.github.josipmusa.idempotency.core.IdempotencyStore;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@SpringBootTest(classes = IdempotencyWebTestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IdempotencyLocalTest {

    @LocalServerPort
    private int port;

    @Autowired
    private IdempotencyStore store;

    @Test
    void replaysResponseWithCacheStore() throws Exception {
        assertInstanceOf(CachedStore.class, store);
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/shots"))
                .header("Idempotency-Key", UUID.randomUUID().toString())
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> first = client.send(request, HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> second = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, first.statusCode());
            assertEquals(200, second.statusCode());
            assertEquals(first.body(), second.body());
            assertEquals("true", second.headers().firstValue("Idempotent-Replayed").orElse(""));
        }
    }
}
