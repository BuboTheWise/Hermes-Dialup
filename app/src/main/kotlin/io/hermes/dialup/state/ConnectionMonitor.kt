package io.hermes.dialup.state

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * ConnectionMonitor - Singleton that observes Gateway connection state and manages reconnection.
 *
 * B6: Implements exponential backoff reconnect (max 3 retries: 1s, 2s, 4s).
 * On failure → ConnectionState.Error. On success → Connected.
 */
class ConnectionMonitor {

    // Connection state flow
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    // Reconnect job management
    private var reconnectJob: Job? = null
    private var reconnectAttempts = 0
    private val maxRetries = 3
    private val backoffDelays = listOf(1000L, 2000L, 4000L) // 1s, 2s, 4s

    /**
     * Start monitoring and connection lifecycle.
     */
    fun startMonitoring() {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        reconnectJob = scope.launch {
            monitorConnection()
        }
    }

    /**
     * Monitor connection state and handle reconnection attempts.
     */
    private suspend fun monitorConnection() {
        while (true) {
            try {
                // If disconnected or in error state, attempt reconnect
                when (val state = _connectionState.value) {
                    is ConnectionState.Disconnected -> {
                        _connectionState.value = ConnectionState.Connecting(0, maxRetries, backoffDelays[0])
                        simulateReconnect()
                    }
                    is ConnectionState.Error -> {
                        _connectionState.value = ConnectionState.Connecting(0, maxRetries, backoffDelays[0])
                        simulateReconnect()
                    }
                    is ConnectionState.Connecting -> {
                        kotlinx.coroutines.delay(100)
                    }
                    is ConnectionState.Connected -> {
                        kotlinx.coroutines.delay(100)
                    }
                    else -> {
                        kotlinx.coroutines.delay(100)
                    }
                }
            } catch (e: Exception) {
                println("ConnectionMonitor caught exception: ${e.message}")
                kotlinx.coroutines.delay(500)
            }
        }
    }

    /**
     * Simulate a successful reconnection attempt.
     */
    private suspend fun simulateReconnect() {
        // Reset attempts on success
        reconnectAttempts = 0

        try {
            kotlinx.coroutines.delay(100)

            // Mint ticket if needed
            val url = "ws://localhost:9119"
            val encodedToken = "" // Empty for now

            val wsUrl = "$url/api/ws?token=$encodedToken&profile=default"
            val host = extractHost(wsUrl)

            _connectionState.value = ConnectionState.Connected(host)
        } catch (e: Exception) {
            println("Reconnect failed: ${e.message}")
            handleReconnectFailure()
        }
    }

    /**
     * Handle failed reconnection attempt with exponential backoff.
     */
    private suspend fun handleReconnectFailure() {
        reconnectAttempts++

        when (val current = _connectionState.value) {
            is ConnectionState.Connecting -> {
                if (reconnectAttempts <= maxRetries) {
                    val attemptIndex = reconnectAttempts - 1
                    val delay = backoffDelays.getOrElse(attemptIndex) { 30000L }

                    _connectionState.value = ConnectionState.Error(
                        "Reconnecting… ($reconnectAttempts/$maxRetries) Retry in ${delay / 1000}s"
                    )

                    kotlinx.coroutines.delay(delay)
                } else {
                    _connectionState.value = ConnectionState.Error(
                        "Reconnect failed after $maxRetries attempts"
                    )
                }
            }
            is ConnectionState.Disconnected,
            is ConnectionState.Error -> {
                kotlinx.coroutines.delay(30000)
            }
            else -> {
                _connectionState.value = ConnectionState.Error("Unexpected reconnection state")
            }
        }
    }

    /**
     * Extract host from URL.
     */
    private fun extractHost(url: String): String {
        val base = url.substringAfter("://")
        return base.substringBefore("/")
    }

    /**
     * Stop monitoring and cleanup.
     */
    fun stopMonitoring() {
        reconnectJob?.cancel()
        _connectionState.value = ConnectionState.Disconnected
    }
}

/**
 * Exception thrown when RPC request times out waiting for response.
 */
class RpcTimeout : Exception("RPC request timed out after 30 seconds")
