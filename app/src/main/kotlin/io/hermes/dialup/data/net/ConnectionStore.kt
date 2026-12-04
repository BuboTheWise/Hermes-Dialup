package io.hermes.dialup.data.net

/**
 * Stale ConnectionStore file — not used. The real interface is at
 * state/ConnectionStore.kt; implementation is GatewayConnectionStore.
 * Kept here only as a placeholder to avoid import confusion.
 * All new code must use io.hermes.dialup.state.ConnectionStore interface.
 */
@Deprecated("Use io.hermes.dialup.state.ConnectionStore interface instead", level = kotlin.DeprecationLevel.ERROR)
object ConnectionStorePlaceholder : io.hermes.dialup.state.ConnectionStore {
    override val state: kotlinx.coroutines.flow.StateFlow<io.hermes.dialup.state.ConnectionState>
        get() = throw UnsupportedOperationException("Use state/ConnectionStore, not data/net/ConnectionStore")
    override suspend fun connect(gatewayUrl: String, bearerToken: String): String =
        throw UnsupportedOperationException("Use GatewayConnectionStore")
}

