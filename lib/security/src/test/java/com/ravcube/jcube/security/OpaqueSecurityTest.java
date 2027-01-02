package com.ravcube.jcube.security;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = OpaqueSecurityTest.Application.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "ravcube.security.opaque.enabled=true")
class OpaqueSecurityTest {

    @LocalServerPort
    int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void mapsIntrospectedTokenAndRejectsInvalidToken() throws Exception {
        HttpResponse<String> valid = get("valid");
        assertEquals(200, valid.statusCode());
        assertTrue(valid.body().contains("SCOPE_read"));
        assertTrue(valid.body().contains("alice"));
        assertEquals(401, get("invalid").statusCode());
    }

    private HttpResponse<String> get(String token) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/context"))
                .header("Authorization", "Bearer " + token).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import(ContextController.class)
    static class Application {
        @Bean
        OpaqueTokenIntrospector introspector() {
            return token -> {
                if (!token.equals("valid")) throw new BadOpaqueTokenException("Invalid token");
                return new DefaultOAuth2AuthenticatedPrincipal(Map.of("sub", "alice"),
                        List.of(new SimpleGrantedAuthority("SCOPE_read")));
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
