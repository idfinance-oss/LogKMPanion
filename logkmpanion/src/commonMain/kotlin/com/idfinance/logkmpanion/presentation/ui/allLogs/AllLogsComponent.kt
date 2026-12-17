package com.idfinance.logkmpanion.presentation.ui.allLogs

import com.arkivanov.decompose.value.Value
import com.idfinance.logkmpanion.data.model.Log
import com.idfinance.logkmpanion.domain.LogType
import kotlinx.coroutines.flow.StateFlow

internal interface AllLogsComponent {
    val model: Value<Model>
    val requestIdQuery: StateFlow<String>
    val minLevel: StateFlow<LogType>

    fun clearLogs()
    fun shareFullLog()
    fun filterByRequestId(query: String)
    fun filterByMinLevel(minLevel: LogType)

    data class Model(
        val logs: List<Log> = emptyList(),
        val visibleLogs: List<Log> = emptyList(),
    ) {
        internal val full: String
            get() = logs.joinToString("\n") { "[${it.tag}] ${it.message}" }
        val clipboardPayload: ClipboardPayload
            get() = tailWithinByteLimit(full)
    }
}
