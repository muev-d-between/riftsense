package io.github.riftsense.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class RiftRadii(
    val extraSmall: Dp,
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val largeIncreased: Dp,
    val extraLarge: Dp,
) {
    companion object {
        val standard = RiftRadii(
            extraSmall = 4.dp,
            small = 8.dp,
            medium = 12.dp,
            large = 16.dp,
            largeIncreased = 20.dp,
            extraLarge = 28.dp,
        )
    }
}

@Immutable
data class RiftShapeTokens(
    val largeIncreased: androidx.compose.ui.graphics.Shape,
    val full: androidx.compose.ui.graphics.Shape,
)

val RiftShapes = RiftShapeTokens(
    largeIncreased = RoundedCornerShape(RiftRadii.standard.largeIncreased),
    full = CircleShape,
)

val LocalRiftShapes = staticCompositionLocalOf { RiftShapes }

internal fun riftMaterialShapes(radii: RiftRadii = RiftRadii.standard): Shapes = Shapes(
    extraSmall = RoundedCornerShape(radii.extraSmall),
    small = RoundedCornerShape(radii.small),
    medium = RoundedCornerShape(radii.medium),
    large = RoundedCornerShape(radii.large),
    extraLarge = RoundedCornerShape(radii.extraLarge),
)
