package com.idfinance.logkmpanion.domain

import io.github.aakira.napier.LogLevel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LogKMPanionAntilogTest {

    private val logged = mutableListOf<Triple<LogType, String, String>>()
    private val antilog = LogKMPanionAntilog { type, tag, message -> logged += Triple(type, tag, message) }

    @Test
    fun level_isTheNapierOne_andAssertIsError() {
        LogLevel.entries.forEach { antilog.log(it, "Tag", null, it.name) }

        assertEquals(
            listOf(LogType.VERBOSE, LogType.DEBUG, LogType.INFO, LogType.WARN, LogType.ERROR, LogType.ERROR),
            logged.map { it.first },
        )
    }

    @Test
    fun throwable_isAppendedToTheMessage() {
        antilog.log(LogLevel.ERROR, "Tag", IllegalStateException("boom"), "failed")

        val message = logged.single().third
        assertTrue(message.startsWith("failed\n"))
        assertTrue("boom" in message)
    }

    @Test
    fun missingTag_isTheDefaultOne() {
        antilog.log(LogLevel.INFO, null, null, "message")

        assertEquals("App", logged.single().second)
    }

    @Test
    fun emptyLine_isNotSaved() {
        antilog.log(LogLevel.INFO, "Tag", null, null)
        antilog.log(LogLevel.INFO, "Tag", null, "")

        assertTrue(logged.isEmpty())
    }
}
