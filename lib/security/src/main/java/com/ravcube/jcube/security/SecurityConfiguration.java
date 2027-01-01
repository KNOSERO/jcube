package com.ravcube.jcube.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.Customizer;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration {

    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    SecurityFilterChain securityFilterChain(HttpSecurity http, Environment environment,
                                           ObjectProvider<JwtAuthenticationConverter> converters) throws Exception {
        JwtAuthenticationConverter converter = converters.getIfAvailable();
        boolean opaque = environment.getProperty("ravcube.security.opaque.enabled", Boolean.class, false);
        if (opaque && (environment.containsProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri")
                || environment.containsProperty("spring.security.oauth2.resourceserver.jwt.jwk-set-uri"))) {
            throw new IllegalArgumentException("Select either JWT or opaque token validation");
        }
        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> {
                    if (environment.getProperty("ravcube.security.local.enabled", Boolean.class, false)) {
                        authorize.requestMatchers(HttpMethod.POST, "/auth/login").permitAll();
                    }
                    authorize.anyRequest().authenticated();
                })
                .oauth2ResourceServer(oauth2 -> {
                    if (opaque) {
                        oauth2.opaqueToken(Customizer.withDefaults());
                    } else {
                        oauth2.jwt(jwt -> {
                            if (converter != null) jwt.jwtAuthenticationConverter(converter);
                        });
                    }
                })
                .addFilterAfter(new ContextFilter(), BearerTokenAuthenticationFilter.class)
                .build();
    }
}
