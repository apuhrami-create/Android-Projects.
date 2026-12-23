package com.smartdoctor.pro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DoctorColors = darkColorScheme(
    primary = Color(0xFF66E0C2),
    secondary = Color(0xFF80B9FF),
    background = Color(0xFF0B1220),
    surface = Color(0xFF141F30),
    onPrimary = Color(0xFF05251D),
    onBackground = Color(0xFFEAF1FA),
    onSurface = Color(0xFFEAF1FA)
)

@Composable
fun SmartDoctorTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DoctorColors, content = content)
}
