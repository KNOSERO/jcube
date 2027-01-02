package com.ravcube.jcube.security;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = LocalSecurityTest.Application.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "ravcube.security.local.enabled=true",
                "ravcube.security.local.secret=0123456789abcdef0123456789abcdef"
        })
class LocalSecurityTest {

    @LocalServerPort
    int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void issuesTokenForValidCredentials() throws Exception {
        HttpResponse<String> login = login("correct");
        assertEquals(200, login.statusCode());
        String token = login.body().split("\"")[3];
        HttpResponse<String> response = client.send(HttpRequest.newBuilder(uri("/context"))
                .header("Authorization", "Bearer " + token).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("ROLE_USER"));
        assertTrue(response.body().contains("alice"));
    }

    @Test
    void rejectsInvalidCredentialsAndMissingToken() throws Exception {
        assertEquals(401, login("wrong").statusCode());
        assertEquals(401, client.send(HttpRequest.newBuilder(uri("/context")).GET().build(),
                HttpResponse.BodyHandlers.ofString()).statusCode());
    }

    private HttpResponse<String> login(String password) throws Exception {
        String body = "{\"username\":\"alice\",\"password\":\"" + password + "\"}";
        return client.send(HttpRequest.newBuilder(uri("/auth/login")).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import(ContextController.class)
    static class Application {
        @Bean
        UserDetailsService users() {
            return new InMemoryUserDetailsManager(User.withUsername("alice")
                    .password("{noop}correct")
                    .roles("USER").build());
        }
    }

    @RestController
    static class ContextController {

        private final SecurityContext securityContext;

        ContextController(SecurityContext securityContext) {
            this.securityContext = securityContext;
        }
        @GetMapping("/context")
        String context() {
            return securityContext.getRoles() + " " + securityContext.getClaims().get("sub");
        }
    }
}
