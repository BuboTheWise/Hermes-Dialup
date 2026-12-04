package io.hermes.dialup.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.hermes.dialup.data.model.ChatEvent
import io.hermes.dialup.data.model.Session
import io.hermes.dialup.data.net.GatewayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the Sessions screen.
 */
data class SessionsUiState(
    val sessions: List<Session> = emptyList(),
    val loading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * ViewModel for the Sessions screen.
 * Loads existing sessions from the gateway and handles creating new ones.
 */
@HiltViewModel
class SessionsViewModel @Inject constructor(
    private val repository: GatewayRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SessionsUiState())
    val state: StateFlow<SessionsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.chatEvents.collect { event ->
                when (event) {
                    is ChatEvent.MessageStart -> {
                        // Already handled by parent, just update loading state
                    }
                    is ChatEvent.Delta -> {
                        // Streaming content - append to last assistant message
                    }
                    is ChatEvent.Complete -> {
                        // Streaming complete
                    }
                    is ChatEvent.Thinking -> {
                        // Thinking text - can be rendered separately
                    }
                    is ChatEvent.SessionInfo -> {
                        // Session info event
                    }
                    else -> {}
                }
            }
        }
    }

    fun loadSessions() {
        viewModelScope.launch {
            repository.loadSessions().fold(
                onSuccess = { sessions ->
                    _state.value = _state.value.copy(sessions = sessions, loading = false)
                },
                onFailure = { t: Throwable ->
                    _state.value = _state.value.copy(errorMessage = t.message ?: "Unknown error")
                }
            )
        }
    }

    fun createSession(name: String) {
        viewModelScope.launch {
            repository.createSession(name).fold(
                onSuccess = { session: Session ->
                    _state.value = _state.value.copy(
                        sessions = _state.value.sessions + session,
                        loading = false
                    )
                },
                onFailure = { t: Throwable ->
                    _state.value = _state.value.copy(errorMessage = t.message ?: "Unknown error")
                }
            )
        }
    }
}
