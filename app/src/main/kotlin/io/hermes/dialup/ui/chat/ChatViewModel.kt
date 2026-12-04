package io.hermes.dialup.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.hermes.dialup.data.model.ChatEvent
import io.hermes.dialup.data.model.ChatMessage
import io.hermes.dialup.data.model.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ChatViewModel for the chat streaming screen (B5).
 * Manages message list state and stream updates from GatewayRepository.
 */
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: io.hermes.dialup.data.net.GatewayRepository
) : ViewModel() {

    data class ChatUiState(
        val messages: List<ChatMessage> = emptyList(),
        val streaming: Boolean = false,
        val input: String = "",
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    /**
     * Send a chat message to the server and receive streaming response.
     */
    fun send(text: String) {
        viewModelScope.launch {
            // Create user message immediately
            val userId = "${System.currentTimeMillis()}-${java.util.UUID.randomUUID()}"
            
            val userMessage = ChatMessage(id = userId, role = Role.USER, text = text)

            _uiState.value = _uiState.value.copy(messages = _uiState.value.messages + userMessage)

            // Stream response from server - simplified for PoC (no streaming events, just final response)
            val flow = repository.prompt(sessionId = "default", text = text)
            var lastText = ""
            flow.collect { event ->
                when (event) {
                    is ChatEvent.MessageStart -> {
                        _uiState.value = _uiState.value.copy(streaming = true)
                    }
                    is ChatEvent.Delta -> {
                        lastText += event.content
                    }
                    is ChatEvent.Complete -> {
                        val assistantMessage = ChatMessage(
                            id = "${userId}-assistant-${System.currentTimeMillis()}",
                            role = Role.ASSISTANT,
                            text = lastText,
                            isStreaming = false
                        )
                        _uiState.value = _uiState.value.copy(
                            messages = _uiState.value.messages + assistantMessage,
                            streaming = false
                        )
                    }
                    else -> {}
                }
            }
        }
    }
}
