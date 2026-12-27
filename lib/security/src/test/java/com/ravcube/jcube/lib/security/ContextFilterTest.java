package com.ravcube.jcube.lib.security;

import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContextFilterTest {

    @AfterEach
    void clear() {
        SecurityContext.clear();
        SecurityContextHolder.clearContext();
    }

    @Test
    void clearsContextWhenRequestFails() {
        var jwt = Jwt.withTokenValue("token").header("alg", "test").subject("alice").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, java.util.List.of()));

        assertThrows(IOException.class, () -> new ContextFilter().doFilter(
                new MockHttpServletRequest(), new MockHttpServletResponse(), (request, response) -> {
                    assertEquals("alice", SecurityContext.getClaims().get("sub"));
                    throw new IOException("Request failed");
                }));

        assertTrue(SecurityContext.getClaims().isEmpty());
        assertTrue(SecurityContext.getRoles().isEmpty());
    }
}
