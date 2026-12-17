package com.myra.ai.ui.screens

import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myra.ai.data.Store

private val SMART_FEATURES = listOf(
    Triple("silent_exec", "Silent execution", "Needs Accessibility (not built)"),
    Triple("bg_web_search", "Background web search", "Needs internet access"),
    Triple("type_with_myra", "Type with @myra", "Needs MYRA keyboard (not built)"),
    Triple("myra_keyboard", "MYRA keyboard", "Needs system keyboard setup (not built)"),
    Triple("make_images_gemini", "Make images with Gemini", "Needs a Gemini key and an image API (not built)"),
    Triple("ignore_bg_audio", "Ignore background audio", "Needs microphone access (not built)"),
    Triple("show_tap_indicator", "Show tap indicator", "Needs Accessibility (not built)"),
    Triple("send_crash_reports", "Send crash reports", "Opt-in only. No reporter is built."),
    Triple("floating_avatar", "Floating avatar", "Needs Display Over Apps (not built)")
)

@Composable
fun AuraScreen(onOpen: (String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenHeader("Aura", onBack)

        Section("Orb Style")
        NavRow("Current style: ${Store.getString("orb_type", "Classic")}", "Change") { onOpen("orb") }

        Section("App Icon")
        ChoiceRow(
            "app_icon",
            listOf("Default", "Aura Red", "Midnight", "Crimson", "Neon", "Premium", "Chat", "Muse"),
            "Default"
        )
        Text("Icon switching is not implemented. Your choice is saved only.", style = MaterialTheme.typography.labelSmall)

        Section("Video Wallpapers")
        ChoiceRow(
            "wallpaper",
            listOf("Nightfall", "Wanderer", "Twilight", "Horizon", "Cobalt Dreamer", "Midnight Lace", "Sakura Blush", "Shadow Call"),
            "Nightfall"
        )
        Text("Live wallpapers are not implemented. Your choice is saved only.", style = MaterialTheme.typography.labelSmall)

        Section("App Theme")
        ChoiceRow("theme", listOf("System", "Light", "Dark"), "System") { Store.setThemeMode(it.lowercase()) }

        Section("Voice & Feel")
        Text("Language", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
        ChoiceRow("language", listOf("Auto (English)", "English", "Bangla"), "Auto (English)")
        SavedSwitch("haptic", "Haptic Feedback", "Light vibration on key taps", default = true)

        Section("Sub Agent")
        SavedSwitch(
            "sub_agent", "Sub Agent",
            "Lets MYRA run tasks in the background.",
            note = "Background tasks are not implemented. Saves your choice only."
        )

        Section("Autonomous Mode")
        SavedSwitch(
            "autonomous", "Let MYRA decide on her own",
            "MYRA may act without asking each time, only within permissions you grant.",
            note = "Autonomous actions are not implemented. Saves your choice only."
        )
        NavRow("What MYRA decided", "No decisions recorded yet") { onOpen("info/decisions") }

        Section("Smart features")
        SMART_FEATURES.forEach { (key, title, need) ->
            SavedSwitch(key, title, "Saved setting. Not active yet.", note = need)
        }
    }
}

@Composable
fun OrbScreen(onBack: () -> Unit) {
    var type by remember { mutableStateOf(Store.getString("orb_type", "Classic")) }
    var size by remember { mutableFloatStateOf(Store.getInt("orb_size", 60).toFloat()) }
    var hue by remember { mutableFloatStateOf(Store.getInt("orb_hue", 350).toFloat()) }
    var active by remember { mutableStateOf(Store.getString("orb_active", "Center orb")) }
    var saved by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenHeader("Orb Customization", onBack)

        Section("Orb Preview")
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            MyraOrb(type = type, hue = hue, modifier = Modifier.size((80 + size * 1.2f).dp))
        }

        Section("Orb Type")
        ChoiceRow("orb_type", listOf("Classic", "Energy", "Neon", "Wireframe"), "Classic", save = false) { type = it }

        Section("Adjust Orb Size")
        Slider(value = size, onValueChange = { size = it }, valueRange = 40f..100f)

        Section("Adjust Color Hue")
        Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)

        Section("While MYRA is active")
        ChoiceRow(
            "orb_active", listOf("Border", "Mic bubble", "Center orb"), "Center orb",
            save = false
        ) { active = it }

        Section("Voice Visualizer")
        SavedSwitch("show_spectrum", "Show Spectrum on Home", "Turns the voice spectrum on the home screen on or off.", default = true,
            note = "Spectrum drawing is not built yet. Saves your choice only.")

        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            Store.setString("orb_type", type)
            Store.setInt("orb_size", size.toInt())
            Store.setInt("orb_hue", hue.toInt())
            Store.setString("orb_active", active)
            saved = true
        }, modifier = Modifier.fillMaxWidth()) { Text("Save Changes") }
        if (saved) Text("Saved.", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}
