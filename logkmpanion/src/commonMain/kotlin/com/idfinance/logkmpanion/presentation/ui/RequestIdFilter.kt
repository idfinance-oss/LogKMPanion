package com.idfinance.logkmpanion.presentation.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class RequestIdFilter {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    fun set(query: String) {
        _query.value = query
    }
}

internal fun <T> List<T>.filterByRequestId(query: String, text: (T) -> String): List<T> {
    val needle = query.trim()
    if (needle.isEmpty()) return this
    return filter { text(it).contains(needle, ignoreCase = true) }
}
