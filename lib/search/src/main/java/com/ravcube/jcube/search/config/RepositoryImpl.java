package com.ravcube.jcube.search.config;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.ravcube.jcube.search.query.PageResult;
import com.ravcube.jcube.search.query.PageSpec;
import com.ravcube.jcube.search.query.Predicate.Boolean;
import com.ravcube.jcube.search.query.Predicate;
import com.ravcube.jcube.search.repository.QueryExecutor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.repository.support.ElasticsearchEntityInformation;
import org.springframework.data.elasticsearch.repository.support.SimpleElasticsearchRepository;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

class RepositoryImpl<T, ID> extends SimpleElasticsearchRepository<T, ID>
        implements QueryExecutor<T> {

    private final ElasticsearchOperations operations;
    private final Class<T> entityClass;
    private final QueryCompiler queryCompiler = new QueryCompiler();

    public RepositoryImpl(ElasticsearchEntityInformation<T, ID> metadata,
                                       ElasticsearchOperations operations) {
        super(metadata, operations);
        this.operations = Objects.requireNonNull(operations, "operations must not be null");
        this.entityClass = Objects.requireNonNull(metadata, "metadata must not be null").getJavaType();
    }

    @Override
    public Optional<T> findOne(Predicate predicate) {
        final SearchHits<T> searchHits = operations.search(buildQuery(predicate), entityClass);
        if (!searchHits.hasSearchHits()) {
            return Optional.empty();
        }
        return Optional.of(searchHits.getSearchHit(0).getContent());
    }

    @Override
    public List<T> findAll(Predicate predicate) {
        return operations.search(buildQuery(predicate), entityClass)
                .getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();
    }

    @Override
    public PageResult<T> findPage(Predicate predicate, PageSpec request) {
        PageSpec pageRequest = Objects.requireNonNull(request, "request must not be null");
        final Pageable page = PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        final SearchHits<T> searchHits = operations.search(buildQuery(predicate, page), entityClass);
        final List<T> content = searchHits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();

        return new PageResult<>(content, searchHits.getTotalHits(), pageRequest);
    }

    @Override
    public long count(Predicate predicate) {
        return operations.count(buildQuery(predicate), entityClass);
    }

    @Override
    public boolean exists(Predicate predicate) {
        return count(predicate) > 0;
    }

    private NativeQuery buildQuery(Predicate predicate) {
        return buildQuery(predicate, null);
    }

    private NativeQuery buildQuery(Predicate predicate,
                                   Pageable pageable) {
        Predicate queryPredicate = Objects.requireNonNull(predicate, "predicate must not be null");
        return NativeQuery.builder()
                .withQuery(queryCompiler.compile(queryPredicate))
                .withPageable(pageable)
                .build();
    }

    private static final class QueryCompiler {

        public Query compile(Predicate predicate) {
            if (predicate instanceof Predicate.MatchAll) {
                return Query.of(query -> query.matchAll(matchAll -> matchAll));
            }
            if (predicate instanceof Predicate.Term term) {
                return Query.of(query -> query.term(termQuery -> termQuery
                        .field(term.getField())
                        .value(FieldValue.of(term.getValue()))));
            }
            if (predicate instanceof Predicate.Terms terms) {
                List<FieldValue> values = terms.getValues().stream().map(FieldValue::of).toList();
                return Query.of(query -> query.terms(termsQuery -> termsQuery
                        .field(terms.getField())
                        .terms(value -> value.value(values))));
            }
            if (predicate instanceof Predicate.Match match) {
                return Query.of(query -> query.match(matchQuery -> matchQuery
                        .field(match.getField())
                        .query(FieldValue.of(match.getValue()))));
            }
            if (predicate instanceof Predicate.MatchPhrase matchPhrase) {
                return Query.of(query -> query.matchPhrase(matchQuery -> matchQuery
                        .field(matchPhrase.getField())
                        .query(matchPhrase.getPhrase())));
            }
            if (predicate instanceof Predicate.Prefix prefix) {
                return Query.of(query -> query.prefix(prefixQuery -> prefixQuery
                        .field(prefix.getField())
                        .value(prefix.getValue())
                        .caseInsensitive(true)));
            }
            if (predicate instanceof Predicate.Wildcard wildcard) {
                return Query.of(query -> query.wildcard(wildcardQuery -> wildcardQuery
                        .field(wildcard.getField())
                        .value(wildcard.getPattern())
                        .caseInsensitive(true)));
            }
            if (predicate instanceof Predicate.Exists exists) {
                return Query.of(query -> query.exists(existsQuery -> existsQuery.field(exists.getField())));
            }
            if (predicate instanceof Predicate.Range range) {
                return compileRange(range);
            }
            if (predicate instanceof Predicate.Fuzzy fuzzy) {
                return Query.of(query -> query.fuzzy(fuzzyQuery -> fuzzyQuery
                        .field(fuzzy.getField())
                        .value(fuzzy.getValue())));
            }
            if (predicate instanceof Predicate.QueryString queryString) {
                return Query.of(query -> query.queryString(queryStringQuery ->
                        queryStringQuery.query(queryString.getExpression())));
            }
            if (predicate instanceof Predicate.Nested nested) {
                Query nestedQuery = compile(nested.getPredicate());
                return Query.of(query -> query.nested(nestedQueryBuilder -> nestedQueryBuilder
                        .path(nested.getPath())
                        .query(nestedQuery)));
            }
            if (predicate instanceof Boolean bool) {
                List<Query> must = compileAll(bool.getMust());
                List<Query> should = compileAll(bool.getShould());
                List<Query> mustNot = compileAll(bool.getMustNot());
                return Query.of(query -> query.bool(boolQuery -> {
                    if (!must.isEmpty()) {
                        boolQuery.must(must);
                    }
                    if (!should.isEmpty()) {
                        boolQuery.should(should);
                    }
                    if (!mustNot.isEmpty()) {
                        boolQuery.mustNot(mustNot);
                    }
                    return boolQuery;
                }));
            }
            throw new IllegalArgumentException("Unsupported search predicate: " + predicate.getClass().getName());
        }

        private Query compileRange(Predicate.Range range) {
            String field = range.getField();
            double value = range.getValue();
            return switch (range.getOperator()) {
                case GT -> Query.of(query -> query.range(r -> r.number(n -> n.field(field).gt(value))));
                case GTE -> Query.of(query -> query.range(r -> r.number(n -> n.field(field).gte(value))));
                case LT -> Query.of(query -> query.range(r -> r.number(n -> n.field(field).lt(value))));
                case LTE -> Query.of(query -> query.range(r -> r.number(n -> n.field(field).lte(value))));
                case BETWEEN -> {
                    Double upperBound = range.getUpperBound();
                    if (upperBound == null) {
                        throw new IllegalArgumentException("between predicate requires an upper bound");
                    }
                    yield Query.of(query -> query.range(r -> r.number(n -> n
                            .field(field)
                            .gte(value)
                            .lte(upperBound))));
                }
            };
        }

        private List<Query> compileAll(List<Predicate> predicates) {
            return predicates.stream().map(this::compile).toList();
        }
    }
}
