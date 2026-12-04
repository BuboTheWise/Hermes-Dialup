package io.hermes.dialup.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Enum representing the role of a chat participant.
 */
@Serializable
enum class Role {
    USER,
    ASSISTANT
}

/**
 * Chat message with metadata for streaming support.
 */
@Serializable
data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    @SerialName("role")
    val role: Role,
    val text: String = "",
    val isStreaming: Boolean = false
) {
    companion object {
        /** Create a user message */
        fun user(text: String): ChatMessage {
            return ChatMessage(
                id = java.util.UUID.randomUUID().toString(),
                role = Role.USER,
                text = text,
                isStreaming = false
            )
        }

        /** Create an assistant streaming message */
        fun assistantStreaming(text: String): ChatMessage {
            return ChatMessage(
                id = java.util.UUID.randomUUID().toString(),
                role = Role.ASSISTANT,
                text = text,
                isStreaming = true
            )
        }

        /** Create an assistant complete message */
        fun assistantComplete(text: String): ChatMessage {
            return ChatMessage(
                id = java.util.UUID.randomUUID().toString(),
                role = Role.ASSISTANT,
                text = text,
                isStreaming = false
            )
        }

        /** Append text to an existing streaming message */
        fun append(message: ChatMessage, delta: String): ChatMessage {
            return ChatMessage(
                id = message.id,
                role = message.role,
                text = "${message.text}$delta",
                isStreaming = message.isStreaming
            )
        }
    }
}
