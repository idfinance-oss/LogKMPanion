package com.idfinance.logkmpanion.data.network

import com.benasher44.uuid.uuid4
import com.idfinance.logkmpanion.domain.handleError
import com.idfinance.logkmpanion.domain.handleResponse
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.observer.ResponseHandler
import io.ktor.client.plugins.observer.ResponseObserver
import io.ktor.client.request.HttpSendPipeline
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.util.AttributeKey
import io.ktor.util.date.getTimeMillis

/**
 * The ID LogKMPanion shows for a request and filters by.
 *
 * To use your own ID, put it under this key before the request is sent, e.g. in `onRequest`
 * of your own plugin. Otherwise this plugin sets a short generated ID. Read it from the request
 * attributes to print the same ID in your own logs.
 */
val LogKMPanionRequestIdKey: AttributeKey<String> = AttributeKey("LogKMPanionRequestId")

internal val requestIdKey = AttributeKey<String>("RequestID")
internal val requestStartKey = AttributeKey<Long>("RequestStart")

private const val GENERATED_DISPLAY_ID_LENGTH = 8

private fun getRequestId() = uuid4().toString()

fun logKMPanionNetworkPlugin(sessionId: String = uuid4().toString()) =
    createClientPlugin("DebugViewNetworkPlugin") {
        client.sendPipeline.intercept(HttpSendPipeline.Monitoring) {
            val requestId = getRequestId()
            val displayId = context.attributes.computeIfAbsent(LogKMPanionRequestIdKey) {
                requestId.take(GENERATED_DISPLAY_ID_LENGTH)
            }
            context.attributes.put(requestIdKey, requestId)
            context.attributes.put(requestStartKey, getTimeMillis())
            logRequest(sessionId, displayId, context)

            try {
                proceed()
            } catch (t: Throwable) {
                handleError(requestId, t.message)
                throw t
            }
        }

        val observer: ResponseHandler = observer@{ response ->
            val uuid = response.request.attributes[requestIdKey]
            val requestStart = response.request.attributes[requestStartKey]
            val statusCode = response.status.value
            val body = response.bodyAsText()
            val responseTime = response.responseTime
            val duration = responseTime.timestamp - requestStart
            val headers = response.headers.entries().map { "${it.key}=${it.value.joinToString()}" }
            handleResponse(uuid, statusCode, headers, body, responseTime, duration)
        }

        ResponseObserver.install(ResponseObserver.prepare { onResponse(observer) }, client)
    }
