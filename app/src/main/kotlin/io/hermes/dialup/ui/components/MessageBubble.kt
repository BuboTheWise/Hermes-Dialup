package io.hermes.dialup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Composable for displaying a chat message bubble with role-based styling.
 */
@Composable
fun MessageBubble(
    message: io.hermes.dialup.data.model.ChatMessage,
    modifier: Modifier = Modifier
) {
    val alignment = when (message.role) {
        io.hermes.dialup.data.model.Role.USER -> Alignment.TopEnd
        else -> Alignment.TopStart
    }

    val backgroundColor = when (message.role) {
        io.hermes.dialup.data.model.Role.USER -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val textColor = when (message.role) {
        io.hermes.dialup.data.model.Role.USER -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar for assistant (left side)
        if (message.role == io.hermes.dialup.data.model.Role.ASSISTANT) {
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("AI", style = MaterialTheme.typography.labelMedium, color = textColor.copy(alpha = 0.6f))
            }
        }

        Column(
            modifier = Modifier.padding(end = if (message.role == io.hermes.dialup.data.model.Role.USER) 16.dp else 0.dp)
        ) {
    MessageBubbleContent(message.text, backgroundColor, textColor)
        }
    }
}

/**
 * Content of the message bubble with styling.
 */
@Composable
private fun MessageBubbleContent(
    text: String,
    backgroundColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.large)
            .background(backgroundColor)
            .padding(12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
