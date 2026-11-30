package io.hermes.dialup.ui.connect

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
 * Connect screen placeholder (B1) — B2 fills this with the gateway config
 * form, ticket mint, and WS connection flow.
 *
 * [connection] is supplied by the shell (see AppNavHost) so the chip here
 * reflects the live [ConnectionState]; B2 only needs to swap the store.
 */
@Composable
fun ConnectScreen(connection: ConnectionState = ConnectionState.Disconnected) {
    Column(
        modifier = Modifier
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Hermes Dialup", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Connect — <B2 will fill>",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        ConnectionChip(state = connection)
    }
}
