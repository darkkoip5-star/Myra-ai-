package com.myra.ai.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

enum class Provider(val label: String, val secretId: String, val url: String, val model: String) {
    GEMINI("Gemini", "gemini",
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent",
        "gemini-2.0-flash"),
    GROQ("Groq", "groq",
        "https://api.groq.com/openai/v1/chat/completions",
        "llama-3.1-8b-instant"),
    DEEPSEEK("DeepSeek", "deepseek",
        "https://api.deepseek.com/chat/completions",
        "deepseek-chat"),
    OPENROUTER("OpenRouter", "openrouter",
        "https://openrouter.ai/api/v1/chat/completions",
        "openrouter/auto")
}

data class ChatTurn(val role: String, val text: String) // role: "user" or "assistant"

/**
 * Blocking calls. Callers must run these on Dispatchers.IO.
 * Keys are sent in headers only, never in URLs or logs.
 */
object AiClient {

    fun send(provider: Provider, apiKey: String, history: List<ChatTurn>): Result<String> = runCatching {
        require(apiKey.isNotBlank()) { "No API key saved for ${provider.label}. Add one in API & Cloud Settings." }
        val body = if (provider == Provider.GEMINI) geminiBody(history) else openAiBody(provider, history)
        parse(provider, post(provider, apiKey, body))
    }

    /** Succeeds only when the provider answers with a 2xx response. */
    fun testConnection(provider: Provider, apiKey: String): Result<String> =
        send(provider, apiKey, listOf(ChatTurn("user", "Reply with the single word OK."))).map { "Connected" }

    private fun geminiBody(history: List<ChatTurn>): JSONObject {
        val contents = JSONArray()
        history.forEach { t ->
            contents.put(
                JSONObject()
                    .put("role", if (t.role == "assistant") "model" else "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", t.text)))
            )
        }
        return JSONObject().put("contents", contents)
    }

    private fun openAiBody(p: Provider, history: List<ChatTurn>): JSONObject {
        val messages = JSONArray()
        messages.put(
            JSONObject().put("role", "system").put(
                "content",
                "You are MYRA, a helpful personal assistant. Reply in the language the user writes in (Bangla or English)."
            )
        )
        history.forEach { messages.put(JSONObject().put("role", it.role).put("content", it.text)) }
        return JSONObject().put("model", p.model).put("messages", messages)
    }

    private fun post(p: Provider, key: String, body: JSONObject): String {
        val conn = URL(p.url).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15_000
            conn.readTimeout = 60_000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            if (p == Provider.GEMINI) conn.setRequestProperty("x-goog-api-key", key)
            else conn.setRequestProperty("Authorization", "Bearer $key")

            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            // Error body is not read or shown: it can echo request details.
            if (code !in 200..299) error("${p.label} returned HTTP $code. Check the key and try again.")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun parse(p: Provider, raw: String): String {
        val json = JSONObject(raw)
        return if (p == Provider.GEMINI) {
            json.getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
                .getJSONObject(0).getString("text")
        } else {
            json.getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").getString("content")
        }
    }
}
