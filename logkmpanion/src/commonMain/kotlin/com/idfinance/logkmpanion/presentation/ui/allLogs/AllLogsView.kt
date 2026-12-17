package com.idfinance.logkmpanion.presentation.ui.allLogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.idfinance.logkmpanion.data.model.Log
import com.idfinance.logkmpanion.data.model.level
import com.idfinance.logkmpanion.domain.LogType
import com.idfinance.logkmpanion.domain.addToLogKMPanion
import com.idfinance.logkmpanion.presentation.ui.RequestIdSearchField
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Composable
internal fun AllLogsView(component: AllLogsComponent) {
    val model by component.model.subscribeAsState()
    val requestIdQuery by component.requestIdQuery.collectAsState()
    val minLevel by component.minLevel.collectAsState()
    val state = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(model.visibleLogs.size) {
        state.animateScrollToItem(maxOf(model.visibleLogs.size - 1, 0))
    }
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            Column {
                RequestIdSearchField(requestIdQuery, component::filterByRequestId)
                LogLevelSelector(minLevel, component::filterByMinLevel)
            }
        },
        floatingActionButton = { FloatingActionButtons(component, snackbarHostState) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        LazyColumn(
            state = state,
            modifier = Modifier.padding(padding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(model.visibleLogs) { index, it ->
                Text(
                    getAttributedLog(it),
                    color = if (it.level == LogType.ERROR) MaterialTheme.colorScheme.error else LocalContentColor.current,
                    fontSize = TextUnit(12F, TextUnitType.Sp),
                )
                if (index < model.visibleLogs.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 1.dp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingActionButtons(component: AllLogsComponent, snackbarHostState: SnackbarHostState) {
    val model by component.model.subscribeAsState()
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FloatingActionButton(onClick = component::clearLogs) {
            Icon(Icons.Default.Delete, null)
        }
        FloatingActionButton(onClick = {
            scope.launch {
                copyLogsAndNotify(
                    payload = model.clipboardPayload,
                    clipboardManager = clipboardManager,
                    snackbarHostState = snackbarHostState,
                    onShareConfirmed = component::shareFullLog,
                )
            }
        }) {
            Icon(Icons.Default.ContentCopy, null)
        }
    }
}

private suspend fun copyLogsAndNotify(
    payload: ClipboardPayload,
    clipboardManager: ClipboardManager,
    snackbarHostState: SnackbarHostState,
    onShareConfirmed: () -> Unit,
) {
    try {
        clipboardManager.setText(AnnotatedString(payload.text))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        addToLogKMPanion(
            type = LogType.ERROR,
            tag = "LogKMPanion",
            message = "Failed to copy logs to clipboard: ${e.message ?: e::class.simpleName}",
        )
    }
    if (payload.wasTruncated) {
        val result = snackbarHostState.showSnackbar(
            message = "Copied last 512 KB. Share full log as file?",
            actionLabel = "Share",
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) onShareConfirmed()
    } else {
        snackbarHostState.showSnackbar("Logs copied")
    }
}

@OptIn(ExperimentalTime::class)
@Composable
private fun getAttributedLog(log: Log): AnnotatedString {
    val time = Instant.fromEpochMilliseconds(log.time)
        .toLocalDateTime(TimeZone.currentSystemDefault()).time
    val formattedTime = "${time.hour}:${time.minute}:${time.second}"
    val prefix = "${log.level.name} [${log.tag}]"
    val builder = AnnotatedString.Builder("$prefix[$formattedTime] ${log.message}")
    builder.addStyle(SpanStyle(MaterialTheme.colorScheme.primary), 0, prefix.length)
    return builder.toAnnotatedString()
}
