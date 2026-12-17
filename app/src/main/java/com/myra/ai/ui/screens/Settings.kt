package com.myra.ai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myra.ai.data.PermKind

data class InfoSpec(
    val title: String,
    val status: String,
    val body: String,
    val toggleKey: String? = null
)

/** Honest status for every page that is not fully built. */
val INFO_PAGES: Map<String, InfoSpec> = mapOf(
    "profile" to InfoSpec("User Profile", "UI only", "No account backend exists, so no profile data is stored or shown."),
    "account" to InfoSpec("Account", "Not implemented", "Log out needs an account system. None exists in this build."),
    "voiceauth" to InfoSpec("Voice Authentication", "Locked", "Shown as locked, as in the reference. It is not active and cannot be turned on."),
    "wake" to InfoSpec(
        "Wake Word", "Not implemented",
        "A 'Hello MYRA' wake phrase needs a foreground service that keeps the microphone open. Android limits background microphone use, always-on listening uses battery, and it does not work the same on every device. The switch only saves your preference.",
        toggleKey = "wake_word"
    ),
    "maps" to InfoSpec("Maps", "API required", "Location permission is on the Permissions page. Map and place data needs a maps API key, which is not set up in this build."),
    "connectors" to InfoSpec("Connectors", "Not connected", "No connector is connected. A connector shows as connected only after a real connection succeeds, and none is implemented yet."),
    "world" to InfoSpec("World Model", "UI only", "Learning from user-approved screens and workflows is not implemented. Nothing is captured or learned."),
    "call" to InfoSpec("Call Assistant", "Not implemented", "Would announce incoming calls. It needs phone and notification access. The switch only saves your preference.", toggleKey = "call_assistant"),
    "chatnotif" to InfoSpec("Chat Notifications", "Not implemented", "Needs notification access, which is not built. The switch only saves your preference.", toggleKey = "chat_notif"),
    "home_launcher" to InfoSpec("Set MYRA as Home Launcher", "Android restricted", "Android asks you to choose the home app. MYRA cannot set itself. This build does not request the Home role yet."),
    "pc" to InfoSpec("PC Connect", "External device required", "Not connected. Secure PIN pairing and encrypted communication are not implemented. Nothing is connected to a PC."),
    "batch" to InfoSpec("Batch / Update", "Needs Reference Confirmation", "The reference does not show this page's controls clearly, so no functions are built."),
    "gmail" to InfoSpec("Gmail & Protection", "Not implemented", "Gmail needs official Google sign-in and your consent. Nothing is connected.", toggleKey = "gmail_enabled"),
    "memory" to InfoSpec("MYRA Memory", "UI only", "Saving, viewing, editing and deleting memories needs storage design. Nothing is stored yet."),
    "whatsnew" to InfoSpec("What's New", "Needs Reference Confirmation", "Release notes are not in the supplied reference."),
    "decisions" to InfoSpec("What MYRA Decided", "Not implemented", "No autonomous actions run, so there is nothing to show."),
    "neural_lens" to InfoSpec("Neural Lens", "Not implemented", "Camera scanning is not built yet. Camera permission is only requested when you use this feature."),
    "notif" to InfoSpec("Notifications", "Not implemented", "Notification permission is on the Permissions page. Notification delivery is not built yet.")
)

@Composable
fun SettingsScreen(onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("MYRA", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text("Your Intelligent AI Assistant", style = MaterialTheme.typography.bodySmall)
        Text("Settings", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 8.dp))
        Text("Customize your MYRA experience", style = MaterialTheme.typography.bodyMedium)

        Section("Profile & Account")
        NavRow("User Profile", "Manage your profile and preferences") { onOpen("info/profile") }
        NavRow("Account", "Log out from your account") { onOpen("info/account") }

        Section("Subscription")
        NavRow("Subscription", "Manage plans and in-app payments") { onOpen("subscription") }

        Section("Voice & Personality")
        NavRow("Voice & AI Models", "Choose the AI provider and keys") { onOpen("keys") }
        NavRow("Wake Word", "Hello MYRA wake phrase") { onOpen("info/wake") }
        NavRow("Orb Customization", "Change assistant orb color and size") { onOpen("orb") }

        Section("Security & Privacy")
        NavRow("Voice Authentication", "Locked") { onOpen("info/voiceauth") }
        NavRow("MYRA Security", "App lock and touch guard") { onOpen("security") }
        NavRow("Permissions", "Manage all required permissions") { onOpen("permissions") }

        Section("Intelligence & Automation")
        NavRow("Intelligence & Modes", "Voice, sub agent, autonomous mode, smart features") { onOpen("aura") }
        NavRow("Maps", "Location, navigation, parking memory, and nearby places") { onOpen("info/maps") }
        NavRow("Connectors", "Connect MYRA with apps and AI services") { onOpen("info/connectors") }
        NavRow("API & Cloud Settings", "Configure API keys and cloud services") { onOpen("keys") }
        NavRow("World Model", "Apps, screens, and workflows MYRA has learned") { onOpen("info/world") }

        Section("Notifications")
        NavRow("Call Assistant", "Announce incoming calls and control them using your voice") { onOpen("info/call") }
        NavRow("Chat Notifications", "Get notified about new chat messages") { onOpen("info/chatnotif") }

        Section("Advanced")
        NavRow("Set MYRA as Home Launcher", "Replace your home screen with MYRA's animated launcher") { onOpen("info/home_launcher") }
        NavRow("PC Connect", "Connect and control from PC") { onOpen("info/pc") }
        NavRow("Batch / Update", "Check updates and batch settings") { onOpen("info/batch") }

        Section("Protection & Memory")
        NavRow("Gmail & Protection", "Gmail, auto-reply, spam filter, SOS contact") { onOpen("info/gmail") }
        NavRow("MYRA Memory", "Saved memories") { onOpen("info/memory") }
        NavRow("What's New", "Release notes") { onOpen("info/whatsnew") }
        NavRow("All Permissions Status", "Live Android status for every permission") { onOpen("permissions") }
    }
}

@Composable
fun TriggersScreen(onOpen: (String) -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Triggers", style = MaterialTheme.typography.headlineMedium)
        Text("Let MYRA run tasks when something happens.", style = MaterialTheme.typography.bodyMedium)

        SavedSwitch(
            prefKey = "triggers_master",
            title = "Triggers master switch",
            desc = "Turns all triggers on or off.",
            note = "The trigger engine is not built. Nothing runs, even when this is on."
        )

        Section("Permission status")
        listOf(PermKind.NOTIFICATIONS, PermKind.ACCESSIBILITY, PermKind.OVERLAY).forEach { k ->
            NavRow(k.title, if (k.isGranted(ctx)) "Granted" else "Not granted") { onOpen("permissions") }
        }

        Section("Triggers")
        Text("No triggers yet", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        Text("Pick an event, then tell MYRA what to do when it happens.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))
        Button(onClick = {}, enabled = false) { Text("Create your first trigger") }
        Text("The trigger builder is not implemented yet.", style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun SubscriptionScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenHeader("Subscription", onBack)
        Text(
            "Demo values only. These are not your real account data. Billing needs a payment backend, which is not in this build.",
            style = MaterialTheme.typography.bodySmall
        )
        Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Current Plan (demo)", style = MaterialTheme.typography.labelMedium)
                Text("Pro", style = MaterialTheme.typography.headlineSmall)
                AssistChip(onClick = {}, label = { Text("Active (demo)") })
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("150" to "Credits Left", "0" to "Credits Used", "150" to "Plan Total").forEach { (v, l) ->
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(v, style = MaterialTheme.typography.titleLarge)
                        Text(l, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        Section("Tools included (demo)")
        listOf(
            "Voice & Chat", "Memory & Recall", "App Automation (open/close/tap)",
            "WhatsApp / Telegram / Gmail Reading", "Connectors (Calendar, Maps & more)",
            "Call Assistant", "Deep Research (Web Search)", "World Model (Learned Automation)", "PC Connect"
        ).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp)) }
        Text("Next Billing Date: not set", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
fun InfoScreen(id: String, onBack: () -> Unit) {
    val spec = INFO_PAGES[id] ?: InfoSpec("Not found", "Not implemented", "This page is not in this build.")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenHeader(spec.title, onBack)
        AssistChip(onClick = {}, label = { Text(spec.status) })
        Text(spec.body, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 12.dp))
        spec.toggleKey?.let {
            SavedSwitch(it, spec.title, "Saves your choice. The feature itself is not active.")
        }
    }
}
