package com.myra.ai.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.myra.ai.ai.AiClient
import com.myra.ai.ai.Provider
import com.myra.ai.data.PermKind
import com.myra.ai.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun KeysScreen(onBack: () -> Unit) {
    var provider by remember { mutableStateOf(Store.getString("provider", "GEMINI")) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenHeader("API & Cloud Settings", onBack)
        Text(
            "Keys are stored encrypted on this device. Gemini, Groq, DeepSeek and OpenRouter each need your own key. Memory key is optional.",
            style = MaterialTheme.typography.bodySmall
        )

        Section("Active AI provider")
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            Provider.entries.forEach { p ->
                FilterChip(
                    selected = provider == p.name,
                    onClick = { provider = p.name; Store.setString("provider", p.name) },
                    label = { Text(p.label) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        Section("Provider keys")
        Provider.entries.forEach { KeyCard(it) }

        Section("Cloud memory")
        MemoKeyCard()

        Section("Deep research")
        SavedSwitch(
            "deep_research", "Deep Research (Web Search)",
            "Lets MYRA search the web to research a topic.",
            note = "Not implemented yet. Saves your choice only."
        )
    }
}

@Composable
private fun KeyCard(p: Provider) {
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    val saved = Store.getSecret(p.secretId).isNotEmpty()

    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(p.label, style = MaterialTheme.typography.titleMedium)
            Text(if (saved) "Key saved (hidden)" else "No key saved", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Paste your ${p.label} key") },
                singleLine = true,
                visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = { show = !show }) { Text(if (show) "Hide" else "Show") }
                TextButton(onClick = {
                    if (input.isNotBlank()) {
                        Store.setSecret(p.secretId, input.trim())
                        input = ""
                        status = "Saved."
                    }
                }) { Text("Save key") }
                TextButton(onClick = {
                    status = "Testing…"
                    scope.launch {
                        val r = withContext(Dispatchers.IO) { AiClient.testConnection(p, Store.getSecret(p.secretId)) }
                        status = r.fold({ "Connected." }, { it.message ?: "Connection failed." })
                    }
                }) { Text("Test") }
            }
            if (status.isNotEmpty()) Text(status, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun MemoKeyCard() {
    var input by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("Mem0 memory key", style = MaterialTheme.typography.titleMedium)
            Text("Optional. Saved only. Memory sync is not implemented yet.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Paste your Mem0 key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = {
                if (input.isNotBlank()) {
                    Store.setSecret("mem0", input.trim())
                    input = ""
                    msg = "Saved."
                }
            }) { Text("Save key") }
            if (msg.isNotEmpty()) Text(msg, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun SecurityScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenHeader("MYRA Security", onBack)
        Text(
            "App lock and touch protection are planned. Nothing is locked yet.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "MYRA never asks for your phone PIN or password and never stores your lock-screen credentials. Any future lock will use Android's own authentication.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        SavedSwitch(
            "app_lock", "App Lock",
            "Would ask for your phone's own lock before opening MYRA. Off.",
            note = "Not implemented. Saves your choice only."
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Enable App Lock (not built)") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Save your phone lock (not built)") }
        SavedSwitch(
            "touch_guard", "Touch Guard (experimental)",
            "Would ignore accidental touches.",
            note = "Visual prototype only. Not active."
        )
    }
}

@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    var tick by remember { mutableIntStateOf(0) }
    OnResume { tick++ }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenHeader("Permissions", onBack)
        Text(
            "Status is read from Android each time this page opens. A permission is shown as granted only when Android confirms it.",
            style = MaterialTheme.typography.bodySmall
        )
        PermKind.entries.forEach { PermRow(it, tick) { tick++ } }
    }
}

@Composable
private fun PermRow(kind: PermKind, tick: Int, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val granted = remember(tick) { kind.isGranted(ctx) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onChanged() }

    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(kind.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    when {
                        kind == PermKind.STORAGE -> "Not required"
                        granted -> "Granted"
                        else -> "Not granted"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
            Text(kind.why, style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                val runtime = kind.runtime
                if (runtime != null && !granted) {
                    TextButton(onClick = { launcher.launch(runtime) }) { Text("Allow") }
                }
                TextButton(onClick = { ctx.startActivity(kind.settingsIntent(ctx)) }) { Text("Open Settings") }
            }
        }
    }
}
