package com.ravcube.jcube.search.query

sealed interface Predicate {
    data object MatchAll : Predicate

    data class Term(val field: String, val value: String) : Predicate
    data class Terms(val field: String, val values: List<String>) : Predicate
    data class Match(val field: String, val value: String) : Predicate
    data class MatchPhrase(val field: String, val phrase: String) : Predicate
    data class Prefix(val field: String, val value: String) : Predicate
    data class Wildcard(val field: String, val pattern: String) : Predicate
    data class Exists(val field: String) : Predicate
    data class Range(
        val field: String,
        val operator: RangeOperator,
        val value: Double,
        val upperBound: Double? = null
    ) : Predicate
    data class Fuzzy(val field: String, val value: String) : Predicate
    data class QueryString(val expression: String) : Predicate
    data class Nested(val path: String, val predicate: Predicate) : Predicate
    data class Boolean(
        val must: List<Predicate> = emptyList(),
        val should: List<Predicate> = emptyList(),
        val mustNot: List<Predicate> = emptyList()
    ) : Predicate

    fun must(other: Predicate): Predicate = Boolean(must = listOf(this, other))

    fun should(other: Predicate): Predicate = Boolean(should = listOf(this, other))

    fun mustNot(other: Predicate): Predicate =
        Boolean(must = listOf(this), mustNot = listOf(other))

    fun not(): Predicate = Boolean(mustNot = listOf(this))
}

enum class RangeOperator {
    GT,
    GTE,
    LT,
    LTE,
    BETWEEN
}
