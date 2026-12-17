package com.myra.ai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myra.ai.ai.AiClient
import com.myra.ai.ai.ChatTurn
import com.myra.ai.ai.Provider
import com.myra.ai.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class Msg(val role: String, val text: String, val error: Boolean = false)

/** Conversation persistence: JSON in plain prefs, survives app restart. */
object ChatStore {
    fun load(): MutableList<Msg> {
        val arr = JSONArray(Store.getString("chat_history", "[]"))
        return MutableList(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Msg(o.getString("role"), o.getString("text"), o.optBoolean("error", false))
        }
    }

    fun save(list: List<Msg>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("role", it.role).put("text", it.text).put("error", it.error))
        }
        Store.setString("chat_history", arr.toString())
    }
}

@Composable
fun ChatScreen() {
    val scope = rememberCoroutineScope()
    val msgs = remember { mutableStateListOf<Msg>().apply { addAll(ChatStore.load()) } }
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }

    fun send(text: String) {
        if (text.isBlank() || busy) return
        msgs.add(Msg("user", text))
        ChatStore.save(msgs)
        busy = true

        val provider = Provider.valueOf(Store.getString("provider", "GEMINI"))
        val key = Store.getSecret(provider.secretId)
        val history = msgs.filter { !it.error }.takeLast(20).map { ChatTurn(it.role, it.text) }

        scope.launch {
            val result = withContext(Dispatchers.IO) { AiClient.send(provider, key, history) }
            result
                .onSuccess { msgs.add(Msg("assistant", it)) }
                .onFailure { msgs.add(Msg("assistant", it.message ?: "Something went wrong.", error = true)) }
            ChatStore.save(msgs)
            busy = false
            listState.animateScrollToItem(msgs.size - 1)
        }
    }

    // Message handed over from Home.
    LaunchedEffect(Unit) {
        val p = Store.pending
        if (p.isNotBlank()) {
            Store.pending = ""
            send(p)
        }
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("MYRA Chat", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(onClick = { confirmClear = true }, enabled = msgs.isNotEmpty()) {
                Icon(Icons.Filled.Delete, contentDescription = "Clear conversation")
            }
        }

        if (msgs.isEmpty()) {
            Column(Modifier.fillMaxWidth().weight(1f).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("New conversation", style = MaterialTheme.typography.titleMedium)
                Text("Type a message to start. Bangla and English both work.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
                items(msgs) { Bubble(it) }
                if (busy) {
                    item {
                        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.height(18.dp))
                            Spacer(Modifier.height(0.dp))
                            Text("  MYRA is thinking…")
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Type a message...") },
                modifier = Modifier.weight(1f),
                enabled = !busy
            )
            IconButton(onClick = {
                send(input.trim())
                input = ""
            }, enabled = !busy && input.isNotBlank()) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear conversation?") },
            text = { Text("All messages in this chat will be deleted from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    msgs.clear()
                    ChatStore.save(msgs)
                    confirmClear = false
                }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Bubble(m: Msg) {
    val mine = m.role == "user"
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = when {
                    m.error -> MaterialTheme.colorScheme.errorContainer
                    mine -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Text(m.text, modifier = Modifier.padding(12.dp))
        }
    }
}
