package com.ravcube.jcube.logger;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggerConfiguration {

    @Bean
    public LoggerFactory loggerFactory() {
        return new SpringLoggerFactory();
    }
}
