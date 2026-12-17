package com.idfinance.logkmpanion.presentation.ui.allLogs

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.idfinance.logkmpanion.domain.LogType
import com.idfinance.logkmpanion.domain.logLevels

@Composable
internal fun LogLevelSelector(minLevel: LogType, onSelect: (LogType) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Min level", style = MaterialTheme.typography.labelMedium)
        logLevels.forEach { level ->
            FilterChip(
                selected = level == minLevel,
                onClick = { onSelect(level) },
                label = { Text(level.name.lowercase().replaceFirstChar(Char::uppercase)) },
            )
        }
    }
}
