package io.hermes.dialup.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.hermes.dialup.state.ConnectionState

/**
 * Top-level connection-status banner (B6 item 2).
 *
 * Shows inside a Scaffold `topBar`. Auto-hides on Connected after 2 s.
 * Renders for ALL screens via the B1 shell Scaffold.
 *
 * Color mapping:
 *   Disconnected    → amber (warning)
 *   Connecting       → amber (reconnecting…)
 *   Connected        → green (auto-hide 2 s)
 *   Error            → red (persistent, no auto-hide)
 */
@Composable
fun ConnectionBanner(
    state: ConnectionState,
    modifier: Modifier = Modifier
) {
    val bannerInfo = bannerInfo(state)
    var visible by remember { mutableStateOf(bannerInfo != null) }

    // Auto-hide Connected state after 2 seconds
    if (state is ConnectionState.Connected) {
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(2000L)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible && bannerInfo != null,
        enter = slideInVertically(initialOffsetY = { 40 }),
        exit = slideOutVertically(targetOffsetY = { 40 })
    ) {
        bannerInfo?.let { info ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(modifier)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(info.color, MaterialTheme.shapes.medium)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = info.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = info.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private data class BannerInfo(
    val text: String,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
private fun bannerInfo(state: ConnectionState): BannerInfo? = when (state) {
    ConnectionState.Disconnected -> BannerInfo(
        "Disconnected",
        Color(0xFFFDD835), // amber-400
        Icons.Default.WifiOff
    )
    is ConnectionState.Connecting -> BannerInfo(
        "Reconnecting… (${state.attempt}/${state.maxAttempts})",
        Color(0xFFFDD835), // amber-400
        Icons.Default.WifiOff
    )
    is ConnectionState.Connected -> BannerInfo(
        "Connected",
        Color(0xFF66BB6A), // green-400
        Icons.Default.CheckCircle
    )
    is ConnectionState.Error -> BannerInfo(
        "Connection error: ${state.message}",
        Color(0xFFE53935), // red-500
        Icons.Default.Error
    )
    else -> null
}
