package com.ravcube.jcube.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.annotation.RequestScope;

@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
class SecurityContextConfiguration {

    @Bean
    @RequestScope
    SecurityContext securityContext() {
        return new SecurityContext(SecurityContextHolder.getContext().getAuthentication());
    }
}
