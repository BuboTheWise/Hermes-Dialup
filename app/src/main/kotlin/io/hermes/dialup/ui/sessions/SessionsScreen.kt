package io.hermes.dialup.ui.sessions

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
 * Sessions screen placeholder (B1) — B4 fills this with the gateway
 * session list and session switching.
 */
@Composable
fun SessionsScreen(connection: ConnectionState = ConnectionState.Disconnected) {
    Column(
        modifier = Modifier
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Sessions", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Sessions — <B4 will fill>",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        ConnectionChip(state = connection)
    }
}
