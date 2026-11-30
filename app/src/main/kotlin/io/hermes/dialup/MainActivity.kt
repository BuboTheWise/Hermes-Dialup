package io.hermes.dialup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import io.hermes.dialup.nav.AppNavHost
import io.hermes.dialup.theme.HermesDialupTheme

/**
 * Single-activity host (spec B1 item 1): theme + 3-screen shell.
 */
@AndroidEntryPoint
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
