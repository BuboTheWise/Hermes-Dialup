package io.hermes.dialup.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.hermes.dialup.state.ConnectionState
import io.hermes.dialup.ui.AppShellViewModel
import io.hermes.dialup.ui.chat.ChatScreen
import io.hermes.dialup.ui.connect.ConnectScreen
import io.hermes.dialup.ui.sessions.SessionsScreen

/**
 * B1 placeholder session id: the Chat tab needs a `sessionId` argument, but
 * B1 has no real sessions yet. B4 replaces this with the active/last
 * session when it owns session selection.
 */
private const val PLACEHOLDER_SESSION_ID = "pending"

private data class ShellTab(
    val label: String,
    val destination: String,
    val icon: ImageVector
)

private val shellTabs = listOf(
    ShellTab("Connect", Route.CONNECT, Icons.Outlined.Call),
    ShellTab("Sessions", Route.SESSIONS, Icons.Outlined.List),
    ShellTab("Chat", Route.chat(PLACEHOLDER_SESSION_ID), Icons.Outlined.Send)
)

/**
 * Top-level 3-screen shell (spec B1 item 8 — bottom bar recommended).
 *
 * Nav pattern chosen: a single [Scaffold] with a bottom [NavigationBar]
 * driving a [NavHost]. Rationale (documented per the card): the three
 * destinations are peers, not a hierarchy — no deep nesting, no back
 * stack drama — and a bottom bar is the Material-3-idiomatic affordance
 * for peer tabs. Each destination composable stays a plain screen (no
 * nested Scaffold) so the shell owns the system-bar chrome.
 *
 * The shell also reads [ConnectionState] from [AppShellViewModel] and
 * hands it to each destination so the Sessions/Chat tabs can show a
 * "Disconnected" chip (B2 item 7 wiring; B2 only swaps the store).
 */
@Composable
fun AppNavHost() {
    val shellViewModel: AppShellViewModel = hiltViewModel()
    val connection by shellViewModel.connection.collectAsState()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                shellTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = tabMatchesDestination(tab.destination, currentRoute),
                        onClick = {
                            val already = navController.visibleEntries.value
                                .any { it.destination.route == tab.destination }
                            if (!already) {
                                navController.navigate(tab.destination) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.CONNECT,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Route.CONNECT) {
                ConnectScreen(navController = navController)
            }
            composable(Route.SESSIONS) {
                SessionsScreen(connection = connection, navController = navController)
            }
            composable(
                route = Route.CHAT,
                arguments = listOf(
                    navArgument(Route.CHAT_SESSION_ARG) {
                        type = NavType.StringType
                    }
                )
            ) { entry ->
                val sessionId = entry.arguments?.getString(Route.CHAT_SESSION_ARG).orEmpty()
                ChatScreen(sessionId = sessionId, connection = connection)
            }
        }
    }
}

private fun tabMatchesDestination(tabDestination: String, currentRoute: String?): Boolean = when {
    tabDestination == Route.CONNECT -> currentRoute == Route.CONNECT
    tabDestination == Route.SESSIONS -> currentRoute == Route.SESSIONS
    else -> currentRoute?.startsWith("chat/") == true
}
