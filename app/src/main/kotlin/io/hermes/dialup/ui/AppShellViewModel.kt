package io.hermes.dialup.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.hermes.dialup.state.ConnectionState
import io.hermes.dialup.state.ConnectionStore
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/**
 * Shell-level state for the nav bar (B1): exposes the gateway connection
 * state so destinations can render a status chip. The shell is the only
 * Hilt consumer of [ConnectionStore] — screens take plain values.
 */
@HiltViewModel
class AppShellViewModel @Inject constructor(
    connectionStore: ConnectionStore
) : ViewModel() {

    val connection: StateFlow<ConnectionState> = connectionStore.state
}
