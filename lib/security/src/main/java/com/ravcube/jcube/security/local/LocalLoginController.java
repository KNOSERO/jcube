package com.ravcube.jcube.security.local;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
final class LocalLoginController {

    private final AuthenticationManager authenticationManager;
    private final LocalTokenService tokens;
    private final LocalSecurityProperties properties;

    LocalLoginController(AuthenticationManager authenticationManager, LocalTokenService tokens,
                         LocalSecurityProperties properties) {
        this.authenticationManager = authenticationManager;
        this.tokens = tokens;
        this.properties = properties;
    }

    @PostMapping("/auth/login")
    TokenResponse login(@RequestBody LoginRequest request) {
        if (request == null || request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
            return new TokenResponse(tokens.issueToken(authentication), "Bearer", properties.expiration().toSeconds());
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }

    record LoginRequest(String username, String password) {
        @Override
        public String toString() {
            return "LoginRequest[redacted]";
        }
    }

    record TokenResponse(String accessToken, String tokenType, long expiresIn) {
        @Override
        public String toString() {
            return "TokenResponse[redacted]";
        }
    }
}
