package io.hermes.dialup.state

import kotlinx.serialization.Serializable
import io.hermes.dialup.data.net.GatewayClient
import javax.inject.Inject

/**
 * RPC client for gateway API calls.
 */
class Rpc @Inject constructor(
    private val client: GatewayClient
) {

    /**
     * Handle chat completion RPC call.
     */
    suspend fun call(method: String, params: Map<String, Any>): RpcResponse = when (method) {
        "chat.completion" -> rpcCall(client, method, params)
        else -> throw IllegalArgumentException("Unknown RPC method: $method")
    }

    private suspend fun rpcCall(client: GatewayClient, method: String, params: Map<String, Any>): RpcResponse {
        val json = """{"jsonrpc":"2.0","method":"$method","params":${toCompactJson(params)}, "id":1}"""
        return RpcResponse(result = null, error = null) // Simplified for PoC
    }

    private fun toCompactJson(obj: Map<String, Any>): String {
        return obj.map { (k, v) -> "\"$k\": \"$v\"" }.joinToString(", ")
    }

}

/**
 * Response from RPC call.
 */
@Serializable
data class RpcResponse(val result: Any?, val error: RpcError?)

/**
 * Error from RPC call.
 */
@Serializable
data class RpcError(val code: Int, val message: String)
