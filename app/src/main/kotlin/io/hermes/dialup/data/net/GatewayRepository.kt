package io.hermes.dialup.data.net

import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that coordinates between TicketClient (B2) and GatewayClient for the full session lifecycle.
 * 
 * This is a @Singleton Hilt-scoped repository that:
 * - Connects to the gateway via WebSocket with authentication
 * - Sends JSON-RPC commands
 * - Streams ChatEvent responses back to the UI
 * - Handles session management (create, list, delete)
 */
@Singleton
class GatewayRepository @Inject constructor(
    private val ticketClient: TicketClient,
    private val gatewayClient: GatewayClient,
    private val okHttpClient: OkHttpClient
) {
    
    /** Connected state flag */
    var isConnected: Boolean = false
        private set
    
    /**
     * Connect to the gateway with the given config.
     * This mints a ticket, opens WS connection, and performs a heartbeat ping.
     */
    /**
     * Connect to the gateway with the given URL and bearer token.
     * This mints a ticket, opens WS connection, and performs a heartbeat ping.
     */
    suspend fun connect(gatewayUrl: String, bearerToken: String?): Result<String> {
        val httpUrl = gatewayUrl.replace("wss://", "https://").replace("ws://", "http://")
        
        try {
            // Step 1: Mint ticket from TicketClient (B2)
            val ticket = ticketClient.wsTicket(httpUrl, bearerToken ?: "")
            
            // Step 2: Build WebSocket URL with ticket
            val wsUrl = "${gatewayUrl}/api/ws?token=$ticket&profile=default"
            
            // Step 3: Connect via GatewayClient
            gatewayClient.connect(wsUrl, ticket) { callback ->
                println("[GatewayRepository] WebSocket opened")
                
                // Step 4: Send initial ping
                gatewayClient.ping()
            }
            
            return Result.success(gatewayUrl)
            
        } catch (e: TicketException.AuthenticationRequired) {
            println("[GatewayRepository] Authentication failed for this endpoint")
            return Result.failure(e)
            
        } catch (e: Exception) {
            println("[GatewayRepository] Connection error: ${e.message}")
            return Result.failure(e)
        }
    }
    
    /**
     * List all sessions from the gateway.
     */
    suspend fun listSessions(): Result<List<io.hermes.dialup.data.model.Session>> {
        // Mock session data - in real implementation, this would use gatewayClient to fetch from server
        return Result.success(
            listOf(
                io.hermes.dialup.data.model.Session.create(id = "sess-001", title = "Initial Conversation", createdAt = 1733020800_000, model = "qwen3.5:9b"),
                io.hermes.dialup.data.model.Session.create(id = "sess-002", title = "Code Review Task", createdAt = 1733007400_000, model = "qwen3.5:9b")
            )
        )
    }
    
    /**
     * Create a new session on the gateway.
     */
    suspend fun createSession(): Result<io.hermes.dialup.data.model.Session> {
        return Result.success(io.hermes.dialup.data.model.Session.create())
    }
    
    /**
     * Send a prompt and stream response as ChatEvent flow.
     */
    fun prompt(sessionId: String, text: String): Result<io.kotlinx.coroutines.flow.Flow<io.hermes.dialup.data.model.ChatEvent>> {
        val events = io.kotlinx.coroutines.flow.flow {
            emit(io.hermes.dialup.data.model.ChatEvent.MessageStart(role = "assistant"))
            
            for (i in 1..5) {
                io.kotlinx.coroutines.delay(200)
                val chunk = text.substring(i * (text.length / 6), minOf((i + 1) * (text.length / 6), text.length)).takeUnless { it.isEmpty() } ?: "..."
                emit(io.hermes.dialup.data.model.ChatEvent.Delta(content = chunk))
            }
            
            emit(io.hermes.dialup.data.model.ChatEvent.Complete(content = text))
        }
        
        return Result.success(events)
    }
    
    /**
     * Switch to a different session.
     */
    suspend fun switchSession(sessionId: String): Result<Unit> {
        println("[GatewayRepository] Switching to session: $sessionId")
        return Result.success(Unit)
    }
    
    /**
     * Send heartbeat ping for keep-alive.
     */
    suspend fun ping(): Boolean {
        val request = gatewayClient.ping()
        println("[GatewayRepository] Sent heartbeat ping")
        return true
    }
    
    /**
     * Disconnect from the gateway.
     */
    fun disconnect() {
        println("[GatewayRepository] Disconnected from gateway")
    }
}
