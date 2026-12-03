package io.github.riftsense.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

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
    MaterialTheme(
        colorScheme = RiftDarkColorScheme,
        content = content,
    )
}
