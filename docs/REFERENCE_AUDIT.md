# MYRA AI — Reference Audit

## Scope and limits (read first)

- **Video not inspected.** Only one composite screenshot grid (about 40 frames) and the master prompt text were available. The 2m15s video was not received, so frame-by-frame review was not possible.
- Labels that are small or cut off in the grid are marked **Needs Reference Confirmation** and were not guessed.
- License-related items were excluded by rule 9 of the brief.
- Status vocabulary: nothing has been compiled or run, so **no item is "Implemented and tested"**. "Implemented – untested" means the code exists but has not been built or run.

## Checklist

| # | Item | Status | Where in code |
|---|---|---|---|
| 1 | Splash and Welcome — splash | Implemented – untested | Onboarding.kt `SplashScreen` |
| 2 | Welcome (Chat, Get Answers, Explore Ideas, Get Started) | Implemented – untested | Onboarding.kt `WelcomeScreen` |
| 3 | Setup MYRA (categories, progress, Continue, Skip) | Implemented – untested | Onboarding.kt `SetupScreen` |
| 4 | Microphone permission | Implemented, permission required | Onboarding.kt `PermissionScreen` |
| 5 | Storage permission | Implemented – untested (no broad storage requested) | Perms.kt `STORAGE` |
| 6 | Camera permission | Implemented, permission required | Perms.kt `CAMERA` |
| 7 | Accessibility permission | Android restricted (service is a stub) | MyraAccessibilityService.kt |
| 8 | Notification permission | Implemented, permission required | Perms.kt `NOTIFICATIONS` |
| 9 | Display Over Apps | Implemented, permission required (floating orb not built) | Perms.kt `OVERLAY` |
| 10 | Home | Implemented – untested | Home.kt `HomeScreen` |
| 11 | Chat | Implemented, API required | Chat.kt |
| 12 | Voice Mode | Implemented, API required | Voice.kt |
| 13 | Triggers | UI only | Settings.kt `TriggersScreen` |
| 14 | Aura | UI only (saved settings) | Aura.kt `AuraScreen` |
| 15 | App Icon selection | UI only. Labels: Needs Reference Confirmation | Aura.kt |
| 16 | Video Wallpapers | UI only | Aura.kt |
| 17 | App Theme | Implemented – untested | Aura.kt, MainActivity.kt |
| 18 | Haptic Feedback | Implemented – untested | Aura.kt, Home.kt |
| 19 | Sub Agent | UI only | Aura.kt |
| 20 | Autonomous Mode | UI only | Aura.kt |
| 21 | Silent Execution | UI only | Aura.kt |
| 22 | Background Web Search | UI only | Aura.kt |
| 23 | Type with @myra | UI only | Aura.kt |
| 24 | MYRA Keyboard | UI only | Aura.kt |
| 25 | Make Images with Gemini | UI only | Aura.kt |
| 26 | Ignore Background Audio | UI only | Aura.kt |
| 27 | Show Tap Indicator | UI only | Aura.kt |
| 28 | Send Crash Reports | UI only | Aura.kt |
| 29 | Floating Avatar | UI only | Aura.kt |
| 30 | Orb Customization | Implemented – untested | Aura.kt `OrbScreen` |
| 31 | Orb Type (Classic, Energy, Neon, Wireframe) | Implemented – untested | Home.kt `MyraOrb` |
| 32 | Orb Size slider | Implemented – untested | Aura.kt |
| 33 | Color Hue slider | Implemented – untested | Aura.kt |
| 34 | Border / Mic bubble / Center orb | UI only (saved, not rendered) | Aura.kt |
| 35 | Voice Visualizer (Show Spectrum on Home) | UI only | Aura.kt |
| 36 | Main Settings Dashboard | Implemented – untested | Settings.kt |
| 37 | User Profile | UI only | INFO_PAGES `profile` |
| 38 | Account | Not implemented | INFO_PAGES `account` |
| 39 | Subscription (demo values) | UI only (labelled demo data) | Settings.kt `SubscriptionScreen` |
| 40 | Voice & AI Models | Implemented, API required | Privacy.kt `KeysScreen` |
| 41 | Wake Word | Not implemented (saves preference) | INFO_PAGES `wake` |
| 42 | Voice Authentication (locked) | Not implemented | INFO_PAGES `voiceauth` |
| 43 | MYRA Security | UI only | Privacy.kt `SecurityScreen` |
| 44 | Permissions | Implemented – untested (live Android checks) | Privacy.kt `PermissionsScreen` |
| 45 | Intelligence & Modes | UI only (routes to Aura) | Settings.kt |
| 46 | Maps | Not implemented (API required) | INFO_PAGES `maps` |
| 47 | Connectors | Not implemented | INFO_PAGES `connectors` |
| 48 | API & Cloud Settings | Implemented, API required | Privacy.kt |
| 49 | World Model | UI only | INFO_PAGES `world` |
| 50 | Call Assistant | Not implemented (saves preference) | INFO_PAGES `call` |
| 51 | Chat Notifications | Not implemented (saves preference) | INFO_PAGES `chatnotif` |
| 52 | Set MYRA as Home Launcher | Android restricted | INFO_PAGES `home_launcher` |
| 53 | PC Connect | External device required (not connected) | INFO_PAGES `pc` |
| 54 | Batch / Update | Needs Reference Confirmation | INFO_PAGES `batch` |
| 55 | Gmail | Not implemented (saves preference) | INFO_PAGES `gmail` |
| 56 | Auto-reply when busy | Not implemented | — |
| 57 | Reply in an open chat | Not implemented | — |
| 58 | Spam filter | Not implemented | — |
| 59 | Map & location | Not implemented | — |
| 60 | SOS emergency contact | Not implemented | — |
| 61 | Manage notification access | Android restricted (listener not built) | — |
| 62 | MYRA Memory | UI only | INFO_PAGES `memory` |
| 63 | What's New | Needs Reference Confirmation | INFO_PAGES `whatsnew` |
| 64 | All Settings | Implemented – untested (opens Settings dashboard) | Settings.kt |

## Gaps to confirm against the video

- Exact wording of tiny descriptions (quick settings, smart-feature descriptions, Orb "While MYRA is active" text).
- Exact labels for app icon choices and the provider list (Gemini, Groq, DeepSeek, OpenRouter, Memo/Mem0).
- Batch / Update controls and What's New contents.
- Items 56–60 have no dedicated page yet. They are listed in the reference but were not built.
