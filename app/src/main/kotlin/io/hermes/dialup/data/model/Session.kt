package io.hermes.dialup.data.model

import kotlinx.serialization.*

/**
 * Session metadata returned from the gateway.
 */
@Serializable
data class Session(
    val id: String,
    val title: String,
    val createdAt: Long,
    val model: String
) {
    companion object {
        fun create(id: String = java.util.UUID.randomUUID().toString(),
                    title: String = "New Session",
                    createdAt: Long = System.currentTimeMillis(),
                    model: String = "qwen3.5:9b"): Session {
            return Session(id, title, createdAt, model)
        }
    }
}
