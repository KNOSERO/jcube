package com.ravcube.jcube.search.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;

@AutoConfiguration
@Profile("elasticsearch")
@ConditionalOnClass(name = "org.springframework.data.elasticsearch.core.ElasticsearchOperations")
@Import(SearchConfiguration.class)
class SearchAutoConfiguration {}
