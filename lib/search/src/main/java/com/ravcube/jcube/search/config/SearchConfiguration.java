package com.ravcube.jcube.search.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(Repositories.class)
public class SearchConfiguration {
}
