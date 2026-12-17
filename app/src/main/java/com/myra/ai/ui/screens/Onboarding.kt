package com.myra.ai.ui.screens

import android.content.Context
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myra.ai.data.PermKind
import com.myra.ai.data.appInfoIntent

@Composable
fun SplashScreen(onDone: () -> Unit) {
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1500)
        onDone()
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        StoredOrb(Modifier.size(160.dp))
        Spacer(Modifier.height(24.dp))
        Text("MYRA AI", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        StoredOrb(Modifier.size(140.dp))
        Text("MYRA AI", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Text("Your Personal AI Companion", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Chat", "Get Answers", "Explore Ideas").forEach {
                AssistChip(onClick = {}, label = { Text(it) })
            }
        }
        Spacer(Modifier.height(32.dp))
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text("Get Started") }
    }
}

/** "Let's Set Up MYRA": lists the permission categories with live status. */
@Composable
fun SetupScreen(onPerm: (PermKind) -> Unit, onFinish: () -> Unit) {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    OnResume { tick++ }
    val kinds = PermKind.entries.filter { it != PermKind.LOCATION }
    val done = remember(tick) { kinds.count { it.isGranted(ctx) } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Let's Set Up MYRA", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Choose what MYRA can use. You can skip any step and change it later on the Permissions page.",
            style = MaterialTheme.typography.bodyMedium
        )
        LinearProgressIndicator(
            progress = { done / kinds.size.toFloat() },
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        )
        Text("$done of ${kinds.size} set up", style = MaterialTheme.typography.labelMedium)

        kinds.forEach { k ->
            val granted = remember(tick, k) { k.isGranted(ctx) }
            val status = when {
                k == PermKind.STORAGE -> "Not required. Uses the system file picker."
                granted -> "Granted"
                else -> "Not granted. ${k.why}"
            }
            NavRow(k.title, status) { onPerm(k) }
        }

        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onFinish) { Text("Skip") }
            Button(onClick = onFinish) { Text("Continue") }
        }
    }
}

/** One explanation screen per permission, with the real Android request or Settings screen. */
@Composable
fun PermissionScreen(kind: PermKind, onDone: () -> Unit) {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    OnResume { tick++ }
    val granted = remember(tick) { kind.isGranted(ctx) }
    val requestLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        tick++
        onDone()
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        StoredOrb(Modifier.size(120.dp))
        Spacer(Modifier.height(16.dp))
        Text(kind.title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(kind.why, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Text(
            when {
                kind == PermKind.STORAGE -> "Storage: no broad access requested"
                granted -> "Status: Granted"
                else -> "Status: Not granted"
            },
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val runtime = kind.runtime
                when {
                    runtime != null -> requestLauncher.launch(runtime)
                    kind == PermKind.STORAGE -> onDone()
                    else -> ctx.startActivity(kind.settingsIntent(ctx))
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (kind == PermKind.STORAGE) "Allow Storage" else "Allow")
        }
        if (kind == PermKind.ACCESSIBILITY) {
            TextButton(onClick = { ctx.startActivity(appInfoIntent(ctx)) }) { Text("App Info") }
        }
        TextButton(onClick = onDone) { Text(if (kind == PermKind.ACCESSIBILITY) "Later" else "Not now") }
    }
}

@Composable
fun SetupDoneScreen(onHome: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        StoredOrb(Modifier.size(140.dp))
        Text("You're all set", style = MaterialTheme.typography.headlineMedium)
        Text(
            "MYRA is ready. You can change any permission later on the Permissions page.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text("Open Home") }
    }
}
