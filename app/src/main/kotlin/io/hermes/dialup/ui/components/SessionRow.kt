package io.hermes.dialup.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Reusable session row composable for the Sessions screen.
 * Displays session title, model, and creation time with formatted date.
 */
@Composable
fun SessionRow(
    session: io.hermes.dialup.data.model.Session,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Session title with truncation if too long
        Text(
            text = session.title.take(40),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )

        // Model name
        Column(modifier = Modifier.padding(start = 8.dp)) {
            Text(
                text = session.model,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Formatted creation timestamp
            val formattedDate = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
                .format(Date(session.createdAt))
            Text(
                text = "Created $formattedDate",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
