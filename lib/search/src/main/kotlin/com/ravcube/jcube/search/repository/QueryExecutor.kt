package com.ravcube.jcube.search.repository

import com.ravcube.jcube.search.query.PageResult
import com.ravcube.jcube.search.query.PageSpec
import com.ravcube.jcube.search.query.Predicate
import java.util.Optional

interface QueryExecutor<T> {
    fun findOne(predicate: Predicate): Optional<T>

    fun findAll(predicate: Predicate): List<T>

    fun findPage(predicate: Predicate, request: PageSpec): PageResult<T>

    fun count(predicate: Predicate): Long

    fun exists(predicate: Predicate): Boolean
}
