package com.myra.ai.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Plain prefs hold toggles and UI state.
 * EncryptedSharedPreferences holds API keys (never hardcoded, never logged).
 */
object Store {
    private lateinit var plain: SharedPreferences
    private lateinit var secure: SharedPreferences

    val themeMode = mutableStateOf("system")

    /** One-shot message handed from Home to Chat. */
    var pending: String = ""

    fun init(context: Context) {
        val app = context.applicationContext
        plain = app.getSharedPreferences("myra_prefs", Context.MODE_PRIVATE)
        val masterKey = MasterKey.Builder(app)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        secure = EncryptedSharedPreferences.create(
            app,
            "myra_secure",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        themeMode.value = plain.getString("theme_mode", "system") ?: "system"
    }

    val setupDone: Boolean get() = plain.getBoolean("setup_done", false)
    fun markSetupDone() = plain.edit().putBoolean("setup_done", true).apply()

    fun getBool(key: String, def: Boolean = false): Boolean = plain.getBoolean(key, def)
    fun setBool(key: String, v: Boolean) = plain.edit().putBoolean(key, v).apply()

    fun getString(key: String, def: String = ""): String = plain.getString(key, def) ?: def
    fun setString(key: String, v: String) = plain.edit().putString(key, v).apply()

    fun getInt(key: String, def: Int): Int = plain.getInt(key, def)
    fun setInt(key: String, v: Int) = plain.edit().putInt(key, v).apply()

    fun setThemeMode(mode: String) {
        setString("theme_mode", mode)
        themeMode.value = mode
    }

    fun getSecret(id: String): String = secure.getString("key_$id", "") ?: ""
    fun setSecret(id: String, value: String) = secure.edit().putString("key_$id", value).apply()
}
