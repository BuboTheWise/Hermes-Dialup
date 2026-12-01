package io.hermes.dialup.state

import kotlinx.coroutines.flow.StateFlow

/**
 * Gateway connection lifecycle (spec B1 item 6 — "ConnectionStore", spec B2 items 4-6).
 *
 * B1 binds [StubConnectionStore]. B2 swaps the binding for [GatewayConnectionStore]
 * backing the Connect flow; the shell and screens read only through this
 * interface and never change.
 */
interface ConnectionStore {
    val state: StateFlow<ConnectionState>

    /**
     * Connect to the gateway using the given URL and bearer token.
     * Returns the endpoint string on success (also transitions state to Connected).
     * Throws on failure (also transitions state to Error with the error message).
     */
    suspend fun connect(gatewayUrl: String, bearerToken: String): String
}
