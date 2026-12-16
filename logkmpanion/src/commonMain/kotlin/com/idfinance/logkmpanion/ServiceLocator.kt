package com.idfinance.logkmpanion

import com.arkivanov.decompose.ComponentContext
import com.idfinance.logkmpanion.data.model.Log
import com.idfinance.logkmpanion.data.model.NetworkRequest
import com.idfinance.logkmpanion.data.model.Request
import com.idfinance.logkmpanion.data.model.Response
import com.idfinance.logkmpanion.data.model.Session
import com.idfinance.logkmpanion.domain.environment.EnvironmentProvider
import com.idfinance.logkmpanion.domain.repository.LogRepository
import com.idfinance.logkmpanion.domain.usecase.ClearLogsUseCase
import com.idfinance.logkmpanion.domain.usecase.ClearNetworkLogsUseCase
import com.idfinance.logkmpanion.domain.usecase.GetAllLogsFlowUseCase
import com.idfinance.logkmpanion.domain.usecase.GetNetworkLogByIdFlowUseCase
import com.idfinance.logkmpanion.domain.usecase.GetNetworkLogsFlowUseCase
import com.idfinance.logkmpanion.domain.usecase.SaveErrorUseCase
import com.idfinance.logkmpanion.domain.usecase.SaveLogUseCase
import com.idfinance.logkmpanion.domain.usecase.SaveRequestUseCase
import com.idfinance.logkmpanion.domain.usecase.SaveResponseUseCase
import com.idfinance.logkmpanion.presentation.ui.RequestIdFilter
import com.idfinance.logkmpanion.presentation.ui.allLogs.DefaultAllLogsComponent
import com.idfinance.logkmpanion.presentation.ui.allLogs.LogLevelFilter
import com.idfinance.logkmpanion.presentation.ui.allLogs.LogSharer
import com.idfinance.logkmpanion.presentation.ui.environment.DefaultEnvironmentComponent
import com.idfinance.logkmpanion.presentation.ui.networkLogs.DefaultNetworkLogsComponent
import com.idfinance.logkmpanion.presentation.ui.networkLogs.details.DefaultNetworkLogDetailsComponent
import com.idfinance.logkmpanion.presentation.ui.root.DefaultRootComponent
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import kotlin.concurrent.Volatile

private const val REALM_SCHEMA_VERSION = 2L

internal object ServiceLocator {

    @Volatile
    var environmentProvider: EnvironmentProvider? = null

    val isEnvironmentAvailable: Boolean
        get() = environmentProvider != null

    val saveLogUseCase: SaveLogUseCase
        get() = SaveLogUseCase(repository)

    val saveRequestUseCase: SaveRequestUseCase
        get() = SaveRequestUseCase(repository)

    val saveResponseUseCase: SaveResponseUseCase
        get() = SaveResponseUseCase(repository)

    val saveErrorUseCase: SaveErrorUseCase
        get() = SaveErrorUseCase(repository)

    fun getRootComponent(context: ComponentContext, logSharer: LogSharer, onClose: () -> Unit) =
        DefaultRootComponent(context, logSharer, onClose)

    fun getAllLogsComponent(
        context: ComponentContext,
        logSharer: LogSharer,
        requestIdFilter: RequestIdFilter,
        logLevelFilter: LogLevelFilter,
    ) = DefaultAllLogsComponent(
        context,
        getAllLogsFlowUseCase,
        clearLogsUseCase,
        logSharer,
        requestIdFilter,
        logLevelFilter,
    )

    fun getEnvironmentComponent(context: ComponentContext) =
        environmentProvider?.let { DefaultEnvironmentComponent(context, it) }

    fun getNetworkLogsComponent(context: ComponentContext, requestIdFilter: RequestIdFilter) =
        DefaultNetworkLogsComponent(
            context,
            getNetworkLogsFlowUseCase,
            clearNetworkLogsUseCase,
            requestIdFilter,
        )

    fun getNetworkLogDetailsComponent(
        id: String,
        context: ComponentContext,
        onDismiss: () -> Unit,
        onFilterByRequestId: (String) -> Unit,
    ) = DefaultNetworkLogDetailsComponent(
        id,
        context,
        getNetworkLogByIdFlowUseCase,
        onDismiss,
        onFilterByRequestId,
    )

    private val getAllLogsFlowUseCase: GetAllLogsFlowUseCase
        get() = GetAllLogsFlowUseCase(repository)

    private val getNetworkLogsFlowUseCase: GetNetworkLogsFlowUseCase
        get() = GetNetworkLogsFlowUseCase(repository)

    private val clearLogsUseCase: ClearLogsUseCase
        get() = ClearLogsUseCase(repository)

    private val clearNetworkLogsUseCase: ClearNetworkLogsUseCase
        get() = ClearNetworkLogsUseCase(repository)

    private val getNetworkLogByIdFlowUseCase: GetNetworkLogByIdFlowUseCase
        get() = GetNetworkLogByIdFlowUseCase(repository)

    private val repository: LogRepository by lazy {
        com.idfinance.logkmpanion.data.repository.LogRepository(
            realm
        )
    }

    private val realm by lazy { Realm.open(realmConfiguration().build()) }
}

internal fun realmConfiguration(): RealmConfiguration.Builder =
    RealmConfiguration.Builder(
        schema = setOf(
            Log::class,
            NetworkRequest::class,
            Request::class,
            Response::class,
            Session::class
        )
    ).schemaVersion(REALM_SCHEMA_VERSION)
