package com.ravcube.jcube.data.service;

import com.querydsl.core.types.EntityPath;
import com.ravcube.jcube.data.entity.EntityClass;
import com.ravcube.jcube.data.repository.AuditedGenericRepository;
import com.ravcube.jcube.data.repository.GenericRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;
import org.springframework.data.history.Revisions;
import org.springframework.data.history.RevisionMetadata;
import org.springframework.data.history.RevisionSort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public abstract class AuditedGenericService<T extends EntityClass<ID>, Q extends EntityPath<T>, ID>
        extends GenericService<T, Q, ID> {

    private AuditedGenericRepository<T, ID> repository;

    @PersistenceContext
    private EntityManager entityManager;

    public Revisions<Integer, T> findRevisions(ID id) {
        return repository.findRevisions(id);
    }

    public Page<Revision<Integer, T>> findRevisions(ID id, Pageable pageable) {
        return repository.findRevisions(id, pageable);
    }

    public Optional<Revision<Integer, T>> findRevision(ID id, Integer revisionNumber) {
        return repository.findRevision(id, revisionNumber);
    }

    public Optional<Revision<Integer, T>> findLastChangeRevision(ID id) {
        return repository.findLastChangeRevision(id);
    }

    /** Restores the revision immediately preceding the latest change. */
    @Transactional
    public T restoreLast(ID id) {
        var revisions = findRevisions(id, PageRequest.of(0, 2, RevisionSort.desc())).getContent();
        if (revisions.size() < 2) {
            throw new EntityNotFoundException("Previous revision not found for: " + id);
        }
        return restoreRevision(id, revisions.get(1));
    }

    /** Restores audited basic fields onto an existing entity within a transaction. */
    @Transactional
    public T restore(ID id, Integer revisionNumber) {
        Revision<Integer, T> revision = findRevision(id, revisionNumber)
                .orElseThrow(() -> new EntityNotFoundException("Revision not found: " + revisionNumber));
        return restoreRevision(id, revision);
    }

    private T restoreRevision(ID id, Revision<Integer, T> revision) {
        if (revision.getMetadata().getRevisionType() == RevisionMetadata.RevisionType.DELETE) {
            throw new IllegalArgumentException("A deletion revision cannot be restored");
        }
        T current = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found: " + id));
        RevisionFields.restore(entityManager.getMetamodel().entity(domainClass()), current, revision.getEntity());
        repository.flush();
        return current;
    }

    @Autowired
    void setAuditedRepository(AuditedGenericRepository<T, ID> repository) {
        this.repository = repository;
        setRepository(repository);
    }
}
