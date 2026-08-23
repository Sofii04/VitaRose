package com.example.vitarose.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = RosePrimaryDark,
    onPrimary = Color(0xFF4D2634),
    primaryContainer = RoseContainerDark,
    onPrimaryContainer = Color(0xFFFFD9E4),
    secondary = SageDark,
    onSecondary = Color(0xFF293326),
    tertiary = GoldDark,
    onTertiary = Color(0xFF3C2F0D),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = Color(0xFFA98E97)
)

private val LightColorScheme = lightColorScheme(
    primary = RosePrimary,
    onPrimary = Color.White,
    primaryContainer = RoseSoft,
    onPrimaryContainer = TextPrimary,
    secondary = Sage,
    onSecondary = TextPrimary,
    secondaryContainer = Cream,
    onSecondaryContainer = TextPrimary,
    tertiary = Gold,
    onTertiary = TextPrimary,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = Cream,
    onSurfaceVariant = TextSecondary,
    outline = RoseDark
)

/** Aplica la identidad Soft Pink Luxury y sigue el modo claro u oscuro del sistema. */
@Composable
fun VitaRoseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = VitaRoseShapes,
        content = content
    )
}
