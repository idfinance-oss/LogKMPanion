package com.idfinance.logkmpanion.domain

import io.github.aakira.napier.Antilog
import io.github.aakira.napier.LogLevel

/** Napier [Antilog] that saves every line with [addToLogKMPanion]. */
class LogKMPanionAntilog internal constructor(
    private val sink: (type: LogType, tag: String, message: String) -> Unit,
) : Antilog() {

    constructor() : this(::addToLogKMPanion)

    override fun performLog(priority: LogLevel, tag: String?, throwable: Throwable?, message: String?) {
        val text = listOfNotNull(message, throwable?.stackTraceToString()).joinToString("\n")
        if (text.isEmpty()) return
        sink(priority.toLogType(), tag ?: DEFAULT_TAG, text)
    }

    private fun LogLevel.toLogType(): LogType = when (this) {
        LogLevel.VERBOSE -> LogType.VERBOSE
        LogLevel.DEBUG -> LogType.DEBUG
        LogLevel.INFO -> LogType.INFO
        LogLevel.WARNING -> LogType.WARN
        LogLevel.ERROR, LogLevel.ASSERT -> LogType.ERROR
    }

    private companion object {
        const val DEFAULT_TAG = "App"
    }
}
