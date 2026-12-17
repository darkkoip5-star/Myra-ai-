# MYRA AI (Android)

Package: `com.myra.ai` · Developer: Rofikul · Language: Kotlin · UI: Jetpack Compose (Material 3)

**Status: source project only.** It has not been compiled, and no APK was built. See `docs/STATUS_AND_TEST_REPORT.md` for what is and is not working.

## Requirements

- Android Studio Ladybug (2024.2) or newer, with JDK 17
- Android SDK 35 (compile/target). minSdk is 26.
- A physical Android phone or emulator. Android 16 (API 36) is the target you asked for. This build targets API 35. Raise `targetSdk` to 36 after upgrading AGP to 8.9+.

## Build

1. Unzip `MYRA_AI_COMPLETE_PROJECT.zip`.
2. Open the `MYRA_AI_COMPLETE_PROJECT` folder in Android Studio.
3. Let Gradle sync. Android Studio creates the Gradle wrapper (`gradlew`) the first time, because the wrapper JAR is not included in this zip.
4. Run **Build > Build APK(s)**, or from a terminal: `./gradlew assembleDebug`
5. The debug APK is in `app/build/outputs/apk/debug/`.

**Termux note:** Android Studio and the Android SDK do not run well inside Termux on the phone. Build on a computer with Android Studio, or use a Termux setup you have tested yourself. This project has not been tested in Termux.

## API keys

Nothing is hardcoded. Add keys in **Settings > API & Cloud Settings**. Keys are stored in `EncryptedSharedPreferences`. Gemini, Groq, DeepSeek and OpenRouter each need your own key. Use **Test** to confirm a key works. A provider shows "Connected" only after a real 2xx response.

## Project layout

```
app/src/main/java/com/myra/ai/
  MainActivity.kt              entry point, theme switch
  ai/AiClient.kt               Gemini + OpenAI-compatible HTTP calls
  data/Store.kt                prefs + encrypted key storage
  data/Perms.kt                PermKind: live Android permission checks + settings intents
  service/MyraAccessibilityService.kt   stub, does nothing yet
  ui/AppNav.kt                 navigation + bottom bar (Home, Chat, central Voice, Triggers, Settings)
  ui/theme/Theme.kt            light (white/pink) and dark (near-black/neon) themes
  ui/screens/Onboarding.kt     splash, welcome, setup, permission screens, setup done
  ui/screens/Home.kt           home screen + orb
  ui/screens/Chat.kt           chat with persistence, loading/error states, clear confirm
  ui/screens/Voice.kt          voice mode (system speech recognizer + TTS)
  ui/screens/Settings.kt       settings dashboard, triggers, subscription (demo), info pages
  ui/screens/Aura.kt           Aura settings + orb customization
  ui/screens/Privacy.kt        API & Cloud keys, MYRA Security, Permissions page
  ui/screens/Common.kt         shared UI helpers
docs/
  REFERENCE_AUDIT.md           checklist of reference items and their status
  STATUS_AND_TEST_REPORT.md    feature status and test report
```

## Permissions

All runtime permissions are requested only from the screen that explains them. Accessibility and Display Over Apps open Android's own Settings pages. MYRA never turns them on by itself. Storage uses the system file picker, so no broad storage permission is requested. Camera is requested only for features that use it.

## Excluded on purpose

- No License, License Activation, License Key or Device Activation screens (rule 9 of the brief).
- The "License Activation" row from the reference is not in the Settings dashboard.

## Known limitations

- Wake word ("Hello MYRA") and always-on listening are not implemented. Android restricts background microphone use, and battery use is high.
- Accessibility control, the floating orb, the MYRA keyboard, PC Connect, Gmail, Maps data, World Model learning and Triggers execution are not implemented. Their pages show their real status.
- Voice uses Android's system speech screen. Bangla recognition depends on the device's speech service.
- Video wallpapers, app icon switching and the orb's "While MYRA is active" styles are saved as choices only.

## Verifying the work yourself

Run through `docs/STATUS_AND_TEST_REPORT.md` once you have built the app. Please report any compile error with its full message so it can be fixed.
