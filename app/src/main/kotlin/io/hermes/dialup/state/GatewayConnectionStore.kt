package io.hermes.dialup.state

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException
import java.util.concurrent.TimeUnit
import io.hermes.dialup.data.net.TicketClient
import io.hermes.dialup.data.net.TicketException

/**
 * Real ConnectionStore that mints a WS ticket and connects to the gateway.
 * B2 replaces StubConnectionStore; the Hilt binding in AppModule changes
 * to bind this implementation instead.
 *
 * B6 added: reconnect loop with exponential backoff (max 3 retries, 1s/2s/4s),
 * RPC timeout (30s), and mid-chat disconnect graceful degradation.
 */
@Singleton
class GatewayConnectionStore @Inject constructor(
    private val ticketClient: TicketClient,
    private val okHttpClient: OkHttpClient
) : ConnectionStore {

    // State flow - public setter so ConnectionMonitor can update Connecting state
    val _state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val state: StateFlow<ConnectionState> = _state

    private var ws: WebSocket? = null
    private var endpoint: String? = null
    private var savedUrl: String? = null
    private var savedToken: String? = null

    // Reconnect config: max 3 retries, exponential backoff (1s, 2s, 4s)
    private val MAX_RECONNECT_ATTEMPTS = 3
    private val BACKOFF_MS = listOf(1000L, 2000L, 4000L)

    // Coroutine scope for reconnect + lifecycle management
    private var reconnectJob: Job? = null
    private val reconnectScope = CoroutineScope(
        Dispatchers.IO + Job() + CoroutineExceptionHandler { _, _ ->
            // Suppress unhandled exceptions in reconnect scope
        }
    )

    /**
     * Connect to the gateway using the given URL and bearer token.
     * Returns the endpoint string on success, throws on failure.
     *
     * GatewayUrl is converted from ws:// → http:// for the ticket call.
     */
    override suspend fun connect(gatewayUrl: String, bearerToken: String): String {
        savedUrl = gatewayUrl
        savedToken = bearerToken
        // Cancel any previous reconnect attempt
        reconnectJob?.cancel()

        _state.value = ConnectionState.Connecting(attempt = 1)

        // Convert ws:// or wss:// to http:// or https:// for the ticket REST call
        val httpUrl = gatewayUrl.replace("wss://", "https://").replace("ws://", "http://")

        // Step 1: Request a ticket from the HTTP endpoint
        val ticket = try {
            ticketClient.wsTicket(httpUrl, bearerToken)
        } catch (e: TicketException.AuthenticationRequired) {
            _state.value = ConnectionState.Error("401 Unauthorized")
            throw e
        } catch (e: TicketException.GatewayDown) {
            _state.value = ConnectionState.Error("gateway unreachable")
            throw e
        } catch (e: TicketException.AuthFailed) {
            _state.value = ConnectionState.Error("HTTP ${e.reason}")
            throw e
        } catch (e: TicketException.TicketError) {
            _state.value = ConnectionState.Error("ticket parse error")
            throw e
        }

        // Step 2: Build the WebSocket URL (keep ws:// for WS upgrade)
        val encodedToken = ticket
            .replace("+", "%2B")
            .replace("?", "%3F")
            .replace("=", "%3D")
            .replace("&", "%26")
            .replace("/", "%2F")
            .replace(":", "%3A")
        val wsUrl = "$gatewayUrl/api/ws?token=${encodedToken}&profile=default"

        // Step 3: Perform the WebSocket upgrade
        return try {
            val ep = withTimeout(TimeUnit.SECONDS.toMillis(10L)) {
                performWsUpgrade(wsUrl)
            }
            this.endpoint = ep
            _state.value = ConnectionState.Connected(ep)
            ep
        } catch (e: TimeoutCancellationException) {
            _state.value = ConnectionState.Error("WebSocket timeout")
            throw e
        } catch (e: IOException) {
            _state.value = ConnectionState.Error("WebSocket I/O error")
            throw e
        } catch (e: Exception) {
            _state.value = ConnectionState.Error("WebSocket failed: ${e.message}")
            throw e
        }
    }

    /**
     * Perform a WebSocket upgrade and wait for onOpen to fire.
     */
    private suspend fun performWsUpgrade(wsUrl: String): String {
        return suspendCancellableCoroutine { cont ->
            val request = Request.Builder().url(wsUrl).build()
            val host = parseHost(wsUrl)

            okHttpClient.newWebSocket(
                request,
                object : WebSocketListener() {
                    override fun onOpen(webSocket: WebSocket, response: Response) {
                        this@GatewayConnectionStore.ws = webSocket
                        _state.value = ConnectionState.Connected(host)
                        cont.resumeWith(Result.success(host))
                    }

                    override fun onMessage(webSocket: WebSocket, text: String) {
                        // Process JSON-RPC events from gateway
                    }

                    override fun onClosing(
                        webSocket: WebSocket,
                        code: Int,
                        reason: String
                    ) {
                        // Will be handled by onFailure/onClosed
                    }

                    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                        // Clear the WebSocket reference
                        this@GatewayConnectionStore.ws = null

                        // If we're not in the middle of a connect() call,
                        // start the reconnect loop
                        if (cont.isCompleted) {
                            _state.value = ConnectionState.Error(
                                "WebSocket failed: ${t.message ?: "unknown"}"
                            )
                            scheduleReconnect()
                        } else {
                            cont.resumeWith(Result.failure(t))
                        }
                    }

                    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                        // Clear the WebSocket reference
                        this@GatewayConnectionStore.ws = null

                        // If we're not in the middle of a connect() call,
                        // start the reconnect loop
                        if (cont.isCompleted) {
                            _state.value = ConnectionState.Disconnected
                            scheduleReconnect()
                        } else {
                            cont.resumeWith(
                                Result.failure(
                                    Exception("WebSocket closed: $reason")
                                )
                            )
                        }
                    }
                }
            )

            cont.invokeOnCancellation {
                ws?.close(1000, "client disconnect")
            }
        }
    }

    /**
     * Start the reconnect loop with exponential backoff.
     * Max 3 retries with delays of 1s, 2s, 4s.
     * Launched in a coroutine scope so it doesn't block the caller.
     * On success → Connected state; after 3 failures → Error state.
     *
     * Returns a Job handle so disconnect() can cancel it.
     */
    fun scheduleReconnect(): Job {
        reconnectJob = reconnectScope.launch {
            if (savedUrl == null || savedToken == null) {
                return@launch
            }

            for (attempt in 0 until MAX_RECONNECT_ATTEMPTS) {
                val delayMs = BACKOFF_MS[attempt]
                _state.value =
                    ConnectionState.Connecting(attempt + 1, MAX_RECONNECT_ATTEMPTS, delayMs)

                delay(delayMs)

                try {
                    connect(savedUrl!!, savedToken!!)
                    // Success — state already set to Connected by connect()
                    return@launch
                } catch (e: Exception) {
                    // If this was the last attempt, set error state
                    if (attempt == MAX_RECONNECT_ATTEMPTS - 1) {
                        _state.value = ConnectionState.Error(
                            "Reconnect failed after $MAX_RECONNECT_ATTEMPTS attempts: ${e.message}"
                        )
                    }
                    // Otherwise, the loop continues to the next attempt
                }
            }
        }
        return reconnectJob!!
    }

    /**
     * Extract host from a URL (e.g. "http://127.0.0.1:9119" → "127.0.0.1:9119").
     */
    private fun parseHost(url: String): String {
        val base = url.substringAfter("://")
        return base.substringBefore("/")
    }

    /**
     * Disconnect and clean up. Cancels any in-flight reconnect loop.
     */
    fun disconnect() {
        ws?.close(1000, "client disconnect")
        ws = null
        reconnectJob?.cancel()
        _state.value = ConnectionState.Disconnected
    }
}
