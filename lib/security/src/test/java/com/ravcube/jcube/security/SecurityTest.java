package com.ravcube.jcube.security;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = SecurityTest.Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SecurityTest {

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void exposesJwtClaimsAndAuthoritiesDuringRequest() throws Exception {
        HttpResponse<String> response = get("valid");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("SCOPE_read"));
        assertTrue(response.body().contains("alice"));
    }

    @Test
    void isolatesContextsBetweenRequests() throws Exception {
        assertTrue(get("valid").body().contains("alice"));
        assertTrue(get("bob").body().contains("bob"));
        assertTrue(get("valid").body().contains("alice"));
    }

    @Test
    void rejectsMissingAndInvalidTokens() throws Exception {
        assertEquals(401, get(null).statusCode());
        assertEquals(401, get("invalid").statusCode());
    }

    private HttpResponse<String> get(String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/context"));
        if (token != null) request.header("Authorization", "Bearer " + token);
        return client.send(request.GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import(ContextController.class)
    static class Application {

        @Bean
        JwtDecoder jwtDecoder() {
            return token -> {
                if (!token.equals("valid") && !token.equals("bob")) throw new BadJwtException("Invalid token");
                Instant now = Instant.now();
                return Jwt.withTokenValue(token).header("alg", "test")
                        .subject(token.equals("bob") ? "bob" : "alice").claim("scope", "read")
                        .issuedAt(now).expiresAt(now.plusSeconds(60)).build();
            };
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
