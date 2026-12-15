package com.idfinance.logkmpanion.presentation.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class RequestIdFilterTest {

    private val lines = listOf(
        "--> GET /profile [id=1a2b3c4d]",
        "<-- 200 /profile [id=1a2b3c4d]",
        "--> POST /graphql [id=9f8e7d6c]",
        "app started",
    )

    @Test
    fun emptyQuery_keepsEveryLine() {
        assertEquals(lines, lines.filterByRequestId("") { it })
    }

    @Test
    fun blankQuery_keepsEveryLine() {
        assertEquals(lines, lines.filterByRequestId("   ") { it })
    }

    @Test
    fun query_keepsOnlyLinesWithTheId() {
        assertEquals(lines.take(2), lines.filterByRequestId("1a2b3c4d") { it })
    }

    @Test
    fun query_ignoresCase() {
        assertEquals(lines.take(2), lines.filterByRequestId("1A2B3C4D") { it })
    }

    @Test
    fun pastedQuery_ignoresSurroundingWhitespace() {
        assertEquals(listOf(lines[2]), lines.filterByRequestId(" 9f8e7d6c\n") { it })
    }

    @Test
    fun partialId_matchesLinesContainingIt() {
        assertEquals(lines.take(2), lines.filterByRequestId("1a2b") { it })
    }

    @Test
    fun unknownId_keepsNothing() {
        assertEquals(emptyList(), lines.filterByRequestId("ffffffff") { it })
    }

    @Test
    fun filter_matchesTheSelectedField() {
        val ids = listOf("1a2b3c4d" to "GET", "9f8e7d6c" to "POST")
        assertEquals(listOf(ids[1]), ids.filterByRequestId("9f8e") { it.first })
    }

    @Test
    fun set_publishesTheQuery() {
        val filter = RequestIdFilter()
        filter.set("1a2b3c4d")
        assertEquals("1a2b3c4d", filter.query.value)
    }
}
