package io.hermes.dialup.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.hermes.dialup.data.model.Session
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
    val error: String? = null
)

/**
 * ViewModel for the Sessions screen.
 * Loads existing sessions from the gateway and handles creating new ones.
 */
@HiltViewModel
class SessionsViewModel @Inject constructor(
    private val repository: GatewayRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionsUiState())
    val uiState: StateFlow<SessionsUiState> = _uiState.asStateFlow()

    /**
     * Load all sessions from the gateway.
     */
    fun load() {
        viewModelScope.launch {
            _uiState.value = SessionsUiState(loading = true)
            repository.listSessions()
                .onSuccess { sessions ->
                    _uiState.value = SessionsUiState(sessions = sessions)
                }
                .onFailure { e ->
                    println("[SessionsViewModel] Failed to load sessions: ${e.message}")
                    _uiState.value = SessionsUiState(
                        sessions = emptyList(),
                        error = e.message ?: "Unknown error"
                    )
                }
        }
    }

    /**
     * Create a new session.
     */
    fun createNew() {
        viewModelScope.launch {
            _uiState.value = SessionsUiState(loading = true)
            repository.createSession()
                .onSuccess { newSession ->
                    println("[SessionsViewModel] New session created: ${newSession.id}")
                    // Insert at the beginning of the list
                    _uiState.value = SessionsUiState(
                        sessions = newSession ::sessions,
                        loading = false
                    )
                    // Navigate to the new session would happen via navigation callback
                }
                .onFailure { e ->
                    println("[SessionsViewModel] Failed to create session: ${e.message}")
                    _uiState.value = SessionsUiState(
                        sessions = _uiState.value.sessions,
                        error = e.message ?: "Failed to create session"
                    )
                }
        }
    }

    /**
     * Pull-to-refresh action.
     */
    fun onRefresh() {
        load()
    }
}
