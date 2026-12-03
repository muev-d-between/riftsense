package io.github.riftsense.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration

private val RiftDarkColorScheme = darkColorScheme(
    primary = RiftPrimary,
    onPrimary = RiftOnPrimary,
    primaryContainer = RiftPrimaryContainer,
    onPrimaryContainer = RiftOnPrimaryContainer,
    inversePrimary = RiftInversePrimary,
    secondary = RiftSecondary,
    onSecondary = RiftOnSecondary,
    secondaryContainer = RiftSecondaryContainer,
    onSecondaryContainer = RiftOnSecondaryContainer,
    tertiary = RiftTertiary,
    onTertiary = RiftOnTertiary,
    tertiaryContainer = RiftTertiaryContainer,
    onTertiaryContainer = RiftOnTertiaryContainer,
    background = RiftBackground,
    onBackground = RiftOnBackground,
    surface = RiftSurface,
    onSurface = RiftOnSurface,
    surfaceVariant = RiftSurfaceVariant,
    onSurfaceVariant = RiftOnSurfaceVariant,
    surfaceTint = RiftSurfaceTint,
    inverseSurface = RiftInverseSurface,
    inverseOnSurface = RiftInverseOnSurface,
    error = RiftError,
    onError = RiftOnError,
    errorContainer = RiftErrorContainer,
    onErrorContainer = RiftOnErrorContainer,
    outline = RiftOutline,
    outlineVariant = RiftOutlineVariant,
    scrim = RiftScrim,
    surfaceBright = RiftSurfaceBright,
    surfaceContainer = RiftSurfaceContainer,
    surfaceContainerHigh = RiftSurfaceContainerHigh,
    surfaceContainerHighest = RiftSurfaceContainerHighest,
    surfaceContainerLow = RiftSurfaceContainerLow,
    surfaceContainerLowest = RiftSurfaceContainerLowest,
    surfaceDim = RiftSurfaceDim,
)

@Composable
fun RiftTheme(content: @Composable () -> Unit) {
    val language = LocalConfiguration.current.locales[0].language

    CompositionLocalProvider(
        LocalRiftSpacing provides RiftSpacing,
        LocalRiftShapes provides RiftShapes,
        LocalRiftExtendedColors provides RiftExtendedColors.standard,
    ) {
        MaterialTheme(
            colorScheme = RiftDarkColorScheme,
            typography = riftTypography(language),
            shapes = riftMaterialShapes(),
            content = content,
        )
    }
}
