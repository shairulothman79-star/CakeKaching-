package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CakeKachingDarkColorScheme = darkColorScheme(
    primary = SkyPrimary,
    onPrimary = OnSkyPrimary,
    primaryContainer = SkyPrimaryContainer,
    onPrimaryContainer = OnSkyPrimaryContainer,
    secondary = MintSecondary,
    onSecondary = OnMintSecondary,
    secondaryContainer = MintSecondaryContainer,
    onSecondaryContainer = OnMintSecondaryContainer,
    tertiary = GoldTertiary,
    onTertiary = OnGoldTertiary,
    tertiaryContainer = GoldTertiaryContainer,
    onTertiaryContainer = OnGoldTertiaryContainer,
    error = ErrorCoral,
    onError = OnErrorCoral,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = NavyBackground,
    onBackground = TextOnSurface,
    surface = NavyBackground,
    onSurface = TextOnSurface,
    surfaceVariant = NavySurfaceHighest,
    onSurfaceVariant = TextOnSurfaceVariant,
    surfaceContainerLowest = NavySurfaceLowest,
    surfaceContainerLow = NavySurfaceLow,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceHigh,
    surfaceContainerHighest = NavySurfaceHighest,
    outline = OutlineMuted,
    outlineVariant = OutlineSubtle,
    inverseSurface = InverseSurface,
    inverseOnSurface = InverseOnSurface
)

val CakeKachingShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CakeKachingTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CakeKachingDarkColorScheme,
        typography = CakeKachingTypography,
        shapes = CakeKachingShapes,
        content = content
    )
}
