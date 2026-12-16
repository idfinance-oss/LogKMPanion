package com.idfinance.logkmpanion.presentation.ui.allLogs

import com.idfinance.logkmpanion.data.model.Log
import com.idfinance.logkmpanion.data.model.level
import com.idfinance.logkmpanion.domain.LogType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Minimum level of the lines on the All logs screen. Lives as long as the debug UI is open. */
internal class LogLevelFilter {
    private val _minLevel = MutableStateFlow(LogType.VERBOSE)
    val minLevel: StateFlow<LogType> = _minLevel.asStateFlow()

    fun set(minLevel: LogType) {
        _minLevel.value = minLevel
    }
}

internal fun List<Log>.filterByMinLevel(minLevel: LogType): List<Log> {
    if (minLevel == LogType.VERBOSE) return this
    return filter { it.level >= minLevel }
}
