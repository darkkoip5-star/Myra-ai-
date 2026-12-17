package com.myra.ai.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myra.ai.ai.AiClient
import com.myra.ai.ai.ChatTurn
import com.myra.ai.ai.Provider
import com.myra.ai.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Voice Mode: system speech recognizer in, AI provider, text-to-speech out.
 * The mic is only opened by the system recognizer after the user taps Speak.
 * Wake word and always-on listening are NOT implemented here.
 */
@Composable
fun VoiceScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf("Idle") } // Idle, Listening, Processing, Speaking
    var heard by remember { mutableStateOf("") }
    var reply by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        TextToSpeech(context.applicationContext) { status -> ttsReady = status == TextToSpeech.SUCCESS }
    }

    DisposableEffect(tts) {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) { state = "Idle" }
            override fun onError(utteranceId: String?) { state = "Idle" }
        })
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speak(text: String) {
        if (!ttsReady) {
            state = "Idle"
            error = "Text-to-speech is not ready on this device."
            return
        }
        tts.language = if (Store.getString("language") == "Bangla") Locale("bn", "BD") else Locale.US
        state = "Speaking"
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "myra-reply")
    }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val text = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (res.resultCode != Activity.RESULT_OK || text.isNullOrBlank()) {
            state = "Idle"
            error = "No speech was captured."
        } else {
            heard = text
            reply = ""
            error = null
            state = "Processing"
            val provider = Provider.valueOf(Store.getString("provider", "GEMINI"))
            val key = Store.getSecret(provider.secretId)
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    AiClient.send(provider, key, listOf(ChatTurn("user", text)))
                }
                result
                    .onSuccess { reply = it; speak(it) }
                    .onFailure { error = it.message ?: "Request failed."; state = "Idle" }
            }
        }
    }

    fun listen() {
        error = null
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                if (Store.getString("language") == "Bangla") "bn-BD" else "en-US"
            )
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to MYRA")
        }
        if (intent.resolveActivity(context.packageManager) == null) {
            error = "No speech recognizer is available on this device."
            return
        }
        state = "Listening"
        speechLauncher.launch(intent)
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenHeader("Voice Mode", onBack)
        Spacer(Modifier.height(12.dp))
        StoredOrb(Modifier.size(200.dp))
        Text(
            when (state) {
                "Listening" -> "Listening…"
                "Processing" -> "Thinking…"
                "Speaking" -> "Speaking"
                else -> "Tap Speak to talk"
            },
            style = MaterialTheme.typography.titleMedium
        )
        if (heard.isNotEmpty()) Text("You: $heard", modifier = Modifier.padding(top = 8.dp))
        if (reply.isNotEmpty()) Text("MYRA: $reply", modifier = Modifier.padding(top = 4.dp))
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { listen() }, enabled = state == "Idle") { Text("Speak") }
            OutlinedButton(
                onClick = { tts.stop(); state = "Idle" },
                enabled = state == "Speaking"
            ) { Text("Stop") }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Speech recognition uses Android's built-in service. Bangla works only if your device's speech service supports it.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}
