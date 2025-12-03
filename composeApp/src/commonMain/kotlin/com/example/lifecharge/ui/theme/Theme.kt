package com.example.lifecharge.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 二次元卡通风格配色方案
private val PastelPink = Color(0xFFFFB3D9)
private val PastelBlue = Color(0xFFB3D9FF)
private val PastelPurple = Color(0xFFD9B3FF)
private val PastelYellow = Color(0xFFFFE6B3)
private val PastelGreen = Color(0xFFB3FFD9)
private val DeepPink = Color(0xFFFF69B4)
private val SkyBlue = Color(0xFF87CEEB)
private val LightPurple = Color(0xFFDDA0DD)

private val LightColorScheme = lightColorScheme(
    primary = DeepPink,
    onPrimary = Color.White,
    primaryContainer = PastelPink,
    onPrimaryContainer = Color(0xFF3D0022),
    secondary = SkyBlue,
    onSecondary = Color.White,
    secondaryContainer = PastelBlue,
    onSecondaryContainer = Color(0xFF001D35),
    tertiary = LightPurple,
    onTertiary = Color.White,
    tertiaryContainer = PastelPurple,
    onTertiaryContainer = Color(0xFF2E004E),
    background = Color(0xFFFFF8F8),
    onBackground = Color(0xFF201A1B),
    surface = Color.White,
    onSurface = Color(0xFF201A1B),
    surfaceVariant = Color(0xFFF3DDE0),
    onSurfaceVariant = Color(0xFF524345),
    outline = Color(0xFF847376),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

@Composable
fun LifeChargeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}

