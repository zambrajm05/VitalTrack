
package com.example.vitaltrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VitalTrackColorScheme = darkColorScheme(
    primary = PrimaryGreen,
    onPrimary = BackgroundDark,
    primaryContainer = Color(0xFF204A42),
    onPrimaryContainer = PrimaryGreen,

    secondary = SecondaryBlue,
    onSecondary = BackgroundDark,

    tertiary = AccentYellow,

    background = BackgroundDark,
    onBackground = TextPrimary,

    surface = SurfaceDark,
    onSurface = TextPrimary,

    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondary,

    outline = BorderColor,
    error = ErrorRed,
    onError = BackgroundDark
)

@Composable
fun VitalTrackTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VitalTrackColorScheme,
        typography = Typography,
        content = content
    )
}
