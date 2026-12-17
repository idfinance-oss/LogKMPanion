package com.idfinance.logkmpanion.presentation.ui.allLogs

import com.idfinance.logkmpanion.data.model.Log
import com.idfinance.logkmpanion.domain.LogType
import com.idfinance.logkmpanion.domain.logLevels
import kotlin.test.Test
import kotlin.test.assertEquals

class LogLevelFilterTest {

    private val logs = logLevels.map { Log(message = it.name, type = it) }

    private fun visible(minLevel: LogType) = logs.filterByMinLevel(minLevel).map { it.message }

    @Test
    fun levels_goFromVerboseToErrorWithoutTheDeprecatedDefault() {
        assertEquals(listOf("VERBOSE", "DEBUG", "INFO", "WARN", "ERROR"), logLevels.map { it.name })
    }

    @Test
    fun verbose_keepsEveryLine() {
        assertEquals(logs.map { it.message }, visible(LogType.VERBOSE))
    }

    @Test
    fun minLevel_keepsTheLevelItselfAndMoreSevereOnes() {
        assertEquals(listOf("INFO", "WARN", "ERROR"), visible(LogType.INFO))
    }

    @Test
    fun error_keepsOnlyErrors() {
        assertEquals(listOf("ERROR"), visible(LogType.ERROR))
    }

    @Test
    fun filter_showsEverythingUntilALevelIsSet() {
        val filter = LogLevelFilter()
        assertEquals(LogType.VERBOSE, filter.minLevel.value)

        filter.set(LogType.WARN)
        assertEquals(LogType.WARN, filter.minLevel.value)
    }
}
