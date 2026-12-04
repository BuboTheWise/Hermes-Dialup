package io.hermes.dialup.ui.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import io.hermes.dialup.nav.AppNavHost
import io.hermes.dialup.theme.HermesDialupTheme

/**
 * Main application activity with connection state management.
 * B6: Demonstrates connection banner rendering on all screens.
 */
class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            HermesDialupTheme {
                AppNavHost()
            }
        }
    }
}
