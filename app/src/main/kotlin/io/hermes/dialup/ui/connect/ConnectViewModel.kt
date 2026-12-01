package io.hermes.dialup.ui.connect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import io.hermes.dialup.data.config.GatewayConfig
import io.hermes.dialup.data.config.GatewayConfigRepository
import io.hermes.dialup.state.ConnectionState
import io.hermes.dialup.state.ConnectionStore
import io.hermes.dialup.data.net.TicketException
import javax.inject.Inject

/**
 * UI state for the Connect screen.
 */
sealed class UiState {
    object Idle : UiState()
    object Connecting : UiState()
    data class Error(val message: String) : UiState()
    object Connected : UiState()
}

/**
 * ViewModel for the Connect screen.
 * Reads saved config from GatewayConfigRepository and exposes a connect() action.
 */
@HiltViewModel
class ConnectViewModel @Inject constructor(
    private val configRepo: GatewayConfigRepository,
    private val connectionStore: ConnectionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState

    val connectionState: StateFlow<ConnectionState> =
        connectionStore.state

    val gatewayUrl: MutableStateFlow<String> = MutableStateFlow("")
    val bearerToken: MutableStateFlow<String> = MutableStateFlow("")

    init {
        viewModelScope.launch {
            configRepo.configFlow.collect { config: GatewayConfig ->
                gatewayUrl.value = config.gatewayUrl
                bearerToken.value = config.bearerToken
            }
        }
    }

    /**
     * Attempt to connect using the form values.
     */
    fun connect() {
        viewModelScope.launch {
            val url = gatewayUrl.value
            val token = bearerToken.value

            if (url.isEmpty() || token.isEmpty()) return@launch

            // Save config
            configRepo.update(url, token)

            // Transition to connecting
            _uiState.value = UiState.Connecting

            try {
                // The real ConnectionStore.connect() mints ticket + WS
                // and transitions state to Connected on success
                connectionStore.connect(url, token)
                _uiState.value = UiState.Connected
            } catch (e: TicketException.AuthenticationRequired) {
                _uiState.value = UiState.Error("401 Unauthorized")
            } catch (e: TicketException.GatewayDown) {
                _uiState.value = UiState.Error("gateway unreachable")
            } catch (e: TicketException.AuthFailed) {
                _uiState.value = UiState.Error("auth failed")
            } catch (e: TicketException.TicketError) {
                _uiState.value = UiState.Error("ticket error")
            } catch (e: Exception) {
                _uiState.value = UiState.Error("connection failed")
            }
        }
    }
}
