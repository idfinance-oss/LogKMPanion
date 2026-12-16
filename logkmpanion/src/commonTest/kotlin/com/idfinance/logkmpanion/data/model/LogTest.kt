package com.idfinance.logkmpanion.data.model

import com.idfinance.logkmpanion.domain.LogType
import com.idfinance.logkmpanion.domain.logLevels
import kotlin.test.Test
import kotlin.test.assertEquals

class LogTest {

    @Test
    fun level_isTheOneTheLineWasWrittenWith() {
        assertEquals(logLevels, logLevels.map { Log(type = it).level })
    }

    @Test
    @Suppress("DEPRECATION")
    fun level_ofTheDeprecatedDefault_isDebug() {
        assertEquals(LogType.DEBUG, Log(type = LogType.DEFAULT).level)
    }

    @Test
    fun level_ofAnOldRecord_comesFromTheErrorFlag() {
        assertEquals(LogType.ERROR, Log().apply { isError = true }.level)
        assertEquals(LogType.DEBUG, Log().level)
    }
}
