package com.ravcube.jcube.security;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;

public class SecurityContext {

    private final List<String> roles;
    private final Map<String, Object> claims;

    SecurityContext(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            roles = List.of();
            claims = Map.of();
            return;
        }

        roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        if (authentication instanceof AbstractOAuth2TokenAuthenticationToken<?> token) {
            claims = Collections.unmodifiableMap(new LinkedHashMap<>(token.getTokenAttributes()));
        } else {
            claims = authentication.getName() == null ? Map.of() : Map.of("sub", authentication.getName());
        }
    }

    public List<String> getRoles() {
        return roles;
    }

    public Map<String, Object> getClaims() {
        return claims;
    }
}
