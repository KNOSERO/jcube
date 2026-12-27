package com.ravcube.jcube.lib.search.config;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.ravcube.jcube.lib.search.query.SearchPage;
import com.ravcube.jcube.lib.search.query.SearchPageRequest;
import com.ravcube.jcube.lib.search.query.SearchPredicate.Boolean;
import com.ravcube.jcube.lib.search.query.SearchPredicate;
import com.ravcube.jcube.lib.search.repository.SearchQueryExecutor;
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

class GenericSearchRepositoryImpl<T, ID> extends SimpleElasticsearchRepository<T, ID>
        implements SearchQueryExecutor<T> {

    private final ElasticsearchOperations operations;
    private final Class<T> entityClass;
    private final ElasticsearchQueryCompiler queryCompiler = new ElasticsearchQueryCompiler();

    public GenericSearchRepositoryImpl(ElasticsearchEntityInformation<T, ID> metadata,
                                       ElasticsearchOperations operations) {
        super(metadata, operations);
        this.operations = Objects.requireNonNull(operations, "operations must not be null");
        this.entityClass = Objects.requireNonNull(metadata, "metadata must not be null").getJavaType();
    }

    @Override
    public Optional<T> findOne(SearchPredicate predicate) {
        final SearchHits<T> searchHits = operations.search(buildQuery(predicate), entityClass);
        if (!searchHits.hasSearchHits()) {
            return Optional.empty();
        }
        return Optional.of(searchHits.getSearchHit(0).getContent());
    }

    @Override
    public List<T> findAll(SearchPredicate predicate) {
        return operations.search(buildQuery(predicate), entityClass)
                .getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();
    }

    @Override
    public SearchPage<T> findPage(SearchPredicate predicate, SearchPageRequest request) {
        SearchPageRequest pageRequest = Objects.requireNonNull(request, "request must not be null");
        final Pageable page = PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        final SearchHits<T> searchHits = operations.search(buildQuery(predicate, page), entityClass);
        final List<T> content = searchHits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();

        return new SearchPage<>(content, searchHits.getTotalHits(), pageRequest);
    }

    @Override
    public long count(SearchPredicate predicate) {
        return operations.count(buildQuery(predicate), entityClass);
    }

    @Override
    public boolean exists(SearchPredicate predicate) {
        return count(predicate) > 0;
    }

    private NativeQuery buildQuery(SearchPredicate predicate) {
        return buildQuery(predicate, null);
    }

    private NativeQuery buildQuery(SearchPredicate predicate,
                                   Pageable pageable) {
        SearchPredicate queryPredicate = Objects.requireNonNull(predicate, "predicate must not be null");
        return NativeQuery.builder()
                .withQuery(queryCompiler.compile(queryPredicate))
                .withPageable(pageable)
                .build();
    }

    private static final class ElasticsearchQueryCompiler {

        public Query compile(SearchPredicate predicate) {
            if (predicate instanceof SearchPredicate.MatchAll) {
                return Query.of(query -> query.matchAll(matchAll -> matchAll));
            }
            if (predicate instanceof SearchPredicate.Term term) {
                return Query.of(query -> query.term(termQuery -> termQuery
                        .field(term.getField())
                        .value(FieldValue.of(term.getValue()))));
            }
            if (predicate instanceof SearchPredicate.Terms terms) {
                List<FieldValue> values = terms.getValues().stream().map(FieldValue::of).toList();
                return Query.of(query -> query.terms(termsQuery -> termsQuery
                        .field(terms.getField())
                        .terms(value -> value.value(values))));
            }
            if (predicate instanceof SearchPredicate.Match match) {
                return Query.of(query -> query.match(matchQuery -> matchQuery
                        .field(match.getField())
                        .query(FieldValue.of(match.getValue()))));
            }
            if (predicate instanceof SearchPredicate.MatchPhrase matchPhrase) {
                return Query.of(query -> query.matchPhrase(matchQuery -> matchQuery
                        .field(matchPhrase.getField())
                        .query(matchPhrase.getPhrase())));
            }
            if (predicate instanceof SearchPredicate.Prefix prefix) {
                return Query.of(query -> query.prefix(prefixQuery -> prefixQuery
                        .field(prefix.getField())
                        .value(prefix.getValue())
                        .caseInsensitive(true)));
            }
            if (predicate instanceof SearchPredicate.Wildcard wildcard) {
                return Query.of(query -> query.wildcard(wildcardQuery -> wildcardQuery
                        .field(wildcard.getField())
                        .value(wildcard.getPattern())
                        .caseInsensitive(true)));
            }
            if (predicate instanceof SearchPredicate.Exists exists) {
                return Query.of(query -> query.exists(existsQuery -> existsQuery.field(exists.getField())));
            }
            if (predicate instanceof SearchPredicate.Range range) {
                return compileRange(range);
            }
            if (predicate instanceof SearchPredicate.Fuzzy fuzzy) {
                return Query.of(query -> query.fuzzy(fuzzyQuery -> fuzzyQuery
                        .field(fuzzy.getField())
                        .value(fuzzy.getValue())));
            }
            if (predicate instanceof SearchPredicate.QueryString queryString) {
                return Query.of(query -> query.queryString(queryStringQuery ->
                        queryStringQuery.query(queryString.getExpression())));
            }
            if (predicate instanceof SearchPredicate.Nested nested) {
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

        private Query compileRange(SearchPredicate.Range range) {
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

        private List<Query> compileAll(List<SearchPredicate> predicates) {
            return predicates.stream().map(this::compile).toList();
        }
    }
}
