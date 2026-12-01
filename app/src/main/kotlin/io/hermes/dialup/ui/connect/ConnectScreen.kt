package io.hermes.dialup.ui.connect

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.navOptions
import io.hermes.dialup.nav.Route
import io.hermes.dialup.ui.components.ConnectionChip

/**
 * Connect screen composable.
 * B2: Real form with gateway URL, bearer token, connect button.
 */
@Composable
fun ConnectScreen(
    navController: NavController,
    viewModel: ConnectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()

    val url by viewModel.gatewayUrl.collectAsState()
    val token by viewModel.bearerToken.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Connect",
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Gateway URL field
        OutlinedTextField(
            value = url,
            onValueChange = { viewModel.gatewayUrl.value = it },
            label = { Text("Gateway URL") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        // Bearer Token field (password input)
        OutlinedTextField(
            value = token,
            onValueChange = { viewModel.bearerToken.value = it },
            label = { Text("Bearer Token") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        // Connect button (enabled when both non-empty)
        OutlinedButton(
            onClick = { viewModel.connect() },
            enabled = url.isNotEmpty() && token.isNotEmpty() && uiState != UiState.Connecting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Connect")
        }

        // Progress indicator while connecting
        if (uiState == UiState.Connecting) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp)
            )
        }

        // Connection chip (shows current state across all tabs)
        ConnectionChip(
            state = connectionState
        )

        // Error text
        uiState.let { state ->
            if (state is UiState.Error) {
                Text(
                    text = state.message,
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }

    // Handle state transitions for navigation
    if (uiState == UiState.Connected) {
        navController.navigate(Route.SESSIONS) {
            popUpTo(Route.CONNECT)
        }
    }
}
