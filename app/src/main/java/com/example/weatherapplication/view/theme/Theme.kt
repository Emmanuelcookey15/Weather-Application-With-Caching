package com.example.weatherapplication.view.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Moon,
    onPrimary = Night,
    primaryContainer = Storm,
    onPrimaryContainer = Moon,
    secondary = Sun,
    onSecondary = Night,
    secondaryContainer = Color(0xFF5B3D1E),
    onSecondaryContainer = Color(0xFFFFE7CC),
    tertiary = SeaGlass,
    onTertiary = Night,
    background = Night,
    onBackground = Moon,
    surface = Color(0xFF122941),
    onSurface = Moon,
    surfaceVariant = Color(0xFF1C3957),
    onSurfaceVariant = Mist,
    errorContainer = Color(0xFF6A2F2F),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val LightColorScheme = lightColorScheme(
    primary = Sky,
    onPrimary = Paper,
    primaryContainer = Color(0xFFD8ECFF),
    onPrimaryContainer = Ink,
    secondary = Sun,
    onSecondary = Ink,
    secondaryContainer = Color(0xFFFFE2C2),
    onSecondaryContainer = Ink,
    tertiary = SeaGlass,
    onTertiary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = Color(0xFFFFFFFF),
    onSurface = Ink,
    surfaceVariant = Color(0xFFE6EEF7),
    onSurfaceVariant = Slate,
    errorContainer = Color(0xFFFFDAD5),
    onErrorContainer = Color(0xFF410002),
)

@Composable
fun WeatherApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
