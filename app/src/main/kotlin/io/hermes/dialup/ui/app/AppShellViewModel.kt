package io.hermes.dialup.ui.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.hermes.dialup.state.ConnectionState
import io.hermes.dialup.state.GatewayConnectionStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * AppShellViewModel — reads ConnectionState from GatewayConnectionStore
 * and exposes it as a StateFlow for the AppNavHost shell and all screens.
 *
 * B6: ConnectBanner gets `connection` from here.
 */
@HiltViewModel
class AppShellViewModel @Inject constructor(
    connectionStore: GatewayConnectionStore
) : ViewModel() {

    val connection: StateFlow<ConnectionState> = connectionStore.state
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ConnectionState.Disconnected
        )
}
