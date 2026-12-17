package com.myra.ai.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Every status here is read from Android when asked.
 * Nothing is cached as "granted".
 */
enum class PermKind(val title: String, val runtime: String?, val why: String) {
    MIC(
        "Microphone", Manifest.permission.RECORD_AUDIO,
        "Voice chat with MYRA. Speech is recognized by the system speech service."
    ),
    STORAGE(
        "Storage", null,
        "Save files and read documents you pick. MYRA uses the system file picker, so no broad storage access is requested."
    ),
    CAMERA(
        "Camera", Manifest.permission.CAMERA,
        "Scan objects and read text, only when you ask."
    ),
    ACCESSIBILITY(
        "Accessibility", null,
        "Needed for app control features. You turn it on yourself in Android Settings. Those features are not built yet."
    ),
    NOTIFICATIONS(
        "Notifications", Manifest.permission.POST_NOTIFICATIONS,
        "Important updates from MYRA."
    ),
    OVERLAY(
        "Display Over Apps", null,
        "Shows the floating MYRA orb over other apps. You turn it on yourself in Android Settings. The floating orb is not built yet."
    ),
    LOCATION(
        "Location", Manifest.permission.ACCESS_FINE_LOCATION,
        "Used for maps and nearby places once a maps API is set up."
    );

    fun isGranted(ctx: Context): Boolean = when (this) {
        STORAGE -> true // No runtime permission is requested for storage.
        ACCESSIBILITY -> accessibilityEnabled(ctx)
        OVERLAY -> Settings.canDrawOverlays(ctx)
        NOTIFICATIONS ->
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(ctx, runtime!!) == PackageManager.PERMISSION_GRANTED
        else -> ContextCompat.checkSelfPermission(ctx, runtime!!) == PackageManager.PERMISSION_GRANTED
    }

    fun settingsIntent(ctx: Context): Intent = when (this) {
        ACCESSIBILITY -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        OVERLAY -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))
        else -> appInfoIntent(ctx)
    }

    private fun accessibilityEnabled(ctx: Context): Boolean {
        val enabled = Settings.Secure.getString(
            ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(':').any {
            it.startsWith("${ctx.packageName}/") && it.endsWith("MyraAccessibilityService")
        }
    }
}

fun appInfoIntent(ctx: Context): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))
