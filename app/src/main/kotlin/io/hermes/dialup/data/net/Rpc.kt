package io.hermes.dialup.data.net

import kotlinx.serialization.*
import kotlinx.serialization.json.Json

/**
 * JSON-RPC 2.0 request envelope for serialization.
 */
@Serializable
data class RpcRequest(
    val id: String,
    val method: String,
    val params: JsonObject = emptyJsonObject()
) {
    companion object {
        /** Build a request from parts (JSON string representation). */
        fun create(id: String, method: String, params: Map<String, Any>? = null): RpcRequest {
            return RpcRequest(
                id = id,
                method = method,
                params = if (params.isNullOrEmpty()) emptyJsonObject() else JsonObject.fromMap(params ?: mapOf())
            )
        }
    }
}

/**
 * JSON-RPC 2.0 response envelope with optional result or error.
 */
@Serializable
data class RpcResponse(
    val id: String,
    @SerialName("result")
    val result: Any? = null,
    @SerialName("error")
    val error: RpcError? = null
)

/**
 * JSON-RPC error structure.
 */
@Serializable
data class RpcError(
    val code: Int,
    val message: String,
    val data: Any? = null
) {
    companion object {
        fun fromJsonElement(element: JsonElement): RpcError {
            val json = Json.decodeFromString(RpcError::class, element.toString())
            return json
        }
    }
}

/**
 * Server-pushed event types (JSON-RPC 2.0 with "method" and optional params).
 */
sealed class ServerEvent {
    abstract val method: String
    abstract val params: JsonObject?

    data class Ready(override val method: String = "gateway.ready", override val params: JsonObject? = null) : ServerEvent()
    data class SessionInfo(val sessionId: String, val title: String, val createdAt: Long, val model: String)(
        override val method: String = "session.info"
    ) : ServerEvent(method = method, params = JsonObject.fromMap(mapOf("sessionId" to sessionId, "title" to title, "createdAt" to createdAt, "model" to model)))
    data class MessageStart(override val method: String = "message.start", override val params: JsonObject? = null) : ServerEvent()
    data class Delta(override val method: String = "message.delta", val delta: String)(
        override val params: JsonObject = JsonObject.fromMap(mapOf("delta" to delta))
    ) : ServerEvent(method = method, params = params)
    data class MessageComplete(override val method: String = "message.complete", val content: String)(
        override val params: JsonObject = JsonObject.fromMap(mapOf("content" to content))
    ) : ServerEvent()
    data class ThinkingDelta(val thinking: String)(
        override val method: String = "thinking.delta",
        override val params: JsonObject = JsonObject.fromMap(mapOf("text" to thinking))
    ) : ServerEvent(method = method, params = params)
    data class SessionUsage(override val method: String = "session.usage", val prompt: Int = 0, val completion: Int = 0)(
        override val params: JsonObject = JsonObject.fromMap(mapOf("prompt" to prompt, "completion" to completion))
    ) : ServerEvent(method = method, params = params)
}

/**
 * WebSocket callback interface for gateway events.
 */
interface WsCallback {
    fun onOpen()
    fun onEvent(method: String, params: JsonElement)
    fun onResponse(id: String, result: JsonElement)
    fun onError(t: Throwable)
    fun onClosed(code: Int, reason: String)
}

/**
 * JSON-RPC 2.0 heartbeat command for keep-alive.
 */
fun heartbeatRequest(id: String): RpcRequest {
    return RpcRequest.create(
        id = id,
        method = "heartbeat",
        params = mapOf("json" to "{}")
    )
}

/**
 * Heartbeat JSON-RPC response type.
 */
@Serializable
data class HeartbeatResponse(
    val id: String,
    @SerialName("result")
    val pingedAt: Long = System.currentTimeMillis()
) {
    companion object {
        fun fromJsonElement(element: JsonElement): HeartbeatResponse {
            return Json.decodeFromString(HeartbeatResponse::class, element.toString())
        }
    }
}
