package io.hermes.dialup.state

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ConnectionMonitor - Hilt @Singleton that observes ConnectionState and
 * triggers reconnect via GatewayConnectionStore on error/disconnect.
 *
 * B6 item 1:
 * - On Error/Disconnected → triggers reconnection via GatewayConnectionStore
 * - On Connected → no action needed (reconnect loop already cancelled)
 * - Connecting state → no action (reconnect in progress)
 */
@Singleton
class ConnectionMonitor @Inject constructor(
    private val connectionStore: GatewayConnectionStore
) {

    companion object {
        private const val TAG = "ConnectionMonitor"
    }

    private var reconnectJob: Job? = null
    private val connectionScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * Start observing ConnectionState and trigger reconnection on error/disconnect.
     */
    fun start() {
        reconnectJob = connectionScope.launch {
            connectionStore.state.collect { state ->
                when (state) {
                    ConnectionState.Disconnected -> {
                        connectionStore.scheduleReconnect()
                    }
                    is ConnectionState.Error -> {
                        connectionStore.scheduleReconnect()
                    }
                    is ConnectionState.Connecting -> {
                        // Reconnect already in progress — do nothing
                    }
                    is ConnectionState.Connected -> {
                        // Success — cancel any lingering reconnect job
                        reconnectJob?.cancel()
                        connectionStore.scheduleReconnect()
                    }
                    else -> {}
                }
            }
        }
    }

    /**
     * Stop monitoring and clean up.
     */
    fun stop() {
        reconnectJob?.cancel()
        connectionScope.coroutineContext[Job]?.cancel()
    }
}

/**
 * Exception thrown when RPC request times out waiting for response.
 */
class RpcTimeout : Exception("RPC request timed out after 30 seconds")
