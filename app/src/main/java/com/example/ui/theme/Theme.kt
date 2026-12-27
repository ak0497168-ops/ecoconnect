package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ForestGreen400,
    onPrimary = ForestGreen900,
    primaryContainer = ForestGreen800,
    onPrimaryContainer = ForestGreen100,
    secondary = WarmGold,
    onSecondary = EarthBrown800,
    secondaryContainer = EarthBrown700,
    onSecondaryContainer = CreamSurfaceVariant,
    tertiary = EmeraldLight,
    onTertiary = ForestGreen900,
    background = ForestGreen900,
    onBackground = CreamBackground,
    surface = Color(0xFF152E24),
    onSurface = CreamBackground,
    surfaceVariant = Color(0xFF1E3F32),
    onSurfaceVariant = ForestGreen100,
    outline = ForestGreen600
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen800,
    onPrimary = Color.White,
    primaryContainer = ForestGreen100,
    onPrimaryContainer = ForestGreen900,
    secondary = EarthBrown700,
    onSecondary = Color.White,
    secondaryContainer = CreamSurfaceVariant,
    onSecondaryContainer = EarthBrown800,
    tertiary = EmeraldPrimary,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = CreamSurface,
    onSurface = TextPrimary,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = CreamSurfaceBorder
)

@Composable
fun EcoConnectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
