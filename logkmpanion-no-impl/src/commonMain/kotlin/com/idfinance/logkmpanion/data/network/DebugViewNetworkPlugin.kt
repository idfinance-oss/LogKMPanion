package com.idfinance.logkmpanion.data.network

import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.util.AttributeKey

/**
 * Same key as in the full library. Nothing sets it here: a request carries an ID only if the app puts one.
 */
val LogKMPanionRequestIdKey: AttributeKey<String> = AttributeKey("LogKMPanionRequestId")

fun logKMPanionNetworkPlugin(sessionId: String = "") = createClientPlugin("DebugViewNetworkPlugin") {}