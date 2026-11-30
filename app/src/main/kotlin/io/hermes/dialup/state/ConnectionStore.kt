package io.hermes.dialup.state

import kotlinx.coroutines.flow.StateFlow

/**
 * Read side of the gateway connection state (spec B1 item 6 — "a
 * ConnectionStore interface (stubs for B2)").
 *
 * B1 binds [StubConnectionStore]. B2 swaps the binding for the real store
 * backing the Connect flow; the shell and screens read only through this
 * interface and never change.
 */
interface ConnectionStore {
    val state: StateFlow<ConnectionState>
}
