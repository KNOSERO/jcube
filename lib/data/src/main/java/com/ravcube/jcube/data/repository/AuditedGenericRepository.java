package com.ravcube.jcube.data.repository;

import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.history.RevisionRepository;

@NoRepositoryBean
public interface AuditedGenericRepository<T, ID> extends GenericRepository<T, ID>, RevisionRepository<T, ID, Integer> {
}
