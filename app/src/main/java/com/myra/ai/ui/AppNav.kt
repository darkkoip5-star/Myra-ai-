package com.myra.ai.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.myra.ai.data.PermKind
import com.myra.ai.data.Store
import com.myra.ai.ui.screens.AuraScreen
import com.myra.ai.ui.screens.ChatScreen
import com.myra.ai.ui.screens.HomeScreen
import com.myra.ai.ui.screens.InfoScreen
import com.myra.ai.ui.screens.KeysScreen
import com.myra.ai.ui.screens.OrbScreen
import com.myra.ai.ui.screens.PermissionScreen
import com.myra.ai.ui.screens.PermissionsScreen
import com.myra.ai.ui.screens.SecurityScreen
import com.myra.ai.ui.screens.SettingsScreen
import com.myra.ai.ui.screens.SetupDoneScreen
import com.myra.ai.ui.screens.SetupScreen
import com.myra.ai.ui.screens.SplashScreen
import com.myra.ai.ui.screens.SubscriptionScreen
import com.myra.ai.ui.screens.TriggersScreen
import com.myra.ai.ui.screens.VoiceScreen
import com.myra.ai.ui.screens.WelcomeScreen

private val BAR_ROUTES = setOf("home", "chat", "triggers", "settings")

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val start = if (Store.setupDone) "home" else "splash"
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route.orEmpty()
    val back: () -> Unit = { nav.popBackStack() }
    val open: (String) -> Unit = { nav.navigate(it) }

    Scaffold(bottomBar = { if (route in BAR_ROUTES) BottomBar(route, nav) }) { pad ->
        NavHost(nav, start, Modifier.padding(pad)) {
            // Onboarding
            composable("splash") {
                SplashScreen {
                    nav.navigate(if (Store.setupDone) "home" else "welcome") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
            composable("welcome") { WelcomeScreen { open("setup") } }
            composable("setup") {
                SetupScreen(
                    onPerm = { open("perm/${it.name.lowercase()}") },
                    onFinish = { open("setup_done") }
                )
            }
            composable("perm/{kind}") { entry ->
                val kind = PermKind.valueOf(entry.arguments?.getString("kind").orEmpty().uppercase())
                PermissionScreen(kind, onDone = back)
            }
            composable("setup_done") {
                SetupDoneScreen {
                    Store.markSetupDone()
                    nav.navigate("home") { popUpTo(nav.graph.id) { inclusive = true } }
                }
            }

            // Main app
            composable("home") {
                HomeScreen(
                    onSend = { Store.pending = it; open("chat") },
                    onVoice = { open("voice") },
                    onOpen = open
                )
            }
            composable("chat") { ChatScreen() }
            composable("voice") { VoiceScreen(onBack = back) }
            composable("triggers") { TriggersScreen(onOpen = open) }
            composable("settings") { SettingsScreen(onOpen = open) }

            // Settings sub-pages
            composable("aura") { AuraScreen(onOpen = open, onBack = back) }
            composable("orb") { OrbScreen(onBack = back) }
            composable("keys") { KeysScreen(onBack = back) }
            composable("security") { SecurityScreen(onBack = back) }
            composable("permissions") { PermissionsScreen(onBack = back) }
            composable("subscription") { SubscriptionScreen(onBack = back) }
            composable("info/{id}") { entry ->
                InfoScreen(entry.arguments?.getString("id").orEmpty(), onBack = back)
            }
        }
    }
}

@Composable
private fun BottomBar(route: String, nav: NavHostController) {
    fun go(r: String) = nav.navigate(r) {
        popUpTo("home") { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    NavigationBar {
        NavigationBarItem(
            selected = route == "home", onClick = { go("home") },
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = route == "chat", onClick = { go("chat") },
            icon = { Icon(Icons.Filled.Chat, contentDescription = "Chat") },
            label = { Text("Chat") }
        )
        // Central voice button: visually prominent, opens Voice Mode.
        NavigationBarItem(
            selected = false, onClick = { go("voice") },
            icon = {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Mic, contentDescription = "Voice", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            },
            label = { Text("Voice") }
        )
        NavigationBarItem(
            selected = route == "triggers", onClick = { go("triggers") },
            icon = { Icon(Icons.Filled.Bolt, contentDescription = "Triggers") },
            label = { Text("Triggers") }
        )
        NavigationBarItem(
            selected = route == "settings", onClick = { go("settings") },
            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}
