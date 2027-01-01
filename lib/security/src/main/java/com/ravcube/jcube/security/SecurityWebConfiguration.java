package com.ravcube.jcube.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.AnyNestedCondition;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@Conditional(SecurityWebConfiguration.TokenConfigured.class)
@ConditionalOnClass(name = {
        "org.springframework.security.config.annotation.web.builders.HttpSecurity",
        "org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter"
})
@Import(SecurityConfiguration.class)
class SecurityWebConfiguration {

    static class TokenConfigured extends AnyNestedCondition {
        TokenConfigured() {
            super(ConfigurationPhase.REGISTER_BEAN);
        }

        @ConditionalOnProperty(prefix = "spring.security.oauth2.resourceserver.jwt", name = "issuer-uri")
        static class Issuer {}

        @ConditionalOnProperty(prefix = "spring.security.oauth2.resourceserver.jwt", name = "jwk-set-uri")
        static class JwkSet {}

        @ConditionalOnBean(type = "org.springframework.security.oauth2.jwt.JwtDecoder")
        static class Decoder {}

        @ConditionalOnProperty(prefix = "ravcube.security.opaque", name = "enabled", havingValue = "true")
        static class Opaque {}
    }
}
