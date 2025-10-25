package com.myapplication.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Tonos para modo claro
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2196F3),         // Azul principal
    onPrimary = Color.White,
    secondary = Color(0xFF64B5F6),       // Azul claro
    onSecondary = Color.White,
    background = Color(0xFFE3F2FD),      // Azul muy claro
    onBackground = Color(0xFF0D47A1),    // Azul oscuro
    surface = Color.White,
    onSurface = Color(0xFF0D47A1)
)

// Tonos para modo oscuro
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF1976D2),         // Azul profundo
    onPrimary = Color.White,
    secondary = Color(0xFF64B5F6),
    onSecondary = Color.Black,
    background = Color(0xFF0D47A1),
    onBackground = Color.White,
    surface = Color(0xFF121212),
    onSurface = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}