package com.ravcube.jcube.data.config;

import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import jakarta.persistence.EntityManager;
import com.ravcube.jcube.data.repository.AuditedGenericRepository;
import org.hibernate.envers.DefaultRevisionEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.envers.repository.support.EnversRevisionRepositoryImpl;
import org.springframework.data.envers.repository.support.ReflectionRevisionEntityInformation;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactoryBean;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.core.RepositoryMetadata;
import org.springframework.data.repository.core.support.RepositoryComposition.RepositoryFragments;
import org.springframework.data.repository.core.support.RepositoryFactorySupport;
import java.io.Serializable;

class BlazeRepositoryFactoryBean<R extends Repository<T, I>, T, I extends Serializable>
        extends JpaRepositoryFactoryBean<R, T, I> {

    @Autowired
    private CriteriaBuilderFactory cbf;
    @Autowired
    private EntityViewManager evm;

    public BlazeRepositoryFactoryBean(Class<? extends R> repositoryInterface) {
        super(repositoryInterface);
    }

    @Override
    protected RepositoryFactorySupport createRepositoryFactory(EntityManager em) {
        return new BlazeRepositoryFactory(em, cbf, evm);
    }

    private static class BlazeRepositoryFactory extends JpaRepositoryFactory {
        private final CriteriaBuilderFactory cbf;
        private final EntityViewManager evm;
        private final EntityManager entityManager;

        BlazeRepositoryFactory(EntityManager em, CriteriaBuilderFactory cbf, EntityViewManager evm) {
            super(em);
            this.entityManager = em;
            this.cbf = cbf;
            this.evm = evm;
        }

        @Override
        protected Class<?> getRepositoryBaseClass(RepositoryMetadata metadata) {
            return EntityViewExecutorImpl.class;
        }

        @Override
        protected RepositoryFragments getRepositoryFragments(RepositoryMetadata metadata) {
            RepositoryFragments fragments = super.getRepositoryFragments(metadata);
            if (!AuditedGenericRepository.class.isAssignableFrom(metadata.getRepositoryInterface())) {
                return fragments;
            }
            var history = new EnversRevisionRepositoryImpl<>(getEntityInformation(metadata.getDomainType()),
                    new ReflectionRevisionEntityInformation(DefaultRevisionEntity.class), entityManager);
            return RepositoryFragments.just(history).append(fragments);
        }

        @Override
        protected JpaRepositoryImplementation<?, ?> getTargetRepository(RepositoryInformation info, EntityManager em) {
            @SuppressWarnings({"rawtypes","unchecked"})
            JpaEntityInformation entityInfo = getEntityInformation(info.getDomainType());
            return new EntityViewExecutorImpl<>(entityInfo, em, cbf, evm);
        }
    }
}
