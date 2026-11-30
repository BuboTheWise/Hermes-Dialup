package io.hermes.dialup.state

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * B2 stub (spec B1 item 6): reports [ConnectionState.Disconnected] until the
 * real connection store lands with the Connect flow. B2 rebinds
 * [ConnectionStore] to the real implementation and deletes this class.
 */
@Singleton
class StubConnectionStore @Inject constructor() : ConnectionStore {

    private val _state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)

    override val state: StateFlow<ConnectionState> = _state
}
