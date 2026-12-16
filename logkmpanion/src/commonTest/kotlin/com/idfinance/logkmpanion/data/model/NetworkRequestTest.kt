package com.idfinance.logkmpanion.data.model

import kotlin.test.Test
import kotlin.test.assertEquals

class NetworkRequestTest {

    @Test
    fun shownId_isTheSavedId() {
        val request = NetworkRequest().apply {
            _id = "1a2b3c4d-0000-0000-0000-000000000000"
            displayId = "my-id"
        }
        assertEquals("my-id", request.shownId)
    }

    @Test
    fun shownId_ofAnOldRecord_isTheShortUuid() {
        val request = NetworkRequest().apply { _id = "1a2b3c4d-0000-0000-0000-000000000000" }
        assertEquals("1a2b3c4d", request.shownId)
    }
}
