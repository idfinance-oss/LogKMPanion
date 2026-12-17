package com.idfinance.logkmpanion.presentation.ui.networkLogs

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnStart
import com.arkivanov.essenty.lifecycle.doOnStop
import com.idfinance.logkmpanion.presentation.ui.ModalComponent
import com.idfinance.logkmpanion.ServiceLocator
import com.idfinance.logkmpanion.data.model.GroupedNetworkLogs
import com.idfinance.logkmpanion.data.model.shownId
import com.idfinance.logkmpanion.domain.usecase.ClearNetworkLogsUseCase
import com.idfinance.logkmpanion.domain.usecase.GetNetworkLogsFlowUseCase
import com.idfinance.logkmpanion.presentation.extensions.disposableScope
import com.idfinance.logkmpanion.presentation.ui.RequestIdFilter
import com.idfinance.logkmpanion.presentation.ui.filterByRequestId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

internal class DefaultNetworkLogsComponent(
    context: ComponentContext,
    getNetworkLogsFlowUseCase: GetNetworkLogsFlowUseCase,
    private val clearLogsUseCase: ClearNetworkLogsUseCase,
    private val requestIdFilter: RequestIdFilter,
) : NetworkLogsComponent,
    ComponentContext by context,
    CoroutineScope by context.disposableScope() {

    private val _model = MutableValue(NetworkLogsComponent.Model())
    override val model: Value<NetworkLogsComponent.Model> = _model

    override val requestIdQuery: StateFlow<String> = requestIdFilter.query

    private val modalNavigation = SlotNavigation<NetworkLogDetailsConfig>()

    override val modal: Value<ChildSlot<*, ModalComponent>> = childSlot(
        source = modalNavigation,
        serializer = NetworkLogDetailsConfig.serializer(),
        handleBackButton = true
    ) { config, context ->
        ServiceLocator.getNetworkLogDetailsComponent(
            id = config.id,
            context = context,
            onDismiss = modalNavigation::dismiss,
            onFilterByRequestId = { requestId ->
                modalNavigation.dismiss()
                filterByRequestId(requestId)
            },
        )
    }

    init {
        val logsFlow = getNetworkLogsFlowUseCase()
        var logsFlowJob: Job? = null
        lifecycle.doOnStart {
            logsFlowJob = launch {
                logsFlow.combine(requestIdFilter.query) { groups, query -> groups.matching(query) }
                    .flowOn(Dispatchers.Default)
                    .collectLatest { _model.value = _model.value.copy(logs = it) }
            }
        }
        lifecycle.doOnStop {
            logsFlowJob?.cancel()
        }
    }

    override fun clearLogs() {
        launch { clearLogsUseCase() }
    }

    override fun openRequestDetails(id: String) {
        modalNavigation.activate(NetworkLogDetailsConfig(id))
    }

    override fun filterByRequestId(query: String) {
        requestIdFilter.set(query)
    }

    private fun List<GroupedNetworkLogs>.matching(query: String): List<GroupedNetworkLogs> {
        if (query.isBlank()) return this
        return mapNotNull { group ->
            val logs = group.logs.filterByRequestId(query) { it.shownId }
            if (logs.isEmpty()) null else GroupedNetworkLogs(group.sessionStartTime, logs)
        }
    }

    @Serializable
    private data class NetworkLogDetailsConfig(val id: String)
}