package com.ravcube.jcube.security.local;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("ravcube.security.local")
public record LocalSecurityProperties(
        boolean enabled,
        String secret,
        @DefaultValue("jcube-local") String issuer,
        @DefaultValue("15m") Duration expiration) {

    @Override
    public String toString() {
        return "LocalSecurityProperties[enabled=" + enabled + ", issuer=" + issuer + ", expiration=" + expiration + "]";
    }
}
