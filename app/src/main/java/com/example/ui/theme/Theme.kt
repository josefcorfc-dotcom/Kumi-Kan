package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KumiDarkColorScheme = darkColorScheme(
    primary = AlephSky,
    onPrimary = DeepSlate,
    primaryContainer = ColorDefaults.PrimaryContainer,
    onPrimaryContainer = AlephSky,
    secondary = CoGold,
    onSecondary = DeepSlate,
    secondaryContainer = ColorDefaults.SecondaryContainer,
    onSecondaryContainer = CoGold,
    tertiary = TransfinitePurple,
    onTertiary = DeepSlate,
    tertiaryContainer = ColorDefaults.TertiaryContainer,
    onTertiaryContainer = TransfinitePurple,
    background = DeepSlate,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = DeepSlate,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateElevated,
    outline = SlateOutline,
    outlineVariant = SlateOutlineSubtle,
    error = AlertRose,
    onError = DeepSlate
)

private object ColorDefaults {
    val PrimaryContainer = androidx.compose.ui.graphics.Color(0xFF082F49)
    val SecondaryContainer = androidx.compose.ui.graphics.Color(0xFF332707)
    val TertiaryContainer = androidx.compose.ui.graphics.Color(0xFF1E1B4B)
}

val KumiShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KumiKanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KumiDarkColorScheme,
        typography = KumiTypography,
        shapes = KumiShapes,
        content = content
    )
}
