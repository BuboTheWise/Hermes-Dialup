package io.hermes.dialup.data.net

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Client for the gateway's ticket-creation REST endpoint (B2 items 2-3).
 *
 * Contract: POST `{httpUrl}/api/ws-ticket` with a JSON body and
 * `Authorization: Bearer <token>`. Returns the single-use ticket string.
 *
 * Surfaces typed errors: [TicketException.AuthFailed],
 * [TicketException.AuthenticationRequired], [TicketException.GatewayDown].
 */
@Singleton
class TicketClient @Inject constructor(
    private val okHttpClient: OkHttpClient
) {

    /**
     * Request a single-use WebSocket ticket from the gateway.
     *
     * @param httpUrl full HTTP URL (e.g. `http://127.0.0.1:9119`) — caller must convert
     *                   from ws:// to http:// if needed
     * @param bearerToken bearer token for authentication
     * @return the ticket string
     * @throws TicketException on failure
     */
    suspend fun wsTicket(httpUrl: String, bearerToken: String): String {
        val requestBody = """{"endpoint":"ws"}""".toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("$httpUrl/api/ws-ticket")
            .addHeader("Authorization", "Bearer $bearerToken")
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        val response = okHttpClient.newCall(request).execute()

        return when {
            response.code == 401 || response.code == 403 -> throw TicketException.AuthenticationRequired
            response.isSuccessful -> {
                val body = response.body?.string() ?: ""
                response.close()
                parseTicket(body)
            }
            else -> {
                response.close()
                throw TicketException.AuthFailed("HTTP ${response.code}: ${response.message}")
            }
        }
    }

    private fun parseTicket(body: String): String {
        val ticketRegex = Regex("""{"ticket"\s*:\s*"([^"]+)"})""")
        val match = ticketRegex.find(body)
        return match?.groupValues?.get(1)?.let {
            if (it.isNotBlank()) it
            else throw TicketException.TicketError("Empty ticket in response")
        } ?: throw TicketException.TicketError("Failed to parse ticket from response")
    }
}

/**
 * Exception hierarchy for ticket-client failures (B2 item 3).
 */
sealed class TicketException(cause: Throwable? = null) : RuntimeException(cause) {
    object GatewayDown : TicketException()
    object AuthenticationRequired : TicketException()
    class AuthFailed(val reason: String) : TicketException(IllegalArgumentException(reason))
    class TicketError(val reason: String) : TicketException(IllegalArgumentException(reason))
}
