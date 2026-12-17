package com.myra.ai.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * STUB. Registered so the user can enable it in Android Accessibility settings.
 * It does not read screens, tap, or type. App control features are not built yet.
 * Enabling is always the user's choice; the app never turns it on by itself.
 */
class MyraAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
}
