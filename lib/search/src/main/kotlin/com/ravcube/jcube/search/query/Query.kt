package com.ravcube.jcube.search.query

class Query {
    fun matchAll(): Predicate = Predicate.MatchAll

    fun term(field: String, value: String): Predicate.Term =
        Predicate.Term(requireText(field, "field"), requireNotNull(value))

    fun terms(field: String, vararg values: String): Predicate.Terms = terms(field, values.asList())

    fun terms(field: String, values: Collection<String>): Predicate.Terms {
        require(values.isNotEmpty()) { "values must not be empty" }
        return Predicate.Terms(
            requireText(field, "field"),
            values.map { requireNotNull(it) }
        )
    }

    fun match(field: String, value: String): Predicate.Match =
        Predicate.Match(requireText(field, "field"), requireNotNull(value))

    fun matchPhrase(field: String, phrase: String): Predicate.MatchPhrase =
        Predicate.MatchPhrase(requireText(field, "field"), requireNotNull(phrase))

    fun prefix(field: String, prefix: String): Predicate.Prefix =
        Predicate.Prefix(requireText(field, "field"), requireNotNull(prefix))

    fun wildcard(field: String, pattern: String): Predicate.Wildcard =
        Predicate.Wildcard(requireText(field, "field"), requireNotNull(pattern))

    fun exists(field: String): Predicate.Exists =
        Predicate.Exists(requireText(field, "field"))

    fun notExists(field: String): Predicate = exists(field).not()

    fun gt(field: String, value: Double): Predicate.Range = range(field, RangeOperator.GT, value)

    fun gte(field: String, value: Double): Predicate.Range = range(field, RangeOperator.GTE, value)

    fun lt(field: String, value: Double): Predicate.Range = range(field, RangeOperator.LT, value)

    fun lte(field: String, value: Double): Predicate.Range = range(field, RangeOperator.LTE, value)

    fun between(field: String, fromInclusive: Double, toInclusive: Double): Predicate.Range {
        require(fromInclusive <= toInclusive) { "fromInclusive must not exceed toInclusive" }
        return Predicate.Range(
            requireText(field, "field"),
            RangeOperator.BETWEEN,
            fromInclusive,
            toInclusive
        )
    }

    fun fuzzy(field: String, value: String): Predicate.Fuzzy =
        Predicate.Fuzzy(requireText(field, "field"), requireNotNull(value))

    fun queryString(expression: String): Predicate.QueryString =
        Predicate.QueryString(requireText(expression, "queryExpression"))

    fun `in`(path: String): ScopedQuery = ScopedQuery(this, requireText(path, "path"))

    fun nestedTerm(path: String, field: String, value: String): Predicate =
        `in`(path).term(field, value)

    fun nestedMatch(path: String, field: String, value: String): Predicate =
        `in`(path).match(field, value)

    private fun range(field: String, operator: RangeOperator, value: Double) =
        Predicate.Range(requireText(field, "field"), operator, value)

    class ScopedQuery internal constructor(
        private val query: Query,
        private val path: String
    ) {
        fun `in`(nestedPath: String): ScopedQuery =
            ScopedQuery(query, "$path.${requireText(nestedPath, "nestedPath")}")

        fun term(field: String, value: String) = wrap(query.term(qualify(field), value))
        fun terms(field: String, vararg values: String) = wrap(query.terms(qualify(field), *values))
        fun terms(field: String, values: Collection<String>) = wrap(query.terms(qualify(field), values))
        fun match(field: String, value: String) = wrap(query.match(qualify(field), value))
        fun matchPhrase(field: String, phrase: String) = wrap(query.matchPhrase(qualify(field), phrase))
        fun prefix(field: String, prefix: String) = wrap(query.prefix(qualify(field), prefix))
        fun wildcard(field: String, pattern: String) = wrap(query.wildcard(qualify(field), pattern))
        fun exists(field: String) = wrap(query.exists(qualify(field)))
        fun notExists(field: String) = wrap(query.notExists(qualify(field)))
        fun gt(field: String, value: Double) = wrap(query.gt(qualify(field), value))
        fun gte(field: String, value: Double) = wrap(query.gte(qualify(field), value))
        fun lt(field: String, value: Double) = wrap(query.lt(qualify(field), value))
        fun lte(field: String, value: Double) = wrap(query.lte(qualify(field), value))
        fun between(field: String, fromInclusive: Double, toInclusive: Double) =
            wrap(query.between(qualify(field), fromInclusive, toInclusive))
        fun fuzzy(field: String, value: String) = wrap(query.fuzzy(qualify(field), value))

        private fun qualify(field: String) = "$path.${requireText(field, "field")}"
        private fun wrap(predicate: Predicate) = Predicate.Nested(path, predicate)
    }
}

private fun requireText(value: String, name: String): String {
    require(value.isNotBlank()) { "$name must not be blank" }
    return value
}
