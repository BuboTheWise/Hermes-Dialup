package io.hermes.dialup.nav

/**
 * Nav graph routes for the 3-screen shell (spec B1 item 2).
 */
object Route {

    const val CONNECT = "connect"
    const val SESSIONS = "sessions"
    const val CHAT = "chat/{sessionId}"

    const val CHAT_SESSION_ARG = "sessionId"

    fun chat(sessionId: String): String = "chat/$sessionId"
}
