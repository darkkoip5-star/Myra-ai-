package com.myra.ai.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myra.ai.data.Store

/** Orb drawn from the saved customization. Types: Classic, Energy, Neon, Wireframe. */
@Composable
fun MyraOrb(type: String, hue: Float, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "orb")
    val pulse by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "pulse"
    )
    val base = Color.hsv(hue, 0.85f, 1f)
    Canvas(modifier) {
        val r = size.minDimension / 2f * pulse * 0.9f
        val c = center
        when (type) {
            "Wireframe" -> drawCircle(color = base, radius = r, center = c, style = Stroke(width = 4f))
            "Neon" -> {
                drawCircle(color = base.copy(alpha = 0.25f), radius = r * 1.12f, center = c)
                drawCircle(color = base, radius = r, center = c, style = Stroke(width = 6f))
            }
            else -> drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.9f), base, base.copy(alpha = 0.15f)),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )
        }
    }
}

/** The orb with whatever the user saved in Orb Customization. */
@Composable
fun StoredOrb(modifier: Modifier = Modifier) {
    MyraOrb(
        type = Store.getString("orb_type", "Classic"),
        hue = Store.getInt("orb_hue", 350).toFloat(),
        modifier = modifier
    )
}

@Composable
fun HomeScreen(onSend: (String) -> Unit, onVoice: () -> Unit, onOpen: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    val haptic = LocalHapticFeedback.current

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "MYRA",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { onOpen("info/notif") }) {
                Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
            }
            IconButton(onClick = { onOpen("settings") }) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings")
            }
        }

        StoredOrb(Modifier.size(200.dp).padding(top = 8.dp))
        Text("Hello!", style = MaterialTheme.typography.headlineMedium)
        Text("How can I help you today?", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Type a message...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                if (Store.getBool("haptic", true)) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onVoice()
            }) {
                Icon(Icons.Filled.Mic, contentDescription = "Voice")
            }
            IconButton(onClick = {
                if (text.isNotBlank()) {
                    onSend(text.trim())
                    text = ""
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }

        Section("More")
        NavRow("Voice Mode", "Talk to MYRA with your voice", onVoice)
        NavRow("Neural Lens", "Scan objects and text with the camera", { onOpen("info/neural_lens") })
    }
}
