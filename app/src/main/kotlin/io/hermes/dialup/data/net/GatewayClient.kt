package io.hermes.dialup.data.net

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.SerialName
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.*
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.Request.Builder
import okhttp3.Response
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet
import kotlin.coroutines.coroutineContext

/**
 * Gateway WebSocket client that wraps OkHttp's WebSocket.
 * 
 * Implements JSON-RPC 2.0 protocol over WebSocket with the Hermes-Dialup gateway.
 */
class GatewayClient(private val okHttpClient: okhttp3.OkHttpClient) {
    
    /** Maps request ID to callback continuation for thread-safe response handling. */
    private val requestMap = ConcurrentHashMap<String, suspend (Any) -> Unit>()
    
    /** Thread-safe set of active callbacks. */
    private val callbacks = CopyOnWriteArraySet<WsCallback>()
    
    var isConnected: Boolean = false
        private set
    
    /**
     * Connect to the gateway WebSocket endpoint with authentication ticket.
     * 
     * @param wsUrl Base WebSocket URL (e.g., "ws://host:port/api/ws")
     * @param ticket Single-use authentication ticket from TicketClient
     * @param callback WsCallback implementation for handling events
     */
    fun connect(wsUrl: String, ticket: String, callback: WsCallback) {
        callbacks.add(callback)
        
        // Build WebSocket URL with query parameters
        val wsRequest = Builder()
            .url("$wsUrl?ticket=$ticket")
            .addHeader("Connection", "Upgrade")
            .addHeader("Sec-WebSocket-Key", generateRandomKey())
            .addHeader("Sec-WebSocket-Version", "13")
            .build()
        
        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                isConnected = true
                callbacks.forEach { it.onOpen() }
                
                webSocket.send(buildHeartbeatJson(java.util.UUID.randomUUID().toString()))
            }
            
            override fun onMessage(webSocket: WebSocket, text: String) {
                val jsonElement = Json.Default.parseToJsonElement(text)
                when (jsonElement) {
                    is JsonObject -> {
                        // JSON-RPC 2.0 envelope
                        if (jsonElement.containsKey("id")) {
                            val id = extractId(jsonElement)
                            callbacks.forEach { it.onResponse(id, jsonElement) }
                        } else if (jsonElement.containsKey("method")) {
                            // Server-pushed event (no ID)
                            val method = jsonElement["method"]?.jsonPrimitive?.content ?: ""
                            val paramsJson = jsonElement["params"] ?: JsonNull
                            callbacks.forEach { it.onEvent(method, paramsJson) }
                        } else {
                            // JSON-RPC response with result/error
                            val result = jsonElement["result"]?.jsonPrimitive?.content ?: ""
                            if (result.isNotEmpty()) {
                                callbacks.forEach { 
                                    it.onResponse(
                                        jsonElement["id"]?.jsonPrimitive?.content ?: "", 
                                        jsonElement["result"] ?: JsonNull
                                    ) 
                                }
                            }
                        }
                    }
                    is JsonPrimitive -> {
                        // Primitives handled in onEvent handler
                        callbacks.forEach { it.onResponse("", jsonElement) }
                    }
                    is JsonArray -> {
                        // Arrays forwarded as events
                        callbacks.forEach { it.onEvent("unknown", jsonElement) }
                    }
                    else -> {
                        // Other JsonElement types - forward as events
                        callbacks.forEach { it.onEvent("unknown", jsonElement) }
                    }
                }
            }
            
            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                callbacks.forEach { it.onClosed(code, reason) }
            }
            
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                callbacks.forEach { it.onError(t) }
            }
        }
        
        okHttpClient.newWebSocket(wsRequest, listener)
    }
    
    /**
     * Send a JSON-RPC 2.0 request to the gateway.
     * 
     * @param method Method name (e.g., "session.list_all")
     * @param params Parameters as a map (can be null for no params)
     * @param id Unique request ID
     */
    fun send(method: String, params: Map<String, Any>?, id: String): RpcRequest {
        val request = RpcRequest.create(id, method, params)
        return request
    }
    
    /**
     * Send a heartbeat (ping) request.
     */
    fun ping(id: String = java.util.UUID.randomUUID().toString()): String {
        return buildHeartbeatJson(id)
    }
    
    private fun onEvent(method: String, params: JsonElement) = Unit
    
    private fun extractId(jsonElement: JsonObject): String {
        return jsonElement["id"]?.jsonPrimitive?.content ?: ""
    }
    
    private fun generateRandomKey(): String {
        return "x".repeat(16) + java.util.UUID.randomUUID().toString()
    }
}

/**
 * Default WebSocket callback implementation with logging.
 */
class DefaultWsCallback : WsCallback {
    override fun onOpen() = println("[WS] Connection opened")
    
    override fun onEvent(method: String, params: JsonElement) {
        println("[WS] Event: method=$method")
        if (params != null && params is JsonObject) {
            println("  Params: ${params.keys.joinToString(" | ") { "${it}=${params[it]}" }}")
        }
    }
    
    override fun onResponse(id: String, result: JsonElement) {
        val preview = result.toString().substring(0, Math.min(200, result.toString().length))
        println("[WS] Response $id: $preview")
    }
    
    override fun onError(t: Throwable) = println("[WS] Error: ${t.message}")
    
    override fun onClosed(code: Int, reason: String) = 
        println("[WS] Closed: code=$code, reason=$reason")
}

/**
 * Build a heartbeat JSON-RPC 2.0 string.
 */
fun buildHeartbeatJson(id: String): String {
    return """{"jsonrpc":"2.0","method":"ping","params":{},"id":"$id"}"""
}
