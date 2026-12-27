package com.ravcube.jcube.lib.search.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.repository.support.ElasticsearchRepositoryFactory;
import org.springframework.data.elasticsearch.repository.support.ElasticsearchRepositoryFactoryBean;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.core.RepositoryMetadata;
import org.springframework.data.repository.core.support.RepositoryFactorySupport;
import java.io.Serializable;

class SearchRepositoryFactoryBean<R extends Repository<T, I>, T, I extends Serializable>
        extends ElasticsearchRepositoryFactoryBean<R, T, I> {

    private ElasticsearchOperations operations;

    public SearchRepositoryFactoryBean(Class<? extends R> repositoryInterface) {
        super(repositoryInterface);
    }

    @Override
    @Autowired
    public void setElasticsearchOperations(ElasticsearchOperations operations) {
        this.operations = operations;
        super.setElasticsearchOperations(operations);
    }

    @Override
    protected RepositoryFactorySupport createRepositoryFactory() {
        return new SearchRepositoryFactory(operations);
    }

    private static class SearchRepositoryFactory extends ElasticsearchRepositoryFactory {

        private final ElasticsearchOperations operations;

        SearchRepositoryFactory(ElasticsearchOperations operations) {
            super(operations);
            this.operations = operations;
        }

        @Override
        protected Class<?> getRepositoryBaseClass(RepositoryMetadata metadata) {
            return GenericSearchRepositoryImpl.class;
        }

        @Override
        protected Object getTargetRepository(RepositoryInformation information) {
            return new GenericSearchRepositoryImpl<>(
                    getEntityInformation(information.getDomainType()),
                    operations
            );
        }
    }
}
