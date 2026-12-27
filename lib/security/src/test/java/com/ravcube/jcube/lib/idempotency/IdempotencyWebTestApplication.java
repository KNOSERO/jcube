package com.ravcube.jcube.lib.idempotency;

import com.ravcube.jcube.lib.cache.config.CacheApiConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication(scanBasePackageClasses = {
        IdempotencyShotController.class,
        CacheApiConfiguration.class
})
class IdempotencyWebTestApplication {

    @Bean
    SecurityFilterChain testSecurity(HttpSecurity http) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .build();
    }
}
