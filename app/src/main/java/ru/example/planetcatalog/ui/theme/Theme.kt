package ru.example.planetcatalog.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Основные цвета приложения в светлой теме.
private val LightColors = lightColorScheme(
    primary = Color(0xFF4057B2),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF00115A),
    secondaryContainer = Color(0xFFE4E1EC),
    onSecondaryContainer = Color(0xFF1B1B23),
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE)
)

// Отдельная палитра позволяет приложению поддерживать системную тёмную тему.
private val DarkColors = darkColorScheme(
    primary = Color(0xFFBAC3FF),
    onPrimary = Color(0xFF0A247F),
    primaryContainer = Color(0xFF263E98),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondaryContainer = Color(0xFF444653),
    onSecondaryContainer = Color(0xFFE4E1EC)
)

@Composable
fun PlanetCatalogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
