package com.idfinance.logkmpanion.presentation.ui.root

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import com.idfinance.logkmpanion.ServiceLocator
import com.idfinance.logkmpanion.presentation.extensions.disposableScope
import com.idfinance.logkmpanion.presentation.ui.RequestIdFilter
import com.idfinance.logkmpanion.presentation.ui.allLogs.LogLevelFilter
import com.idfinance.logkmpanion.presentation.ui.allLogs.LogSharer
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.Serializable

internal class DefaultRootComponent(
    context: ComponentContext,
    private val logSharer: LogSharer,
    private val onClose: () -> Unit,
) : RootComponent,
    ComponentContext by context,
    CoroutineScope by context.disposableScope() {

    private val navigation = StackNavigation<Config>()

    private val requestIdFilter = RequestIdFilter()
    private val logLevelFilter = LogLevelFilter()

    private val stack = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialStack = { listOf(Config.AllLogs) },
        childFactory = { config, context ->
            when (config) {
                Config.AllLogs -> {
                    val component = ServiceLocator.getAllLogsComponent(
                        context,
                        logSharer,
                        requestIdFilter,
                        logLevelFilter,
                    )
                    RootComponent.Child.AllLogs(component)
                }

                Config.NetworkLogs -> {
                    val component = ServiceLocator.getNetworkLogsComponent(context, requestIdFilter)
                    RootComponent.Child.NetworkLogs(component)
                }

                Config.Environment -> {
                    val component = ServiceLocator.getEnvironmentComponent(context)
                    if (component != null) {
                        RootComponent.Child.Environment(component)
                    } else {
                        val fallback = ServiceLocator.getAllLogsComponent(
                            context,
                            logSharer,
                            requestIdFilter,
                            logLevelFilter,
                        )
                        RootComponent.Child.AllLogs(fallback)
                    }
                }
            }
        }
    )

    override val childStack: Value<ChildStack<*, RootComponent.Child>> = stack

    override val isEnvironmentAvailable: Boolean = ServiceLocator.isEnvironmentAvailable

    override fun close() {
        onClose()
    }

    override fun openAllLogs() {
        navigation.replaceAll(Config.AllLogs)
    }

    override fun openNetworkLogs() {
        navigation.replaceAll(Config.NetworkLogs)
    }

    override fun openEnvironment() {
        navigation.replaceAll(Config.Environment)
    }

    @Serializable
    private sealed interface Config {
        @Serializable
        data object AllLogs : Config

        @Serializable
        data object NetworkLogs : Config

        @Serializable
        data object Environment : Config
    }
}
