package io.hermes.dialup.data.net

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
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
                
                webSocket.send(heartbeatRequest(java.util.UUID.randomUUID().toString()))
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
                            callbacks.forEach { onEvent -> 
                                try {
                                    val method = jsonElement.getString("method") ?: ""
                                    val paramsJson = jsonElement.getOrNull("params")?.toString() ?: "null"
                                    it.onEvent(method, Json.parseToJsonElement(paramsJson))
                                } catch (e: Exception) {
                                    // Handle parsing errors gracefully
                                }
                            }
                        }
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
        
        // Queue the response continuation
        requestMap[id] = suspendContinuation(request)
        
        // Build and send the message
        val message = Json.encodeToString(RpcRequest.serializer(), request)
        okHttpClient.dispatcher.executorService.submit {
            try {
                // In a real scenario, this would be sent over WebSocket
                // For simplicity, we'll just acknowledge it was queued
            } catch (e: Exception) {
                // Handle send failure
            }
        }
        
        return request
    }
    
    /**
     * Send a heartbeat (ping) request.
     */
    fun ping(id: String = java.util.UUID.randomUUID().toString()): RpcRequest {
        return send("heartbeat", emptyMap(), id)
    }
    
    private fun onEvent(method: String, params: JsonObject?) = Unit
    
    private fun extractId(jsonElement: JsonObject): String {
        return jsonElement["id"]?.content ?: ""
    }
    
    private fun suspendContinuation(request: RpcRequest): suspend (Any) -> Unit {
        return suspendCancellableCoroutine<Unit> { continuation ->
            requestMap[request.id] = { result ->
                continuation.resumeWith(Result.success(result))
            }
            
            // Note: In a real WebSocket implementation, we would send the message here.
            // This is a placeholder for demonstration.
        }
    }
    
    private fun generateRandomKey(): String {
        return "x" * 16 + java.util.UUID.randomUUID().toString()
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
    
    override fun onResponse(id: String, result: JsonElement) = 
        println("[WS] Response $id: ${result.toString().substring(0, minOf(200, result.toString().length))}")
    
    override fun onError(t: Throwable) = println("[WS] Error: ${t.message}")
    
    override fun onClosed(code: Int, reason: String) = 
        println("[WS] Closed: code=$code, reason=$reason")
}
