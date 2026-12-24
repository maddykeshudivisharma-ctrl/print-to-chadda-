package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PrintLightColorScheme = lightColorScheme(
    primary = ElectricCyan,
    onPrimary = SurfaceWhite,
    primaryContainer = ElectricCyanSoft,
    onPrimaryContainer = ElectricCyanDark,
    secondary = VibrantMagenta,
    onSecondary = SurfaceWhite,
    secondaryContainer = VibrantMagentaSoft,
    onSecondaryContainer = VibrantMagentaDark,
    tertiary = SunshineYellow,
    onTertiary = DeepNavy,
    tertiaryContainer = SunshineYellowSoft,
    onTertiaryContainer = SunshineYellowDark,
    background = CrispCanvas,
    onBackground = DeepNavy,
    surface = SurfaceWhite,
    onSurface = DeepNavy,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = SlateText,
    outline = SubtleBorder,
    outlineVariant = ColorTokens.OutlineVariant
)

private object ColorTokens {
    val OutlineVariant = androidx.compose.ui.graphics.Color(0xFFCBD5E1)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PrintToChaddaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PrintLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
