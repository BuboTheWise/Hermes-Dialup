package io.hermes.dialup.data.model

import kotlinx.serialization.*
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Sealed class for chat events streamed from the gateway.
 * These represent the streaming protocol for agent responses and session info.
 */
sealed class ChatEvent {
    
    /** Message start event - a new response is beginning */
    @Serializable(with = MessageStartSerializer::class)
    data class MessageStart(
        val role: String = "assistant"
    ) : ChatEvent()
    
    /** Streaming text delta chunk for incremental display */
    @Serializable(with = DeltaSerializer::class)
    data class Delta(
        val content: String
    ) : ChatEvent()
    
    /** Final completion of a message */
    @Serializable(with = CompleteSerializer::class)
    data class Complete(
        val content: String
    ) : ChatEvent()
    
    /** Streaming reasoning/thinking process update */
    @Serializable(with = ThinkingDeltaSerializer::class)
    data class Thinking(
        val text: String
    ) : ChatEvent()
    
    /** Session metadata update (ID, title, model, etc.) */
    @Serializable(with = SessionInfoSerializer::class)
    data class SessionInfo(
        val sessionId: String? = null,
        val title: String? = null,
        val createdAt: Long? = null,
        val model: String? = null,
        val usage: SessionUsage? = null
    ) : ChatEvent()
    
    @Serializable(with = SessionInfoSerializer::class)
    data class SessionUsage(
        val promptTokens: Int = 0,
        val completionTokens: Int = 0
    ) : ChatEvent()
}

/**
 * Serializer for MessageStart events.
 */
object MessageStartSerializer : KSerializer<ChatEvent.MessageStart> {
    override val descriptor: SerialDescriptor = StandardSerializers.STRING.descriptor
    
    override fun deserialize(element: ReadElement): ChatEvent.MessageStart {
        return ChatEvent.MessageStart()
    }
    
    override fun serialize(element: WriteElement, value: ChatEvent.MessageStart) {
        // No-op for this simplified implementation
    }
}

/**
 * Serializer for Delta events.
 */
object DeltaSerializer : KSerializer<ChatEvent.Delta> {
    override val descriptor: SerialDescriptor = StandardSerializers.STRING.descriptor
    
    override fun deserialize(element: ReadElement): ChatEvent.Delta {
        return ChatEvent.Delta(
            content = element.discardDescriptors<String>()
        )
    }
    
    override fun serialize(element: WriteElement, value: ChatEvent.Delta) {
        // No-op for this simplified implementation
    }
}

/**
 * Serializer for Complete events.
 */
object CompleteSerializer : KSerializer<ChatEvent.Complete> {
    override val descriptor: SerialDescriptor = StandardSerializers.STRING.descriptor
    
    override fun deserialize(element: ReadElement): ChatEvent.Complete {
        return ChatEvent.Complete(
            content = element.discardDescriptors<String>()
        )
    }
    
    override fun serialize(element: WriteElement, value: ChatEvent.Complete) {
        // No-op for this simplified implementation
    }
}

/**
 * Serializer for Thinking events.
 */
object ThinkingDeltaSerializer : KSerializer<ChatEvent.Thinking> {
    override val descriptor: SerialDescriptor = StandardSerializers.STRING.descriptor
    
    override fun deserialize(element: ReadElement): ChatEvent.Thinking {
        return ChatEvent.Thinking(
            text = element.discardDescriptors<String>()
        )
    }
    
    override fun serialize(element: WriteElement, value: ChatEvent.Thinking) {
        // No-op for this simplified implementation
    }
}

/**
 * Serializer for SessionInfo events.
 */
object SessionInfoSerializer : KSerializer<ChatEvent.SessionInfo> {
    override val descriptor = StandardSerializers.MAP.descriptor
    
    override fun deserialize(element: ReadElement): ChatEvent.SessionInfo {
        return ChatEvent.SessionInfo()
    }
    
    override fun serialize(element: WriteElement, value: ChatEvent.SessionInfo) {
        // No-op for this simplified implementation
    }
}

/**
 * Helper function to convert a string JSON element to ChatEvent.
 */
fun parseChatEvent(jsonElement: JsonElement): ChatEvent? = when (jsonElement) {
    is JsonObject -> {
        val method = jsonElement["method"]?.content ?: return null
        when (method) {
            "message.start" -> ChatEvent.MessageStart()
            "message.delta" -> ChatEvent.Delta(
                content = jsonElement["delta"]?.content ?: ""
            )
            "message.complete" -> ChatEvent.Complete(
                content = jsonElement["content"]?.content ?: ""
            )
            "thinking.delta" -> ChatEvent.Thinking(
                text = jsonElement["text"]?.content ?: ""
            )
            "session.info" -> ChatEvent.SessionInfo(
                sessionId = jsonElement["sessionId"]?.content,
                title = jsonElement["title"]?.content,
                createdAt = jsonElement["createdAt"]?.jsonPrimitive?.long,
                model = jsonElement["model"]?.content
            )
            else -> null
        }
    }
    is JsonPrimitive -> {
        // String-only events (simplified)
        ChatEvent.Complete(content = jsonElement.content.ifBlank { "empty" })
    }
    else -> null
}
