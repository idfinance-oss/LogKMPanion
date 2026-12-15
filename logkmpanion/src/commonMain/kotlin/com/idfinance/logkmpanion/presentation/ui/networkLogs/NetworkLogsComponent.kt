package com.idfinance.logkmpanion.presentation.ui.networkLogs

import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.Value
import com.idfinance.logkmpanion.presentation.ui.ModalComponent
import com.idfinance.logkmpanion.data.model.GroupedNetworkLogs
import kotlinx.coroutines.flow.StateFlow

internal interface NetworkLogsComponent {
    /**
     *
     */
    val model: Value<Model>

    val modal: Value<ChildSlot<*, ModalComponent>>

    val requestIdQuery: StateFlow<String>

    /**
     *
     */
    fun clearLogs()

    fun openRequestDetails(id: String)

    fun filterByRequestId(query: String)

    data class Model(val logs: List<GroupedNetworkLogs> = emptyList())
}