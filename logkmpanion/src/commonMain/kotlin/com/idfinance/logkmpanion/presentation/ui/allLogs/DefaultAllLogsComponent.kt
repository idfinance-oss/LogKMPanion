package com.idfinance.logkmpanion.presentation.ui.allLogs

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnStart
import com.arkivanov.essenty.lifecycle.doOnStop
import com.idfinance.logkmpanion.domain.LogType
import com.idfinance.logkmpanion.domain.addToLogKMPanion
import com.idfinance.logkmpanion.domain.usecase.ClearLogsUseCase
import com.idfinance.logkmpanion.domain.usecase.GetAllLogsFlowUseCase
import com.idfinance.logkmpanion.presentation.extensions.disposableScope
import com.idfinance.logkmpanion.presentation.ui.RequestIdFilter
import com.idfinance.logkmpanion.presentation.ui.filterByRequestId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class DefaultAllLogsComponent(
    context: ComponentContext,
    getAllLogsFlowUseCase: GetAllLogsFlowUseCase,
    private val clearLogsUseCase: ClearLogsUseCase,
    private val logSharer: LogSharer,
    private val requestIdFilter: RequestIdFilter,
    private val logLevelFilter: LogLevelFilter,
) : AllLogsComponent,
    ComponentContext by context,
    CoroutineScope by context.disposableScope() {

    private val _model = MutableValue(AllLogsComponent.Model())
    override val model: Value<AllLogsComponent.Model> = _model
    override val requestIdQuery: StateFlow<String> = requestIdFilter.query
    override val minLevel: StateFlow<LogType> = logLevelFilter.minLevel

    init {
        val logsFlow = getAllLogsFlowUseCase()
        var logsFlowJob: Job? = null
        lifecycle.doOnStart {
            logsFlowJob = launch {
                combine(logsFlow, requestIdFilter.query, logLevelFilter.minLevel) { logs, query, minLevel ->
                    AllLogsComponent.Model(
                        logs = logs.list,
                        visibleLogs = logs.list
                            .filterByMinLevel(minLevel)
                            .filterByRequestId(query) { it.message },
                    )
                }.flowOn(Dispatchers.Default)
                    .collectLatest { _model.value = it }
            }
        }
        lifecycle.doOnStop {
            logsFlowJob?.cancel()
        }
    }

    override fun clearLogs() {
        launch { clearLogsUseCase() }
    }

    override fun filterByRequestId(query: String) {
        requestIdFilter.set(query)
    }

    override fun filterByMinLevel(minLevel: LogType) {
        logLevelFilter.set(minLevel)
    }

    override fun shareFullLog() {
        launch {
            try {
                val content = withContext(Dispatchers.Default) { _model.value.full }
                logSharer.shareAsFile(content, "logkmpanion-logs.txt")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                addToLogKMPanion(
                    type = LogType.ERROR,
                    tag = "LogKMPanion",
                    message = "Failed to share log file: ${e.message ?: e::class.simpleName}",
                )
            }
        }
    }
}
