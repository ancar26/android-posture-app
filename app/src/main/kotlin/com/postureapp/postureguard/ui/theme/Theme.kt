package com.postureapp.postureguard.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Green = Color(0xFF4CAF50)
val Yellow = Color(0xFFFFB300)
val Red = Color(0xFFE53935)
val Blue = Color(0xFF2196F3)
val Background = Color(0xFF111111)
val Surface = Color(0xFF1E1E1E)

private val DarkColorScheme = darkColorScheme(
    primary = Green,
    background = Background,
    surface = Surface,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun PostureGuardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
