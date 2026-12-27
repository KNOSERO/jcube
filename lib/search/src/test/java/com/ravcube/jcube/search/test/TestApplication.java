package com.ravcube.jcube.search.test;

import com.ravcube.jcube.search.config.SearchApiConfiguration;
import com.ravcube.jcube.search.service.SearchTestService;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootConfiguration
@EnableAutoConfiguration
@Import({SearchApiConfiguration.class, SearchTestService.class})
class TestApplication {
}
