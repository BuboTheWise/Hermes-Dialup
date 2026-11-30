package io.hermes.dialup.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.hermes.dialup.state.ConnectionState
import io.hermes.dialup.ui.components.ConnectionChip

/**
 * Chat screen placeholder (B1) — B5 fills this with the streaming
 * transcript, input bar, and tool-call cards.
 *
 * [sessionId] comes from the `chat/{sessionId}` route argument; in B1 it
 * is the shell placeholder ("pending") until B4 owns session selection.
 */
@Composable
fun ChatScreen(
    sessionId: String,
    connection: ConnectionState = ConnectionState.Disconnected
) {
    Column(
        modifier = Modifier
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Chat", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Chat — <B5 will fill>",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "session: $sessionId",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        ConnectionChip(state = connection)
    }
}
