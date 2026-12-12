package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GlowLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = PureWhite,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = OnForestGreenContainer,
    secondary = BlushPink,
    onSecondary = PureWhite,
    secondaryContainer = BlushContainer,
    onSecondaryContainer = OnBlushContainer,
    tertiary = ChampagneGold,
    onTertiary = PureWhite,
    tertiaryContainer = ChampagneContainer,
    onTertiaryContainer = OnChampagneContainer,
    background = WarmCream,
    onBackground = InkCharcoal,
    surface = PureWhite,
    onSurface = InkCharcoal,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedSage,
    outline = WarmSandOutline,
    outlineVariant = Color(0xFFEDE4DC),
    error = StatusRose,
    onError = PureWhite,
    errorContainer = StatusRoseBg,
    onErrorContainer = Color(0xFF5D1121),
)

private val GlowDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = ForestGreenDark,
    primaryContainer = ForestGreen,
    onPrimaryContainer = ForestGreenContainer,
    secondary = DarkSecondary,
    onSecondary = OnBlushContainer,
    secondaryContainer = Color(0xFF5C2836),
    onSecondaryContainer = BlushContainer,
    tertiary = DarkTertiary,
    onTertiary = OnChampagneContainer,
    tertiaryContainer = Color(0xFF4F3812),
    onTertiaryContainer = ChampagneContainer,
    background = DarkBackground,
    onBackground = Color(0xFFF3EFEA),
    surface = DarkSurface,
    onSurface = Color(0xFFF3EFEA),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB5C4BC),
    outline = Color(0xFF394A41),
    outlineVariant = Color(0xFF28362F),
    error = Color(0xFFF28B9C),
    onError = Color(0xFF5D1121),
    errorContainer = Color(0xFF6B1E2E),
    onErrorContainer = StatusRoseBg,
)

private val GlowShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun GlowDeskTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) GlowDarkColorScheme else GlowLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GlowTypography,
        shapes = GlowShapes,
        content = content,
    )
}
