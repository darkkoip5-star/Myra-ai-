package com.myra.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MyraRed = Color(0xFFD7263D)
val MyraPink = Color(0xFFFF4D6D)
val MyraBlack = Color(0xFF0B0B0F)
val MyraCard = Color(0xFF17171F)
val LightSurface = Color(0xFFFFF5F7)

private val LightColors = lightColorScheme(
    primary = MyraRed,
    onPrimary = Color.White,
    background = Color.White,
    surface = LightSurface,
    surfaceVariant = Color(0xFFFFE3E8),
    primaryContainer = Color(0xFFFFD9DE)
)

private val DarkColors = darkColorScheme(
    primary = MyraPink,
    onPrimary = MyraBlack,
    background = MyraBlack,
    surface = MyraCard,
    surfaceVariant = Color(0xFF24242E),
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun MyraTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
