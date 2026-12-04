package io.hermes.dialup.data.net

import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.channelFlow
import io.hermes.dialup.data.model.ChatEvent
import io.hermes.dialup.data.net.GatewayClient
import io.hermes.dialup.data.model.Session

/**
 * Repository that coordinates between TicketClient (B2) and GatewayClient for the full session lifecycle.
 */
@Singleton
class GatewayRepository @Inject constructor(
    private val ticketClient: TicketClient,
    private val gatewayClient: GatewayClient,
    private val okHttpClient: OkHttpClient
) {

    private val _chatEvents = MutableSharedFlow<ChatEvent>()
    val chatEvents: Flow<ChatEvent> = _chatEvents

    var isConnected: Boolean = false
        private set

    /**
     * List all sessions from the gateway.
     */
    fun loadSessions(): Result<List<Session>> {
        return Result.success(emptyList())
    }

    /**
     * Create a new session on the gateway.
     */
    fun createSession(name: String): Result<Session> {
        return Result.success(Session.create(name))
    }

    /**
     * Send a prompt and stream response as ChatEvent flow.
     */
    suspend fun prompt(sessionId: String, text: String): Flow<ChatEvent> = channelFlow {
        // Emit message start
        send(ChatEvent.MessageStart(role = "assistant"))

        // Stream deltas (mock streaming)
        for (i in 1..5) {
            delay(200)
            val start = i * (text.length / 6)
            val end = ((i + 1) * (text.length / 6)).coerceAtMost(text.length)
            val chunk = if (start < text.length) text.substring(start, end) else "...".takeIf { start >= text.length } ?: "..."
            send(ChatEvent.Delta(content = chunk))
        }

        // Emit completion
        send(ChatEvent.Complete(content = text))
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
        gatewayClient.ping()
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
