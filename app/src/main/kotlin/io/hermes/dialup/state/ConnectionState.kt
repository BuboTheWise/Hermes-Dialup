package io.hermes.dialup.state

/**
 * Coarse gateway connection state (spec B1 item 6 / B2 item 4).
 *
 * B1 surfaces it in the nav shell; B2 drives it from the Connect flow
 * (ticket mint → WS handshake).
 */
sealed interface ConnectionState {
    data object Disconnected : ConnectionState

    data object Connecting : ConnectionState

    data class Connected(val endpoint: String) : ConnectionState

    data class Error(val message: String, val cause: Throwable? = null) : ConnectionState
}
