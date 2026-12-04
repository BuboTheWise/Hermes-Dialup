package io.hermes.dialup.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.hermes.dialup.state.ConnectionState

/**
 * Small status chip (B1 shell wiring; driven by B2's real store).
 * Flat surface — no elevation/shadow, per ARCHITECTURE.md design system.
 */
@Composable
fun ConnectionChip(state: ConnectionState) {
    val (label, container, onContainer) = when (state) {
        is ConnectionState.Disconnected ->
            Triple("Disconnected", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)

        is ConnectionState.Connecting ->
            Triple("Connecting…", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)

        is ConnectionState.Connected ->
            Triple("Connected", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)

        is ConnectionState.Error ->
            Triple("Error: ${state.message}", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)

        else ->
            Triple("Unknown", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = container
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = onContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
