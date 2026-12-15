package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val ChaudharyDarkColorScheme = darkColorScheme(
    primary = MagentaActive,
    onPrimary = TextPrimary,
    primaryContainer = MagentaSoft,
    onPrimaryContainer = TextPrimary,
    secondary = GoldPrimary,
    onSecondary = BgDeep,
    secondaryContainer = BgCardElevated,
    onSecondaryContainer = GoldBright,
    tertiary = VipViolet,
    onTertiary = TextPrimary,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = BgSurface,
    onSurface = TextPrimary,
    surfaceVariant = BgCard,
    onSurfaceVariant = TextSecondary,
    outline = BgBorderSubtle,
    error = CrimsonAlert,
    onError = TextPrimary
)

val ChaudharyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ChaudharyWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ChaudharyDarkColorScheme,
        typography = ChaudharyTypography,
        shapes = ChaudharyShapes,
        content = content
    )
}
