package io.hermes.dialup.data.net

import kotlinx.serialization.SerialName
import kotlinx.serialization.json.JsonElement

/**
 * Server-pushed event types for gateway streaming protocol.
 */
sealed class RpcEvent {
    abstract val method: String
    
    data class Ready(override val method: String = "gateway.ready") : RpcEvent()
    
    data class SessionInfo(
        override val method: String = "session.info",
        val sessionId: String,
        val title: String,
        val createdAt: Long,
        val model: String
    ) : RpcEvent()
    
    data class MessageStart(override val method: String = "message.start") : RpcEvent()
    
    data class Delta(
        override val method: String = "message.delta",
        val delta: String
    ) : RpcEvent()
    
    data class Complete(
        override val method: String = "message.complete",
        val content: String
    ) : RpcEvent()
    
    data class Thinking(
        override val method: String = "thinking.delta",
        val text: String
    ) : RpcEvent()
    
    data class Usage(
        override val method: String = "session.usage",
        val promptTokens: Int = 0,
        val completionTokens: Int = 0
    ) : RpcEvent()
}

/**
 * JSON-RPC 2.0 request envelope.
 */
data class RpcRequest(
    val id: String,
    val method: String,
    val params: Map<String, Any> = emptyMap()
) {
    companion object {
        fun create(id: String, method: String, params: Map<String, Any>? = null): RpcRequest {
            return RpcRequest(
                id = id,
                method = method,
                params = params ?: emptyMap()
            )
        }
    }
}

/**
 * JSON-RPC 2.0 response envelope with optional result or error.
 */
data class RpcResponse(
    val id: String,
    @SerialName("result")
    val result: Any? = null,
    @SerialName("error")
    val error: RpcError? = null
) {
    companion object {
        fun create(id: String, result: Map<String, Any>? = null): RpcResponse {
            return RpcResponse(
                id = id,
                result = result,
                error = null
            )
        }
        
        fun error(id: String, code: Int, message: String): RpcResponse {
            return RpcResponse(
                id = id,
                error = RpcError(code, message)
            )
        }
    }
}

/**
 * JSON-RPC error structure.
 */
@SerialName("error")
data class RpcError(
    @SerialName("code")
    val code: Int,
    val message: String,
    val data: Any? = null
)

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
 * Build a heartbeat JSON-RPC request.
 */
fun heartbeatRequest(id: String): RpcRequest {
    return RpcRequest(
        id = id,
        method = "heartbeat",
        params = emptyMap()
    )
}
