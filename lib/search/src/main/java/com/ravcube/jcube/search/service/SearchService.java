package com.ravcube.jcube.search.service;

import com.ravcube.jcube.search.query.Predicate;
import com.ravcube.jcube.search.query.PageResult;
import com.ravcube.jcube.search.query.PageSpec;
import com.ravcube.jcube.search.query.Query;
import com.ravcube.jcube.search.repository.SearchRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public abstract class SearchService<T, ID> {

    private static final Query SEARCH_QUERY = new Query();
    protected final SearchRepository<T, ID> repository;

    protected SearchService(SearchRepository<T, ID> repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    public Optional<T> findById(ID id) {
        return repository.findById(id);
    }

    public Optional<T> findOne(Function<Query, Predicate> params) {
        return repository.findOne(toPredicate(params));
    }

    public List<T> findAll(Function<Query, Predicate> params) {
        return repository.findAll(toPredicate(params));
    }

    public Page<T> findPage(Function<Query, Predicate> params, Pageable pageable) {
        Pageable request = Objects.requireNonNull(pageable, "pageable must not be null");
        PageResult<T> result = repository.findPage(
                toPredicate(params),
                new PageSpec(request.getPageNumber(), request.getPageSize())
        );
        return new PageImpl<>(result.getContent(), request, result.getTotalElements());
    }

    public long count(Function<Query, Predicate> params) {
        return repository.count(toPredicate(params));
    }

    public boolean exists(Function<Query, Predicate> params) {
        return repository.exists(toPredicate(params));
    }

    public T create(T document) {
        return repository.save(document);
    }

    public Iterable<T> createAll(Iterable<T> documents) {
        return repository.saveAll(documents);
    }

    public void deleteById(ID id) {
        repository.deleteById(id);
    }

    public void delete(T document) {
        repository.delete(document);
    }

    private Predicate toPredicate(Function<Query, Predicate> params) {
        Function<Query, Predicate> queryParams = Objects.requireNonNull(params, "params must not be null");
        Predicate predicate = queryParams.apply(SEARCH_QUERY);
        return Objects.requireNonNull(predicate, "params must return predicate");
    }
}
