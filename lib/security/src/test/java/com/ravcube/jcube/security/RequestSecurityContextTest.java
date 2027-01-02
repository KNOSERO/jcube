package com.ravcube.jcube.security;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = RequestSecurityContextTest.Application.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RequestSecurityContextTest {

    @LocalServerPort
    int port;

    @Test
    void mapsBasicAuthenticationAndKeepsRequestsIsolated() throws Exception {
        assertEquals("null []", get(null));
        String alice = get("alice:correct");
        assertTrue(alice.startsWith("alice "));
        assertTrue(alice.contains("ROLE_USER"));
        assertFalse(alice.contains("ROLE_ADMIN"));
        String bob = get("bob:correct");
        assertTrue(bob.startsWith("bob "));
        assertTrue(bob.contains("ROLE_ADMIN"));
        assertFalse(bob.contains("ROLE_USER"));
        assertEquals("null []", get(null));
    }

    private String get(String credentials) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/public"));
        if (credentials != null) {
            String encoded = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
            request.header("Authorization", "Basic " + encoded);
        }
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request.GET().build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        return response.body();
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import(ContextController.class)
    static class Application {
        @Bean
        UserDetailsService users() {
            return new InMemoryUserDetailsManager(
                    User.withUsername("alice").password("{noop}correct").roles("USER").build(),
                    User.withUsername("bob").password("{noop}correct").roles("ADMIN").build());
        }

        @Bean
        SecurityFilterChain chain(HttpSecurity http) throws Exception {
            return http.authorizeHttpRequests(auth -> auth.requestMatchers("/public").permitAll()
                            .anyRequest().authenticated())
                    .httpBasic(Customizer.withDefaults()).build();
        }
    }

    @RestController
    static class ContextController {
        private final SecurityContext context;

        ContextController(SecurityContext context) {
            this.context = context;
        }

        @GetMapping("/public")
        String context() {
            return context.getClaims().get("sub") + " " + context.getRoles();
        }
    }
}
