package com.ravcube.jcube.search.repository;

import com.ravcube.jcube.search.query.Predicate;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface SearchRepository<T, ID>
        extends ElasticsearchRepository<T, ID>, QueryExecutor<T> {
}
