# MYRA AI — Feature Status and Test Report

## Delivery status

| Deliverable | State |
|---|---|
| Android source project (Kotlin, Compose) | Delivered |
| Gradle files | Delivered. Gradle wrapper JAR not included. Android Studio generates it. |
| AndroidManifest.xml | Delivered |
| Resources, drawables, theme | Delivered (adaptive launcher icon is a placeholder orb) |
| README with build instructions | Delivered |
| Reference audit checklist | Delivered (`REFERENCE_AUDIT.md`) — based on the screenshot grid only, video not inspected |
| Feature status report | This file |
| Test report | This file (static review only, see below) |
| ZIP | `MYRA_AI_COMPLETE_PROJECT.zip` |
| Debug APK | **Not built.** |

## Test report

### What was done
- Static review of the source against the Android and Compose APIs used.
- Confirmed file layout, package name `com.myra.ai`, and absence of any License/activation screen or string.
- Confirmed that no API key is hardcoded and that keys are written to `EncryptedSharedPreferences`.

### What was not done
- **Not compiled.** This environment has no Android SDK and no Gradle run.
- **Not run on a device or emulator.** No screen, toggle, permission flow, navigation or back-button path was exercised.
- **No API connection test was run.** No real Gemini, Groq, DeepSeek or OpenRouter key was used, so the Test buttons are unverified.
- Device compatibility (Android 16 / API 36) not tested.

### Known risks to check first when building
1. Compose APIs used are from BOM 2024.10.01. If a symbol fails to resolve, check the BOM version first.
2. `Provider.entries` and `PermKind.entries` need Kotlin 1.9+ (this project uses 2.0.21).
3. Settings pages rely on `Store` being initialised in `MainActivity.onCreate`. Any new screen that reads `Store` before that will crash.
4. Speech uses the system recognizer intent. Some devices lack a recognizer, and the app then shows an error message.

## Feature status (summary)

| Status | Count | Meaning |
|---|---|---|
| Implemented – untested | 14 | Code exists, nothing run |
| Implemented, API required | 4 | Needs your own key; test buttons unverified |
| Implemented, permission required | 4 | Needs the Android permission the user grants |
| Android restricted | 3 | Limited by Android; not built |
| External device required | 1 | PC Connect; not connected |
| UI only | 23 | Settings are saved, feature not active (row 15 also needs label confirmation) |
| Not implemented | 13 | Page shows the real status |
| Needs Reference Confirmation | 2 | Batch / Update and What's New |

Total: 64 items, matching `REFERENCE_AUDIT.md`.

## Honest limits

- Nothing in this project has been proven to work until it is built and run.
- Voice Authentication, Wake Word, Accessibility control, floating overlay, MYRA keyboard, PC Connect, Gmail, Maps data, World Model and Triggers execution are **not** functional.
- Subscription values are demo data, not real account data.
