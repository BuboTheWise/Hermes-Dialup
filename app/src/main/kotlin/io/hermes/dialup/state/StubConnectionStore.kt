package io.hermes.dialup.state

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Stub implementation returning Disconnected (B1 — replaced by GatewayConnectionStore in B2).
 */
class StubConnectionStore : ConnectionStore {

    private val _state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val state: StateFlow<ConnectionState> = _state

    override suspend fun connect(gatewayUrl: String, bearerToken: String): String {
        // Stub: does nothing, stays Disconnected
        throw RuntimeException("StubConnectionStore.connect() not implemented — replace with GatewayConnectionStore")
    }
}
