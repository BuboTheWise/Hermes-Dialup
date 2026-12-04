package io.hermes.dialup.data.model

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.*
import kotlin.time.Duration.Companion.milliseconds

/**
 * Sealed class for chat events streamed from the gateway.
 */
sealed class ChatEvent {
    
    @Serializable
    data class MessageStart(
        val role: String = "assistant"
    ) : ChatEvent()
    
    @Serializable
    data class Delta(
        val content: String
    ) : ChatEvent()
    
    @Serializable
    data class Complete(
        val content: String
    ) : ChatEvent()
    
    @Serializable
    data class Thinking(
        val text: String
    ) : ChatEvent()
    
    @Serializable
    data class SessionInfo(
        val sessionId: String? = null,
        val title: String? = null,
        val createdAt: Long? = null,
        val model: String? = null,
        val usage: SessionUsage? = null
    ) : ChatEvent()
    
    @Serializable
    data class SessionUsage(
        val promptTokens: Int = 0,
        val completionTokens: Int = 0
    ) : ChatEvent()
}

/** Helper to convert JSON element to ChatEvent */
fun parseChatEvent(jsonElement: JsonPrimitive): ChatEvent? = try {
    if (jsonElement.content.isNotEmpty()) {
        ChatEvent.Complete(content = jsonElement.content)
    } else null
} catch (e: Exception) {
    null
}

fun parseChatEvent(jsonElement: JsonElement): ChatEvent? {
    return when (jsonElement) {
        is JsonObject -> {
            val method = jsonElement["method"]?.jsonPrimitive?.content ?: return null
            when (method) {
                "message.start" -> ChatEvent.MessageStart()
                "message.delta" -> ChatEvent.Delta(
                    content = jsonElement["delta"]?.jsonPrimitive?.content ?: ""
                )
                "message.complete" -> ChatEvent.Complete(
                    content = jsonElement["content"]?.jsonPrimitive?.content ?: ""
                )
                "thinking.delta" -> ChatEvent.Thinking(
                    text = jsonElement["text"]?.jsonPrimitive?.content ?: ""
                )
                "session.info" -> ChatEvent.SessionInfo(
                    sessionId = jsonElement["sessionId"]?.jsonPrimitive?.content,
                    title = jsonElement["title"]?.jsonPrimitive?.content,
                    createdAt = jsonElement["createdAt"]?.jsonPrimitive?.longOrNull,
                    model = jsonElement["model"]?.jsonPrimitive?.content
                )
                else -> null
            }
        }
        is JsonPrimitive -> parseChatEvent(jsonElement)
        else -> null
    }
}
