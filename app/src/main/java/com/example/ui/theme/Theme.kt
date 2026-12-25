package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorElevatedHighest = androidx.compose.ui.graphics.Color(0xFF1D3E56)

private val BioScanDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnCyanDark,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = BioTeal,
    onSecondary = OnCyanDark,
    secondaryContainer = BioTealContainer,
    onSecondaryContainer = BioTeal,
    tertiary = SedangAmber,
    onTertiary = OnCyanDark,
    tertiaryContainer = SedangContainer,
    onTertiaryContainer = SedangAmber,
    error = PerhatianCoral,
    onError = OnCyanDark,
    errorContainer = PerhatianContainer,
    onErrorContainer = PerhatianCoral,
    background = DeepVoid,
    onBackground = IceText,
    surface = AbyssalSurface,
    onSurface = IceText,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = SecondaryText,
    surfaceContainerLowest = DeepVoid,
    surfaceContainerLow = AbyssalSurface,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = ElevatedCard,
    surfaceContainerHighest = ColorElevatedHighest,
    outline = OutlineCyan,
    outlineVariant = OutlineSubtle,
)

private val BioScanShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BioScanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BioScanDarkColorScheme,
        typography = BioScanTypography,
        shapes = BioScanShapes,
        content = content,
    )
}
